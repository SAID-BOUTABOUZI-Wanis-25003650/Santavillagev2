package fr.univamu.iut.santavillage.model.resident;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;

/**
 * Lycanthrope (loup-garou), créature fantastique.
 *
 * <p>Les caractéristiques propres à la vie en meute (TD4) sont ajoutées
 * dans le paquetage {@code model.werewolf}.</p>
 *
 * @author Wanis Said Boutabouzi
 */
public final class Werewolf extends Creature implements FantasticBeing {

    /**
     * Construit un lycanthrope.
     *
     * @param name nom
     * @param sex  sexe
     * @param age  âge
     */
    public Werewolf(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    @Override
    public String getSpeciesName() {
        return "lycanthrope";
    }

    @Override
    protected String sound() {
        return "Aouuuuh !";
    }

    @Override
    public String behaveFantastically() throws ActionNotAllowedException {
        performOwnActivity(Activity.BEING_FANTASTIC, FANTASTIC_MAGIC_GAIN);
        return getName() + " hurle à la lune.";
    }
}
