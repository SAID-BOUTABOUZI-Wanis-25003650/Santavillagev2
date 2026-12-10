package fr.univamu.iut.santavillage.model.resident;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;

/**
 * Bonhomme de neige vivant : il fond (et quitte donc la simulation) s'il
 * reste trop longtemps en intérieur.
 *
 * @author Wanis Said Boutabouzi
 */
public final class LivingSnowman extends Creature implements FantasticBeing {

    /**
     * Nombre maximal d'unités de temps consécutives supportées en intérieur.
     */
    public static final int MAX_INDOOR_TURNS = 3;

    private int indoorTurns;

    /**
     * Construit un bonhomme de neige vivant.
     *
     * @param name nom
     * @param sex  sexe
     * @param age  âge
     */
    public LivingSnowman(String name, Sex sex, int age) {
        super(name, sex, age);
    }

    @Override
    public String getSpeciesName() {
        return "bonhomme de neige vivant";
    }

    @Override
    protected String sound() {
        return "Crounch crounch";
    }

    @Override
    public String behaveFantastically() throws ActionNotAllowedException {
        this.performOwnActivity(Activity.BEING_FANTASTIC, FANTASTIC_MAGIC_GAIN);
        return this.getName() + " fait tourbillonner la neige.";
    }

    /**
     * Signale au bonhomme de neige qu'il passe une unité de temps à
     * l'intérieur ou à l'extérieur. Au-delà de {@link #MAX_INDOOR_TURNS}
     * unités consécutives en intérieur, il fond.
     *
     * @param indoor {@code true} si le bonhomme de neige est en intérieur
     * @return {@code true} si le bonhomme de neige vient de fondre
     */
    public boolean spendTurn(boolean indoor) {
        if (!this.isAlive()) {
            return false;
        }
        this.indoorTurns = indoor ? this.indoorTurns + 1 : 0;
        if (this.indoorTurns > MAX_INDOOR_TURNS) {
            this.die();
            return true;
        }
        return false;
    }

    /**
     * @return le nombre d'unités de temps consécutives passées en intérieur
     */
    public int getIndoorTurns() {
        return this.indoorTurns;
    }
}
