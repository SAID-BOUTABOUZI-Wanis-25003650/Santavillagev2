package fr.univamu.iut.santavillage.model.werewolf;

/**
 * Rang de domination d'un lycanthrope au sein de sa meute, désigné par une
 * lettre grecque minuscule. L'ordre de déclaration est l'ordre
 * lexicographique : un rang domine tous les rangs qui le suivent.
 *
 * @author DAMEZ Jean
 */
public enum Rank {

    /** Alpha. */ ALPHA('α'),
    /** Bêta. */ BETA('β'),
    /** Gamma. */ GAMMA('γ'),
    /** Delta. */ DELTA('δ'),
    /** Epsilon. */ EPSILON('ε'),
    /** Zêta. */ ZETA('ζ'),
    /** Êta. */ ETA('η'),
    /** Thêta. */ THETA('θ'),
    /** Iota. */ IOTA('ι'),
    /** Kappa. */ KAPPA('κ'),
    /** Lambda. */ LAMBDA('λ'),
    /** Mu. */ MU('μ'),
    /** Nu. */ NU('ν'),
    /** Xi. */ XI('ξ'),
    /** Omicron. */ OMICRON('ο'),
    /** Pi. */ PI('π'),
    /** Rhô. */ RHO('ρ'),
    /** Sigma. */ SIGMA('σ'),
    /** Tau. */ TAU('τ'),
    /** Upsilon. */ UPSILON('υ'),
    /** Phi. */ PHI('φ'),
    /** Chi. */ CHI('χ'),
    /** Psi. */ PSI('ψ'),
    /** Oméga : souffre-douleur de la meute. */ OMEGA('ω');

    private final char letter;

    Rank(char letter) {
        this.letter = letter;
    }

    /**
     * @param other autre rang
     * @return {@code true} si ce rang domine strictement l'autre
     */
    public boolean dominates(Rank other) {
        return this.ordinal() < other.ordinal();
    }

    /**
     * Rang immédiatement inférieur, sans jamais atteindre {@link #OMEGA}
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
