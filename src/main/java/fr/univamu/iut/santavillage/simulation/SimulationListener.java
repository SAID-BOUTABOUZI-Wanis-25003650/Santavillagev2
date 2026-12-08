package fr.univamu.iut.santavillage.simulation;

/**
 * Observateur de la simulation (modèle de conception <em>Observateur</em>) :
 * les interfaces utilisateur s'abonnent pour être prévenues de chaque fin
 * d'unité de temps.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim
 */
@FunctionalInterface
public interface SimulationListener {

    /**
     * Appelée à la fin de chaque unité de temps.
     *
     * @param report compte rendu de l'unité de temps
     */
    void onTurnCompleted(TurnReport report);
}
