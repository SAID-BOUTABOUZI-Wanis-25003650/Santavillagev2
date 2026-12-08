package fr.univamu.iut.santavillage.simulation.event;

import java.util.List;
import java.util.random.RandomGenerator;

import fr.univamu.iut.santavillage.model.village.Village;

/**
 * Événement aléatoire appliqué au village à chaque unité de temps (modèle de
 * conception <em>Stratégie</em> : le moteur enchaîne une liste d'événements
 * interchangeables).
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim
 */
@FunctionalInterface
public interface SimulationEvent {

    /**
     * Applique l'événement au village.
     *
     * @param village village
     * @param context contexte de l'unité de temps (jour courant, générateur aléatoire)
     * @return le journal des faits marquants
     */
    List<String> apply(Village village, EventContext context);

    /**
     * Contexte d'une unité de temps.
     *
     * @param day    jour courant
     * @param random générateur aléatoire
     */
    record EventContext(int day, RandomGenerator random) {
    }
}
