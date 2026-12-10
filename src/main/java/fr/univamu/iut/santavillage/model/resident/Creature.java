package fr.univamu.iut.santavillage.model.resident;

/**
 * Créature du village : renne, lycanthrope, bonhomme de neige vivant ou
 * esprit du Nord.
 *
 * @author Wanis Said Boutabouzi
 */
public abstract sealed class Creature extends Resident
        permits Reindeer, Werewolf, LivingSnowman, NorthernSpirit {

    /**
     * Magie de Noël gagnée en se comportant en être fantastique.
     */
    protected static final int FANTASTIC_MAGIC_GAIN = 3;

    /**
     * Construit une créature.
     *
     * @param name nom
     * @param sex  sexe
     * @param age  âge
     */
    protected Creature(String name, Sex sex, int age) {
        super(name, sex, age);
    }
}
