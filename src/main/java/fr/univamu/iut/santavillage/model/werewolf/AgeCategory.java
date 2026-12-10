package fr.univamu.iut.santavillage.model.werewolf;

/**
 * Catégorie d'âge d'un lycanthrope, déduite de son âge en années.
 *
 * @author DAMEZ Jean
 */
public enum AgeCategory {

    /**
     * Jeune (moins de 2 ans).
     */
    YOUNG("jeune", -10),
    /**
     * Adulte (de 2 à 7 ans).
     */
    ADULT("adulte", 10),
    /**
     * Vieux (8 ans et plus).
     */
    OLD("vieux", -5);

    /**
     * Âge à partir duquel un lycanthrope est adulte.
     */
    public static final int ADULT_AGE = 2;
    /**
     * Âge à partir duquel un lycanthrope est vieux.
     */
    public static final int OLD_AGE = 8;

    private final String label;
    private final int levelBonus;

    AgeCategory(String label, int levelBonus) {
        this.label = label;
        this.levelBonus = levelBonus;
    }

    /**
     * Détermine la catégorie d'âge correspondant à un âge.
     *
     * @param age âge en années
     * @return la catégorie d'âge
     */
    public static AgeCategory fromAge(int age) {
        if (age < ADULT_AGE) {
            return YOUNG;
        }
        return age < OLD_AGE ? ADULT : OLD;
    }

    /**
     * @return le bonus (ou malus) de niveau associé à cette catégorie
     */
    public int getLevelBonus() {
        return this.levelBonus;
    }

    @Override
    public String toString() {
        return this.label;
    }
}
