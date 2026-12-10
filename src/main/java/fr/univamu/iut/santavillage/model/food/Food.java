package fr.univamu.iut.santavillage.model.food;

/**
 * Nourriture disponible dans le village. Chaque sorte possède une valeur
 * nutritive propre, retranchée à la faim du personnage qui la mange.
 *
 * @author Wanis Said Boutabouzi
 */
public enum Food {

    /**
     * Biscuit.
     */
    BISCUIT("biscuit", 15, false),
    /**
     * Chocolat chaud.
     */
    HOT_CHOCOLATE("chocolat chaud", 20, false),
    /**
     * Guimauve.
     */
    MARSHMALLOW("guimauve", 10, false),
    /**
     * Gruau d'avoine.
     */
    OATMEAL("gruau d'avoine", 30, false),
    /**
     * Sucre d'orge (friandise).
     */
    CANDY_CANE("sucre d'orge", 8, true),
    /**
     * Bonbon (friandise).
     */
    CANDY("bonbon", 5, true);

    private final String label;
    private final int nutritionalValue;
    private final boolean treat;

    Food(String label, int nutritionalValue, boolean treat) {
        this.label = label;
        this.nutritionalValue = nutritionalValue;
        this.treat = treat;
    }

    /**
     * @return le nom français de la nourriture
     */
    public String getLabel() {
        return this.label;
    }

    /**
     * @return la valeur nutritive (points de faim retirés)
     */
    public int getNutritionalValue() {
        return this.nutritionalValue;
    }

    /**
     * @return {@code true} si la nourriture est une friandise
     */
    public boolean isTreat() {
        return this.treat;
    }

    @Override
    public String toString() {
        return this.label;
    }
}
