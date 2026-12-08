package fr.univamu.iut.santavillage.model.resident;

/**
 * Renne du traîneau du Père Noël.
 *
 * @author Wanis Said Boutabouzi
 */
public final class Reindeer extends Creature {

    /**
     * Construit un renne.
     *
     * @param name nom
     * @param sex  sexe
     * @param age  âge
     */
    public Reindeer(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    @Override
    public String getSpeciesName() {
        return "renne";
    }

    @Override
    protected String sound() {
        return "Brrouh !";
    }
}
