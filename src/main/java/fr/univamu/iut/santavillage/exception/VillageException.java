package fr.univamu.iut.santavillage.exception;

/**
 * Exception de base de l'application : toute erreur métier liée au village
 * du Père Noël en hérite.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public class VillageException extends Exception {

    private static final long serialVersionUID = 1L;

    /**
     * Construit l'exception avec un message.
     *
     * @param message description de l'erreur
     */
    public VillageException(String message) {
        super(message);
    }
}
