package fr.univamu.iut.santavillage.model.resident;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;

/**
 * Enfant visiteur : il se divertit partout où il se rend et sa magie de Noël
 * compte double dans le total du village.
 *
 * @author Wanis Said Boutabouzi
 */
public final class VisitingChild extends Humanoid implements Entertainable {

    /**
     * Coefficient appliqué à la magie de Noël d'un enfant dans le total du village.
     */
    public static final int MAGIC_MULTIPLIER = 2;

    /**
     * Construit un enfant visiteur.
     *
     * @param name nom
     * @param sex  sexe
     * @param age  âge
     */
    public VisitingChild(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    @Override
    public String getSpeciesName() {
        return "enfant visiteur";
    }

    @Override
    protected String sound() {
        return "Youpi, c'est Noël !";
    }

    @Override
    public void haveFun() throws ActionNotAllowedException {
        this.performOwnActivity(Activity.HAVING_FUN, FUN_MAGIC_GAIN);
    }

    @Override
    public int getMagicContribution() {
        return super.getMagicContribution() * MAGIC_MULTIPLIER;
    }
}
