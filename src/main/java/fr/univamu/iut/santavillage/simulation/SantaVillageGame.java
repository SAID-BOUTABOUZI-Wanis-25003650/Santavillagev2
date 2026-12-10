package fr.univamu.iut.santavillage.simulation;

import java.time.Duration;
import java.util.Objects;

import fr.univamu.iut.santavillage.model.werewolf.Colony;
import fr.univamu.iut.santavillage.exception.ActionLimitReachedException;
import fr.univamu.iut.santavillage.exception.ResidentNotFoundException;
import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.model.building.Building;
import fr.univamu.iut.santavillage.model.building.BuildingType;
import fr.univamu.iut.santavillage.model.building.Storehouse;
import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.village.Santa;
import fr.univamu.iut.santavillage.model.village.Village;

/**
 * Partie en cours (modèle de conception Façade) : point d'accès
 * unique des interfaces utilisateur. Elle dirige le Père Noël en limitant
 * son nombre d'actions par unité de temps et délègue l'écoulement du temps
 * au SimulationEngine.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim
 */
public class SantaVillageGame implements AutoCloseable {

    private final Village village;
    private final Santa santa;
    private final SimulationEngine engine;
    private final ActionBudget budget;
    private final ClockTicker clockTicker;
    private final Difficulty difficulty;

    /**
     * Construit une partie sur un village donné.
     *
     * @param village    village (avec une tour de l'horloge)
     * @param difficulty difficulté
     * @param seed       graine du générateur aléatoire
     */
    public SantaVillageGame(Village village, Difficulty difficulty, long seed) {
        this.village = Objects.requireNonNull(village);
        this.difficulty = Objects.requireNonNull(difficulty);
        this.santa = village.getSanta();
        this.engine = new SimulationEngine(village, difficulty, seed);
        this.budget = new ActionBudget(difficulty.getActionsPerTurn());
        this.clockTicker = new ClockTicker(village.getClockTower().orElseThrow());
    }

    /**
     * Crée une partie sur le village du scénario par défaut.
     *
     * @param difficulty difficulté
     * @param seed       graine du générateur aléatoire
     * @return la partie
     * @throws VillageException si le scénario est incohérent
     */
    public static SantaVillageGame newDefaultGame(Difficulty difficulty, long seed) throws VillageException {
        return new SantaVillageGame(VillageScenario.createDefaultWithPacks(), difficulty, seed);
    }

    /**
     * Le Père Noël examine un bâtiment.
     *
     * @param building bâtiment
     * @return les caractéristiques du bâtiment et de ses personnages
     * @throws ActionLimitReachedException si le Père Noël n'a plus d'action
     */
    public String examine(Building building) throws ActionLimitReachedException {
        this.ensurePlaying();
        this.budget.ensureAvailable();
        String description = this.santa.examine(building);
        this.budget.consume();
        return description;
    }

    /**
     * Le Père Noël demande l'entretien d'un bâtiment.
     *
     * @param building bâtiment
     * @throws VillageException si l'entretien est impossible ou si le Père Noël n'a plus d'action
     */
    public void requestMaintenance(Building building) throws VillageException {
        this.ensurePlaying();
        this.budget.ensureAvailable();
        this.santa.requestMaintenance(building);
        this.budget.consume();
    }

    /**
     * Le Père Noël transfère un personnage vers un autre bâtiment.
     *
     * @param resident    personnage
     * @param destination bâtiment d'arrivée
     * @throws VillageException si le transfert est impossible ou si le Père Noël n'a plus d'action
     */
    public void transfer(Resident resident, Building destination) throws VillageException {
        this.ensurePlaying();
        this.budget.ensureAvailable();
        Building source = this.village.findBuildingOf(resident)
                .orElseThrow(() -> new ResidentNotFoundException(resident + " n'est dans aucun bâtiment."));
        this.santa.transfer(resident, source, destination);
        this.budget.consume();
    }

    /**
     * Le Père Noël fait construire un nouveau bâtiment (fonctionnalité supplémentaire).
     *
     * @param type type de bâtiment
     * @param name nom du bâtiment
     * @return le bâtiment construit
     * @throws VillageException si la construction est impossible ou si le Père Noël n'a plus d'action
     */
    public Building build(BuildingType type, String name) throws VillageException {
        this.ensurePlaying();
        this.budget.ensureAvailable();
        Storehouse supplier = this.village.getStorehouses().stream().findFirst().orElse(null);
        if (type == BuildingType.CONFECTIONERY && supplier == null) {
            throw new VillageException("Construisez d'abord une réserve pour approvisionner la confiserie.");
        }
        Building building = type.create(name, supplier);
        this.village.addBuilding(building);
        this.budget.consume();
        return building;
    }

    /**
     * Termine l'unité de temps courante : la simulation avance et le Père
     * Noël récupère toutes ses actions.
     *
     * @return le compte rendu de l'unité de temps
     */
    public TurnReport endTurn() {
        TurnReport report = this.engine.step();
        this.budget.reset();
        return report;
    }

