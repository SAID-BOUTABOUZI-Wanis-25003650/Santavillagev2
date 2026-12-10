package fr.univamu.iut.santavillage.simulation;

/**
 * État d'une partie.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim
 */
public enum GameStatus {

    /**
     * La partie est en cours.
     */
    RUNNING("en cours"),
    /**
     * La magie de Noël est suffisante : la tournée du Père Noël est lancée.
     */
    WON("victoire : la tournée du Père Noël est lancée !"),
    /**
     * La magie de Noël est trop faible : Noël est annulé.
     */
    LOST("défaite : la magie de Noël s'est éteinte…");

    private final String label;

    GameStatus(String label) {
        this.label = label;
    }

    /**
     * @return {@code true} si la partie est terminée
     */
    public boolean isOver() {
        return this != RUNNING;
    }

    @Override
    public String toString() {
        return this.label;
    }
}
