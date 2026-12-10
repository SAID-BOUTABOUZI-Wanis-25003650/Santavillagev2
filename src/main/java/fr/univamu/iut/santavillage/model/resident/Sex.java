package fr.univamu.iut.santavillage.model.resident;

/**
 * Sexe d'un personnage.
 *
 * @author Wanis Said Boutabouzi
 */
public enum Sex {

    /**
     * Masculin.
     */
    MALE("masculin"),
    /**
     * Féminin.
     */
    FEMALE("féminin");

    private final String label;

    Sex(String label) {
        this.label = label;
    }

    /**
     * @return le sexe opposé
     */
    public Sex opposite() {
        return this == MALE ? FEMALE : MALE;
    }

    @Override
    public String toString() {
        return this.label;
    }
}