    /**
     * Démarre l'horloge temps réel de la tour (une minute simulée par seconde).
     */
    public void startClock() {
        this.clockTicker.start(Duration.ofSeconds(1));
    }

    /**
     * Abonne un observateur aux comptes rendus de la simulation.
     *
     * @param listener observateur
     */
    public void addListener(SimulationListener listener) {
        this.engine.addListener(listener);
    }

    /**
     * @return le village
     */
    public Village getVillage() {
        return this.village;
    }

    /**
     * @return le moteur de simulation
     */
    public SimulationEngine getEngine() {
        return this.engine;
    }

    /**
     * @return l'état de la partie
     */
    public GameStatus getStatus() {
        return this.engine.getStatus();
    }

    /**
     * @return le nombre d'actions restantes au Père Noël
     */
    public int getRemainingActions() {
        return this.budget.getRemaining();
    }

    /**
     * @return la difficulté de la partie
     */
    public Difficulty getDifficulty() {
        return this.difficulty;
    }

    /**
     * @return un résumé de la situation : heure, magie et objectifs
     */
    public String summary() {
        return String.format("%s | magie de Noël %d (défaite ≤ %d, victoire ≥ %d) | actions restantes : %d/%d",
                this.village.getClockTower().map(tower -> tower.tellTime()).orElse("?"), this.village.getTotalMagic(),
                this.engine.getLoseThreshold(), this.engine.getWinThreshold(), this.budget.getRemaining(), this.budget.getMaxActions());
    }

    /**
     * Petit tutoriel : le but du jeu et comment gagner de la magie.
     *
     * @return le texte d'aide, avec les seuils de la partie en cours
     */
    public String howToPlay() {
        return String.join(System.lineSeparator(),
                "=== Comment jouer ? ===",
                "Tu es le Père Noël. But : faire monter la magie de Noël du village jusqu'à "
                        + this.engine.getWinThreshold() + " pour lancer la tournée",
                "(possible seulement après " + SimulationEngine.PREPARATION_TURNS
                        + " unités de temps). Si elle tombe à " + this.engine.getLoseThreshold()
                        + " ou moins, Noël est annulé.",
                "",
                "À chaque unité de temps : les personnages ont faim et se fatiguent, les bâtiments se salissent",
                "et des événements arrivent (farces des lutins, rencontres avec les loups...).",
                "",
                "Un personnage gagne de la magie quand il est dans le bon bâtiment :",
                "  - atelier / bureau de poste : il travaille",
                "  - aire de jeux / boutique de jouets : il se divertit",
                "  - école de magie : il se comporte en être fantastique",
                "  - confiserie : il mange (quand il a faim), dortoir ou enclos : il se repose",
                "Il en perd s'il a trop faim ou est trop fatigué (80 ou plus), si le bâtiment est sale,",
                "ou s'il voit un humanoïde se faire dévorer par une créature.",
                "",
                "Tes actions (" + this.budget.getMaxActions() + " par unité de temps) : transférer un personnage,",
                "faire entretenir un bâtiment (il doit être sale ET vide), construire, examiner.",
                "Ensuite, passe à l'unité de temps suivante pour récupérer tes actions.",
                "",
                "Conseils : envoie les affamés à la confiserie et les fatigués au dortoir,",
                "ne laisse pas les humanoïdes avec les loups, vide puis nettoie les bâtiments sales.",
                "",
                "=== Les lycanthropes (loups-garous) ===",
                "Ils vivent en meutes, une par enclos. Tu ne les contrôles PAS : la meute vit toute seule.",
                "  - Rangs : α (alpha, le chef), puis β, γ, δ... et ω (oméga, le souffre-douleur).",
                "    Le mâle α et la femelle α forment le couple qui a les petits.",
                "  - Les loups se défient entre eux pour monter en rang : le plus fort (force, âge, rang)",
                "    gagne et prend la place de l'autre. Un loup vaincu ou un ω peut quitter la meute :",
                "    il devient solitaire.",
                "  - Saison des amours un jour sur " + Colony.MATING_CYCLE_DAYS
                        + " : le couple α a de 1 à 7 louveteaux. Les meutes chassent pour manger.",
                "  - Parfois un loup prend forme humaine pendant quelques unités de temps.",
                "Ce que tu peux faire :",
                "  - déplacer un loup SOLITAIRE (un loup en meute ne peut pas être déplacé seul) ;",
                "  - un mâle et une femelle adultes solitaires dans le même enclos fondent une nouvelle meute ;",
                "  - surveiller : un loup dans le même bâtiment que des humanoïdes peut en dévorer un",
                "    (surtout s'ils dorment). Les humanoïdes qui le voient perdent de la magie.",
                "Pour voir les meutes, les rangs et les solitaires : choix 3 en console, bouton Colonie à l'écran.");
    }

    private void ensurePlaying() throws ActionLimitReachedException {
        if (this.getStatus().isOver()) {
            throw new ActionLimitReachedException("La partie est terminée : " + getStatus());
        }
    }

    /**
     * Arrête l'horloge et les fils d'exécution de la simulation.
     */
    @Override
    public void close() {
        this.clockTicker.close();
        this.engine.close();
    }
}
