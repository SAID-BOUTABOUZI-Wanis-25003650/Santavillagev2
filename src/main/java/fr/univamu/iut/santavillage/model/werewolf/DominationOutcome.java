package fr.univamu.iut.santavillage.model.werewolf;

/**
 * Issue d'une tentative de domination.
 *
 * @author DAMEZ Jean
 */
public enum DominationOutcome {

    /**
     * La tentative n'a pas eu lieu (cible jugée trop forte, femelle α, autre meute…).
     */
    NOT_ATTEMPTED("pas de tentative"),
    /**
     * La domination a été accomplie.
     */
    SUCCESS("domination accomplie"),
    /**
     * La cible s'est montrée agressive.
     */
    FAILURE("domination repoussée");

    private final String label;

    DominationOutcome(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return this.label;
    }
}
