package fr.univamu.iut.santavillage.simulation;

import fr.univamu.iut.santavillage.exception.ActionLimitReachedException;

/**
 * Nombre d'actions dont dispose le Père Noël pendant une unité de temps.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public class ActionBudget {

    private final int maxActions;
    private int usedActions;

    /**
     * Construit un budget plein.
     *
     * @param maxActions nombre d'actions par unité de temps (strictement positif)
     */
    public ActionBudget(int maxActions) {
        if (maxActions <= 0) {
            throw new IllegalArgumentException("Le nombre d'actions doit être strictement positif.");
        }
        this.maxActions = maxActions;
    }

    /**
     * Vérifie qu'il reste au moins une action.
     *
     * @throws ActionLimitReachedException si toutes les actions ont été utilisées
     */
    public void ensureAvailable() throws ActionLimitReachedException {
        if (this.getRemaining() == 0) {
            throw new ActionLimitReachedException("Le Père Noël a utilisé ses " + maxActions
                    + " actions : passez à l'unité de temps suivante.");
        }
    }

    /**
     * Consomme une action.
     *
     * @throws ActionLimitReachedException si toutes les actions ont été utilisées
     */
    public void consume() throws ActionLimitReachedException {
        this.ensureAvailable();
        this.usedActions++;
    }

    /**
     * Redonne toutes ses actions au Père Noël.
     */
    public void reset() {
        this.usedActions = 0;
    }

    /**
     * @return le nombre d'actions restantes
     */
    public int getRemaining() {
        return this.maxActions - this.usedActions;
    }

    /**
     * @return le nombre d'actions par unité de temps
     */
    public int getMaxActions() {
        return this.maxActions;
    }
}
