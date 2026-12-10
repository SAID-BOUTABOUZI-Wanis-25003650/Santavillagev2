package fr.univamu.iut.santavillage.model.resident;

import java.util.Optional;
import java.util.random.RandomGenerator;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;
import fr.univamu.iut.santavillage.model.werewolf.AgeCategory;
import fr.univamu.iut.santavillage.model.werewolf.BelongingHowl;
import fr.univamu.iut.santavillage.model.werewolf.Howl;
import fr.univamu.iut.santavillage.model.werewolf.HowlListener;
import fr.univamu.iut.santavillage.model.werewolf.Pack;
import fr.univamu.iut.santavillage.model.werewolf.Rank;

/**
 * Lycanthrope (loup-garou) : créature fantastique vivant en meute (TD4) ou
 * en solitaire.
 *
 * <p>En plus des caractéristiques communes, un lycanthrope possède une
 * catégorie d'âge, une force, un facteur de domination, un rang, un niveau
 * calculé, un facteur d'impétuosité et éventuellement une meute.</p>
 *
 * @author Wanis Said Boutabouzi
 */
public final class Werewolf extends Creature implements FantasticBeing, HowlListener {

    /**
     * Force par défaut.
     */
    public static final int DEFAULT_STRENGTH = 50;
    /**
     * Impétuosité par défaut.
     */
    public static final int DEFAULT_IMPETUOSITY = 30;
    /**
     * Force maximale.
     */
    public static final int MAX_STRENGTH = 100;
    /**
     * Impétuosité maximale.
     */
    public static final int MAX_IMPETUOSITY = 100;
    /**
     * Nombre d'unités de temps passées sous forme humaine.
     */
    public static final int HUMAN_FORM_DURATION = 2;
    /**
     * Impétuosité à partir de laquelle un lycanthrope répond aux hurlements des autres meutes.
     */
    public static final int RIVAL_REPLY_IMPETUOSITY = 50;

    private final int strength;
    private final int impetuosity;
    private int dominationFactor;
    private Rank rank;
    private Pack pack;
    private int humanFormTurnsLeft;

    /**
     * Construit un lycanthrope solitaire avec une force et une impétuosité par défaut.
     *
     * @param name nom
     * @param sex  sexe
     * @param age  âge en années
     */
    public Werewolf(String name, Sex sex, int age) {
        this(name, sex, age, DEFAULT_STRENGTH, DEFAULT_IMPETUOSITY);
    }

    /**
     * Construit un lycanthrope solitaire.
     *
     * @param name        nom
     * @param sex         sexe
     * @param age         âge en années
     * @param strength    force (1 à {@link #MAX_STRENGTH})
     * @param impetuosity impétuosité (0 à {@link #MAX_IMPETUOSITY})
     */
    public Werewolf(String name, Sex sex, int age, int strength, int impetuosity) {
        super(name, sex, age);
        if (strength < 1 || strength > MAX_STRENGTH) {
            throw new IllegalArgumentException("La force doit être comprise entre 1 et " + MAX_STRENGTH + ".");
        }
        if (impetuosity < 0 || impetuosity > MAX_IMPETUOSITY) {
            throw new IllegalArgumentException("L'impétuosité doit être comprise entre 0 et " + MAX_IMPETUOSITY + ".");
        }
        this.strength = strength;
        this.impetuosity = impetuosity;
    }

    @Override
    public String getSpeciesName() {
        return this.isInHumanForm() ? "lycanthrope (forme humaine)" : "lycanthrope";
    }

    @Override
    protected String sound() {
        return this.isInHumanForm() ? "Grrr… (voix étrangement rauque)" : "Aouuuuh !";
    }

    @Override
    public String behaveFantastically() throws ActionNotAllowedException {
        this.performOwnActivity(Activity.BEING_FANTASTIC, FANTASTIC_MAGIC_GAIN);
        return this.getName() + " hurle à la lune.";
    }

    // ------------------------------------------------------------------
    // Caractéristiques propres (TD4)
    // ------------------------------------------------------------------

    /**
     * @return la catégorie d'âge, déduite de l'âge
     */
    public AgeCategory getAgeCategory() {
        return AgeCategory.fromAge(this.getAge());
    }

    /**
     * @return {@code true} si le lycanthrope est adulte
     */
    public boolean isAdult() {
        return this.getAgeCategory() == AgeCategory.ADULT;
    }

    /**
     * Niveau : critère de qualité subjectif calculé à partir de la catégorie
     * d'âge, de la force, du facteur de domination et du rang.
     *
     * @return le niveau
     */
    public int getLevel() {
        int rankBonus = this.rank == null ? 0 : (Rank.OMEGA.ordinal() - this.rank.ordinal()) * 2;
        return this.strength + 2 * this.dominationFactor + rankBonus + this.getAgeCategory().getLevelBonus();
    }

    /**
     * Indique si ce lycanthrope considère qu'un autre lui est inférieur ou
     * égal en force. Plus il est impétueux, plus il sous-estime son
     * adversaire (jusqu'à moitié).
     *
     * @param other autre lycanthrope
     * @return {@code true} s'il pense pouvoir le dominer
     */
    public boolean considersWeakerOrEqual(Werewolf other) {
        double perceivedStrength = other.strength * (1.0 - this.impetuosity / (2.0 * MAX_IMPETUOSITY));
        return perceivedStrength <= this.strength;
    }

    /**
     * Émet un hurlement d'appartenance à sa meute.
     *
     * @return le hurlement, ou rien si le lycanthrope est solitaire ou ne peut pas hurler
     */
    public Optional<Howl> howlBelonging() {
        if (this.pack == null || !this.canHowl()) {
            return Optional.empty();
        }
        this.makeSound();
        return Optional.of(new BelongingHowl(this, pack, false));
    }

