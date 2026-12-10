package fr.univamu.iut.santavillage.model.resident;

/**
 * Humanoïde du village : lutin, elfe postier, fée de Noël ou enfant visiteur.
 *
 * @author Wanis Said Boutabouzi
 */
public abstract sealed class Humanoid extends Resident
        permits Elf, PostalElf, ChristmasFairy, VisitingChild {

    /**
     * Magie de Noël gagnée en travaillant.
     */
    protected static final int WORK_MAGIC_GAIN = 4;
    /**
     * Magie de Noël gagnée en se divertissant.
     */
    protected static final int FUN_MAGIC_GAIN = 3;

    /**
     * Construit un humanoïde.
     *
     * @param name nom
     * @param sex  sexe
     * @param age  âge
     */
    protected Humanoid(String name, Sex sex, int age) {
        super(name, sex, age);
    }
}
