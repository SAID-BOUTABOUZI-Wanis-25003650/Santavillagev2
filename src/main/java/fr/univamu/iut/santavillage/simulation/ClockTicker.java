package fr.univamu.iut.santavillage.simulation;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import fr.univamu.iut.santavillage.model.building.ClockTower;

/**
 * Fait tourner l'horloge de la tour en temps réel dans un fil d'exécution
 * dédié : chaque seconde réelle fait avancer l'heure d'une minute.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim
 */
public final class ClockTicker implements AutoCloseable {

    /**
     * Durée simulée écoulée à chaque tic.
     */
    public static final Duration TICK = Duration.ofMinutes(1);

    private final ClockTower clockTower;
    private final ScheduledExecutorService scheduler;
    private boolean started;

    /**
     * Construit le métronome de l'horloge.
     *
     * @param clockTower tour de l'horloge à faire avancer
     */
    public ClockTicker(ClockTower clockTower) {
        this.clockTower = Objects.requireNonNull(clockTower);
        this.scheduler = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "horloge-du-village");
            thread.setDaemon(true);
            return thread;
        });
    }

    /**
     * Démarre l'horloge (sans effet si elle tourne déjà).
     *
     * @param period période réelle entre deux tics
     */
    public synchronized void start(Duration period) {
        if (this.started) {
            return;
        }
        this.started = true;
        this.scheduler.scheduleAtFixedRate(() -> this.clockTower.advance(TICK), period.toMillis(), period.toMillis(),
                TimeUnit.MILLISECONDS);
    }

    /**
     * @return {@code true} si l'horloge a été démarrée et n'est pas arrêtée
     */
    public synchronized boolean isRunning() {
        return this.started && !this.scheduler.isShutdown();
    }

    /**
     * Arrête l'horloge.
     */
    @Override
    public synchronized void close() {
        this.scheduler.shutdownNow();
    }
}
