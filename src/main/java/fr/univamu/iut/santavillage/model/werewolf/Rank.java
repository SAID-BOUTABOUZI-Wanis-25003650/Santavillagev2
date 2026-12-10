package fr.univamu.iut.santavillage.model.werewolf;

/**
 * Rang de domination d'un lycanthrope au sein de sa meute, désigné par une
 * lettre grecque minuscule. L'ordre de déclaration est l'ordre
 * lexicographique : un rang domine tous les rangs qui le suivent.
 *
 * @author DAMEZ Jean
 */
public enum Rank {

    ALPHA('α'),
    BETA('β'),
    GAMMA('γ'),
    DELTA('δ'),
    EPSILON('ε'),
    ZETA('ζ'),
    ETA('η'),
    THETA('θ'),
    IOTA('ι'),
    KAPPA('κ'),
    LAMBDA('λ'),
    MU('μ'),
    NU('ν'),
    XI('ξ'),
    OMICRON('ο'),
    PI('π'),
    RHO('ρ'),
    SIGMA('σ'),
    TAU('τ'),
    UPSILON('υ'),
    PHI('φ'),
    CHI('χ'),
    PSI('ψ'),
    // Oméga : souffre-douleur de la meute.
    OMEGA('ω');

    private final char letter;

    Rank(char letter) {
        this.letter = letter;
    }

    /**
     * @param other autre rang
     * @return true si ce rang domine strictement l'autre
     */
    public boolean dominates(Rank other) {
        return this.ordinal() < other.ordinal();
    }

    /**
     * Rang immédiatement inférieur, sans jamais atteindre OMEGA
     * (l'oméga est déclaré par la meute, pas atteint naturellement).
     *
     * @return le rang inférieur, ou ce rang s'il n'y en a pas
     */
    public Rank lower() {
        Rank[] ranks = values();
        int next = this.ordinal() + 1;
        return next < OMEGA.ordinal() ? ranks[next] : this;
    }

    /**
     * Rang hiérarchique ordinaire (hors α et ω) correspondant à une position.
     *
     * @param position position à partir de 0 (0 donne β)
     * @return le rang correspondant, plafonné à ψ
     */
    public static Rank ordinaryRank(int position) {
        int index = Math.min(BETA.ordinal() + position, PSI.ordinal());
        return values()[index];
    }

    /**
     * @return la lettre grecque du rang
     */
    public char getLetter() {
        return this.letter;
    }

    @Override
    public String toString() {
        return String.valueOf(this.letter);
    }
}