    /**
     * Réagit à un hurlement entendu. Les membres de la meute de l'émetteur
     * répondent à un hurlement d'appartenance ; ceux des autres meutes y
     * répondent par leur propre hurlement s'ils sont impétueux. Une réponse
     * n'appelle jamais d'autre réponse.
     *
     * @param howl hurlement entendu
     * @return la réponse éventuelle
     */
    @Override
    public Optional<Howl> hear(Howl howl) {
        if (!this.canHowl() || howl.emitter() == this || this.pack == null) {
            return Optional.empty();
        }
        return switch (howl) {
            case BelongingHowl belonging when belonging.reply() -> Optional.empty();
            case BelongingHowl belonging when belonging.pack() == this.pack ->
                Optional.of(new BelongingHowl(this, pack, true));
            case BelongingHowl belonging when this.impetuosity >= RIVAL_REPLY_IMPETUOSITY ->
                Optional.of(new BelongingHowl(this, pack, true));
            case BelongingHowl belonging -> Optional.empty();
            // Les hurlements de domination, de soumission et d'agressivité sont
            // échangés directement lors des conflits gérés par la meute.
            case Howl other -> Optional.empty();
        };
    }

    /**
     * @return {@code true} si le lycanthrope est en capacité d'entendre et de hurler
     */
    public boolean canHowl() {
        return this.isAlive() && !this.isInHumanForm();
    }

    /**
     * Quitte sa meute pour devenir solitaire.
     *
     * @return {@code true} si le lycanthrope appartenait à une meute
     */
    public boolean leavePack() {
        if (this.pack == null) {
            return false;
        }
        this.pack.remove(this);
        return true;
    }

    /**
     * Transforme le lycanthrope en humain pour quelques unités de temps. Il
     * y a une possibilité, d'autant plus grande que son niveau est faible,
     * qu'il en profite pour quitter définitivement sa meute et son enclos
     * (ce qui équivaut à sa mort dans la simulation).
     *
     * @param random générateur aléatoire
     * @return {@code true} si le lycanthrope a définitivement quitté le village
     * @throws ActionNotAllowedException si le lycanthrope n'est plus actif
     */
    public boolean transformIntoHuman(RandomGenerator random) throws ActionNotAllowedException {
        this.ensureAlive();
        this.humanFormTurnsLeft = HUMAN_FORM_DURATION;
        if (random.nextDouble() < this.getEscapeProbability()) {
            this.leavePack();
            this.die();
            return true;
        }
        return false;
    }

    /**
     * Probabilité de quitter définitivement le village lors d'une
     * transformation en humain : entre 5 % et 40 % selon le niveau.
     *
     * @return la probabilité
     */
    public double getEscapeProbability() {
        return Math.max(0.05, Math.min(0.4, 0.4 - this.getLevel() / 400.0));
    }

    /**
     * @return {@code true} si le lycanthrope est actuellement sous forme humaine
     */
    public boolean isInHumanForm() {
        return this.humanFormTurnsLeft > 0;
    }

    /**
     * Sous forme humaine et solitaire, un lycanthrope peut se rendre dans les
     * mêmes lieux que les humanoïdes.
     *
     * @return {@code true} s'il est sous forme humaine et solitaire
     */
    @Override
    public boolean canPassAsHumanoid() {
        return this.isInHumanForm() && this.isSolitary();
    }

    @Override
    public void passTime() {
        super.passTime();
        if (this.humanFormTurnsLeft > 0) {
            this.humanFormTurnsLeft--;
        }
    }

    // ------------------------------------------------------------------
    // Accesseurs et mutateurs utilisés par la meute
    // ------------------------------------------------------------------

    /**
     * @return la force
     */
    public int getStrength() {
        return this.strength;
    }

    /**
     * @return le facteur d'impétuosité
     */
    public int getImpetuosity() {
        return this.impetuosity;
    }

    /**
     * @return le facteur de domination (dominations exercées moins dominations subies)
     */
    public int getDominationFactor() {
        return this.dominationFactor;
    }

    /**
     * Augmente le facteur de domination (domination exercée).
     */
    public void increaseDomination() {
        this.dominationFactor++;
    }

    /**
     * Diminue le facteur de domination (soumission ou agression subie).
     */
    public void decreaseDomination() {
        this.dominationFactor--;
    }

    /**
     * Remet le facteur de domination à zéro (après une perte de rang naturelle).
     */
    public void resetDomination() {
        this.dominationFactor = 0;
    }

    /**
     * @return le rang de domination, ou {@code null} si le lycanthrope est solitaire
     */
    public Rank getRank() {
        return this.rank;
    }

    /**
     * Modifie le rang. Réservé à la gestion de la meute.
     *
     * @param rank nouveau rang ({@code null} pour un solitaire)
     */
    public void setRank(Rank rank) {
        this.rank = rank;
    }

    /**
     * @return la meute, ou {@code null} si le lycanthrope est solitaire
     */
    public Pack getPack() {
        return this.pack;
    }

    /**
     * Modifie la meute. Réservé à la gestion de la meute.
     *
     * @param pack nouvelle meute ({@code null} pour un solitaire)
     */
    public void setPack(Pack pack) {
        this.pack = pack;
    }

    /**
     * @return {@code true} si le lycanthrope n'appartient à aucune meute
     */
    public boolean isSolitary() {
        return this.pack == null;
    }

    @Override
    public String describe() {
        return super.describe() + String.format(" | %s, force %d, domination %+d, rang %s, niveau %d, impétuosité %d, %s",
                this.getAgeCategory(), this.strength, this.dominationFactor, this.rank == null ? "-" : this.rank, this.getLevel(), this.impetuosity,
                this.pack == null ? "solitaire" : "meute " + this.pack.getName());
    }
}
