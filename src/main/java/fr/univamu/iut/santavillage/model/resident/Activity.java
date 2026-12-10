package fr.univamu.iut.santavillage.model.resident;

/**
 * Activité courante d'un personnage.
 *
 * @author Wanis Said Boutabouzi
 */
public enum Activity {

    /**
     * Ne fait rien de particulier.
     */
    IDLE("inactif"),
    /**
     * Se repose.
     */
    RESTING("se repose"),
    /**
     * Se restaure.
     */
    EATING("se restaure"),
    /**
     * Travaille.
     */
    WORKING("travaille"),
    /**
     * Se divertit.
     */
    HAVING_FUN("se divertit"),
    /**
     * Se comporte en être fantastique.
     */
    BEING_FANTASTIC("se comporte en être fantastique");

    private final String label;

    Activity(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return this.label;
    }
}
