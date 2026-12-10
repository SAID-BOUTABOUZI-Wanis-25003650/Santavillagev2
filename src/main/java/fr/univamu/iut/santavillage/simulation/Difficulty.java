package fr.univamu.iut.santavillage.simulation;

/**
 * Niveau de difficulté d'une partie : il fixe les seuils de victoire et de
 * défaite (relatifs à la magie de Noël initiale) et le nombre d'actions du
 * Père Noël par unité de temps.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public enum Difficulty {

    /**
     * Facile.
     */
    EASY("facile", 1.12, 0.5, 6),
    /**
     * Normal.
     */
    NORMAL("normal", 1.2, 0.6, 4),
    /**
     * Difficile.
     */
    HARD("difficile", 1.27, 0.7, 3);

    private final String label;
    private final double winRatio;
    private final double loseRatio;
    private final int actionsPerTurn;

    Difficulty(String label, double winRatio, double loseRatio, int actionsPerTurn) {
        this.label = label;
        this.winRatio = winRatio;
        this.loseRatio = loseRatio;
        this.actionsPerTurn = actionsPerTurn;
    }

    /**
     * @param initialMagic magie de Noël totale en début de partie
     * @return le seuil de magie totale à dépasser pour lancer la tournée du Père Noël
     */
    public int winThreshold(int initialMagic) {
        return (int) Math.ceil(initialMagic * this.winRatio);
    }

    /**
     * @param initialMagic magie de Noël totale en début de partie
     * @return le seuil de magie totale en dessous duquel la partie est perdue
     */
    public int loseThreshold(int initialMagic) {
        return (int) Math.floor(initialMagic * this.loseRatio);
    }

    /**
     * @return le nombre d'actions du Père Noël par unité de temps
     */
    public int getActionsPerTurn() {
        return this.actionsPerTurn;
    }

    @Override
    public String toString() {
        return this.label;
    }
}
