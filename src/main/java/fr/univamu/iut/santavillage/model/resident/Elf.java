package fr.univamu.iut.santavillage.model.resident;

import java.util.random.RandomGenerator;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;

/**
 * Lutin : il travaille, se divertit et se comporte en être fantastique. Il
 * peut se transformer temporairement en lutin farceur et faire des farces.
 *
 * @author Wanis Said Boutabouzi
 */
public final class Elf extends Humanoid implements Worker, Entertainable, FantasticBeing {

    private int pranksterTurnsLeft;

    /**
     * Construit un lutin.
     *
     * @param name nom
     * @param sex  sexe
     * @param age  âge
     */
    public Elf(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    @Override
    public String getSpeciesName() {
        return this.isPrankster() ? "lutin farceur" : "lutin";
    }

    @Override
    protected String sound() {
        return this.isPrankster() ? "Hé hé hé !" : "Tralala, au travail !";
    }

    @Override
    public void work() throws ActionNotAllowedException {
        this.performOwnActivity(Activity.WORKING, WORK_MAGIC_GAIN);
    }

    @Override
    public void haveFun() throws ActionNotAllowedException {
        this.performOwnActivity(Activity.HAVING_FUN, FUN_MAGIC_GAIN);
    }

    @Override
    public String behaveFantastically() throws ActionNotAllowedException {
        this.performOwnActivity(Activity.BEING_FANTASTIC, Creature.FANTASTIC_MAGIC_GAIN);
        return this.getName() + " fait voler des flocons scintillants.";
    }

    /**
     * Transforme temporairement le lutin en lutin farceur.
     *
     * @param turns nombre d'unités de temps pendant lesquelles il reste farceur (strictement positif)
     */
    public void becomePrankster(int turns) {
        if (turns <= 0) {
            throw new IllegalArgumentException("La durée doit être strictement positive.");
        }
        this.pranksterTurnsLeft = turns;
    }

    /**
     * @return {@code true} si le lutin est actuellement farceur
     */
    public boolean isPrankster() {
        return this.pranksterTurnsLeft > 0;
    }

    /**
     * Fait une farce choisie au hasard.
     *
     * @param random générateur aléatoire
     * @return la farce effectuée
     * @throws ActionNotAllowedException si le lutin n'est pas farceur, se repose ou n'est plus actif
     */
    public Prank playPrank(RandomGenerator random) throws ActionNotAllowedException {
        this.ensureAwake();
        if (!this.isPrankster()) {
            throw new ActionNotAllowedException(getName() + " n'est pas d'humeur farceuse.");
        }
        Prank[] pranks = Prank.values();
        return pranks[random.nextInt(pranks.length)];
    }

    @Override
    public void passTime() {
        super.passTime();
        if (this.pranksterTurnsLeft > 0) {
            this.pranksterTurnsLeft--;
        }
    }
}
