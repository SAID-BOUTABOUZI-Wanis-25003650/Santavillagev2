package fr.univamu.iut.santavillage.simulation;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.SplittableRandom;
import java.util.concurrent.Callable;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import fr.univamu.iut.santavillage.model.building.Building;
import fr.univamu.iut.santavillage.model.building.ClockTower;
import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.village.Village;
import fr.univamu.iut.santavillage.simulation.event.ColonyEvent;
import fr.univamu.iut.santavillage.simulation.event.DirtinessEvent;
import fr.univamu.iut.santavillage.simulation.event.FatalEncounterEvent;
import fr.univamu.iut.santavillage.simulation.event.NeedsEvent;
import fr.univamu.iut.santavillage.simulation.event.PrankEvent;
import fr.univamu.iut.santavillage.simulation.event.RestockEvent;
import fr.univamu.iut.santavillage.simulation.event.SimulationEvent;
import fr.univamu.iut.santavillage.simulation.event.SimulationEvent.EventContext;
import fr.univamu.iut.santavillage.simulation.event.SoundEvent;

/**
 * Moteur de simulation : il modélise l'aspect temporel du village. À chaque
 * unité de temps, il applique les événements aléatoires, fait effectuer en
 * parallèle (un fil d'exécution par bâtiment) les activités des bâtiments,
 * fait évoluer naturellement les personnages, avance l'horloge et détermine
 * si la partie est gagnée ou perdue. La tournée du Père Noël ne peut partir
 * qu'après {@link #PREPARATION_TURNS} unités de temps de préparation.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim
 */
public class SimulationEngine implements AutoCloseable {

    /**
     * Durée simulée d'une unité de temps.
     */
    public static final Duration TURN_DURATION = Duration.ofHours(1);
    /**
     * Nombre d'unités de temps de préparation avant que la tournée puisse partir.
     */
    public static final int PREPARATION_TURNS = 20;
    /**
     * Nombre de comptes rendus conservés dans l'historique.
     */
    public static final int HISTORY_SIZE = 20;

    private final Village village;
    private final ClockTower clockTower;
    private final List<SimulationEvent> events;
    private final SplittableRandom random;
    private final ExecutorService executor;
    private final List<SimulationListener> listeners;
    private final Deque<TurnReport> history;
    private final int winThreshold;
    private final int loseThreshold;
    private int turn;
    private GameStatus status;

    /**
     * Construit un moteur avec les événements par défaut.
     *
     * @param village    village simulé (avec une tour de l'horloge)
     * @param difficulty difficulté de la partie
     * @param seed       graine du générateur aléatoire
     */
    public SimulationEngine(Village village, Difficulty difficulty, long seed) {
        this(village, difficulty, seed, defaultEvents());
    }

    /**
     * Construit un moteur avec des événements donnés.
     *
     * @param village    village simulé (avec une tour de l'horloge)
     * @param difficulty difficulté de la partie
     * @param seed       graine du générateur aléatoire
     * @param events     événements aléatoires appliqués à chaque unité de temps
     */
    public SimulationEngine(Village village, Difficulty difficulty, long seed, List<SimulationEvent> events) {
        this.village = Objects.requireNonNull(village);
        this.clockTower = village.getClockTower()
                .orElseThrow(() -> new IllegalArgumentException("Le village doit posséder une tour de l'horloge."));
        this.events = List.copyOf(events);
        this.random = new SplittableRandom(seed);
        this.executor = Executors.newFixedThreadPool(Math.max(2, Runtime.getRuntime().availableProcessors()),
                runnable -> {
                    Thread thread = new Thread(runnable, "activites-batiments");
                    thread.setDaemon(true);
                    return thread;
                });
        this.listeners = new CopyOnWriteArrayList<>();
        this.history = new ArrayDeque<>(HISTORY_SIZE);
        int initialMagic = village.getTotalMagic();
        this.winThreshold = difficulty.winThreshold(initialMagic);
        this.loseThreshold = difficulty.loseThreshold(initialMagic);
        this.status = GameStatus.RUNNING;
        this.clockTower.recordMagic(initialMagic);
    }

