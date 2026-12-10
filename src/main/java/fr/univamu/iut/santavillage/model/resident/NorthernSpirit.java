package fr.univamu.iut.santavillage.model.resident;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;

/**
 * Esprit du Nord : créature fantastique faite d'aurores boréales.
 *
 * @author Wanis Said Boutabouzi
 */
public final class NorthernSpirit extends Creature implements FantasticBeing {

    /**
     * Construit un esprit du Nord.
     *
     * @param name nom
     * @param sex  sexe
     * @param age  âge
     */
    public NorthernSpirit(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    @Override
    public String getSpeciesName() {
        return "esprit du Nord";
    }

    @Override
    protected String sound() {
        return "Wooosh…";
    }

    @Override
    public String behaveFantastically() throws ActionNotAllowedException {
        this.performOwnActivity(Activity.BEING_FANTASTIC, FANTASTIC_MAGIC_GAIN);
        return this.getName() + " illumine le ciel d'une aurore boréale.";
    }
}
