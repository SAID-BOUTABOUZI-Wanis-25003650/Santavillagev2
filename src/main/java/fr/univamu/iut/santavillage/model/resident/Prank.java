package fr.univamu.iut.santavillage.model.resident;

/**
 * Farce que peut faire un lutin farceur. Les farces sont illimitées et ne
 * sont pas stockées.
 *
 * @author Wanis Said Boutabouzi
 */
public enum Prank {

    /**
     * Lait magique coloré.
     */
    MAGIC_MILK("lait magique"),
    /**
     * Soupe servie dans une chaussette.
     */
    STOCKING_SOUP("soupe au bas"),
    /**
     * Papier toilette déroulé partout.
     */
    ROLLED_TOILET_PAPER("papier toilette roulé"),
    /**
     * Yeux remuants collés partout.
     */
    GOOGLY_EYES("yeux remuants"),
    /**
     * Tyrolienne improvisée.
     */
    ZIP_LINE("tyrolienne");

    private final String label;

    Prank(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return this.label;
    }
}