    /**
     * @return la liste des événements aléatoires par défaut
     */
    public static List<SimulationEvent> defaultEvents() {
        return List.of(new NeedsEvent(), new DirtinessEvent(), new RestockEvent(), new SoundEvent(),
                new PrankEvent(), new FatalEncounterEvent(), new ColonyEvent());
    }

    /**
     * Abonne un observateur aux comptes rendus.
     *
     * @param listener observateur
     */
    public void addListener(SimulationListener listener) {
        this.listeners.add(Objects.requireNonNull(listener));
    }

    /**
     * Désabonne un observateur.
     *
     * @param listener observateur
     */
    public void removeListener(SimulationListener listener) {
        this.listeners.remove(listener);
    }

    /**
     * Simule une unité de temps.
     *
     * @return le compte rendu de l'unité de temps
     * @throws IllegalStateException si la partie est déjà terminée
     */
    public synchronized TurnReport step() {
        if (this.status.isOver()) {
            throw new IllegalStateException("La partie est terminée : " + status);
        }
        this.turn++;
        List<String> log = new ArrayList<>();
        EventContext context = new EventContext(clockTower.getDay(), random.split());
        for (SimulationEvent event : this.events) {
            log.addAll(event.apply(this.village, context));
        }
        log.addAll(this.runBuildingActivitiesInParallel());
        for (Resident resident : this.village.getAllResidents()) {
            resident.passTime();
        }
        this.clockTower.advance(TURN_DURATION);
        int totalMagic = this.village.getTotalMagic();
        this.clockTower.recordMagic(totalMagic);
        this.status = this.computeStatus(totalMagic);
        TurnReport report = new TurnReport(turn, clockTower.tellTime(), log, totalMagic, status);
        if (this.history.size() == HISTORY_SIZE) {
            this.history.removeFirst();
        }
        this.history.addLast(report);
        for (SimulationListener listener : this.listeners) {
            listener.onTurnCompleted(report);
        }
        return report;
    }

    private List<String> runBuildingActivitiesInParallel() {
        List<Callable<List<String>>> tasks = new ArrayList<>();
        for (Building building : this.village.getHostingBuildings()) {
            // Chaque bâtiment reçoit son propre générateur : pas de contention entre les fils.
            SplittableRandom buildingRandom = this.random.split();
            tasks.add(() -> building.runActivities(buildingRandom));
        }
        List<String> log = new ArrayList<>();
        try {
            for (Future<List<String>> future : this.executor.invokeAll(tasks)) {
                log.addAll(future.get());
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.add("Simulation interrompue pendant les activités des bâtiments.");
        } catch (ExecutionException e) {
            throw new IllegalStateException("Erreur pendant les activités d'un bâtiment.", e.getCause());
        }
        return log;
    }

    private GameStatus computeStatus(int totalMagic) {
        if (totalMagic >= this.winThreshold && this.turn >= PREPARATION_TURNS) {
            return GameStatus.WON;
        }
        boolean noHumanoidLeft = this.village.getAllResidents().stream().noneMatch(Resident::isHumanoid);
        if (totalMagic <= this.loseThreshold || noHumanoidLeft) {
            return GameStatus.LOST;
        }
        return GameStatus.RUNNING;
    }

    /**
     * @return l'état de la partie
     */
    public synchronized GameStatus getStatus() {
        return this.status;
    }

    /**
     * @return le numéro de la dernière unité de temps simulée
     */
    public synchronized int getTurn() {
        return this.turn;
    }

    /**
     * @return les derniers comptes rendus, du plus ancien au plus récent
     */
    public synchronized List<TurnReport> getHistory() {
        return List.copyOf(this.history);
    }

    /**
     * @return la magie totale à atteindre pour gagner
     */
    public int getWinThreshold() {
        return this.winThreshold;
    }

    /**
     * @return la magie totale en dessous de laquelle la partie est perdue
     */
    public int getLoseThreshold() {
        return this.loseThreshold;
    }

    /**
     * @return le village simulé
     */
    public Village getVillage() {
        return this.village;
    }

    /**
     * Arrête les fils d'exécution du moteur.
     */
    @Override
    public void close() {
        this.executor.shutdownNow();
    }
}
