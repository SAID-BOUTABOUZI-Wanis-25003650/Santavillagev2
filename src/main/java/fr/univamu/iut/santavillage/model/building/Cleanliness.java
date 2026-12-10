package fr.univamu.iut.santavillage.model.building;

/**
 * Degré de propreté d'un bâtiment.
 *
 * @author Tasnim
 */
public enum Cleanliness {

    /**
     * Sale : le bâtiment doit être entretenu.
     */
    BAD("mauvais"),
    /**
     * Correct.
     */
    CORRECT("correct"),
    /**
     * Propre.
     */
    GOOD("bon");

    private final String label;

    Cleanliness(String label) {
        this.label = label;
    }

    /**
     * Dégrade la propreté d'un certain nombre de niveaux.
     *
     * @param steps nombre de niveaux perdus (positif ou nul)
     * @return la nouvelle propreté (jamais en dessous de {@link #BAD})
     */
    public Cleanliness degrade(int steps) {
        if (steps < 0) {
            throw new IllegalArgumentException("Le nombre de niveaux doit être positif ou nul.");
        }
        return values()[Math.max(0, this.ordinal() - steps)];
    }

    /**
     * @return {@code true} si le bâtiment est sale
     */
    public boolean isDirty() {
        return this == BAD;
    }

    @Override
    public String toString() {
        return this.label;
    }
}
