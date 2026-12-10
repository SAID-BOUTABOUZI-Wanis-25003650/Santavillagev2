package fr.univamu.iut.santavillage.model.resident;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;

/**
 * Fée de Noël : elle travaille à l'atelier et se comporte en être fantastique.
 *
 * @author Wanis Said Boutabouzi
 */
public final class ChristmasFairy extends Humanoid implements Worker, FantasticBeing {

    /**
     * Construit une fée de Noël.
     *
     * @param name nom
     * @param sex  sexe
     * @param age  âge
     */
    public ChristmasFairy(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    @Override
    public String getSpeciesName() {
        return "fée de Noël";
    }

    @Override
    protected String sound() {
        return "Tintintin~";
    }

    @Override
    public void work() throws ActionNotAllowedException {
        this.performOwnActivity(Activity.WORKING, WORK_MAGIC_GAIN);
    }

    @Override
    public String behaveFantastically() throws ActionNotAllowedException {
        this.performOwnActivity(Activity.BEING_FANTASTIC, Creature.FANTASTIC_MAGIC_GAIN);
        return this.getName() + " saupoudre de la poussière d'étoile.";
    }
}
