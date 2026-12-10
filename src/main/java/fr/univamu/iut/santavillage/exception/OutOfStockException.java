package fr.univamu.iut.santavillage.exception;

/**
 * Levée lorsqu'une nourriture demandée n'est plus disponible dans une réserve.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public class OutOfStockException extends VillageException {

    private static final long serialVersionUID = 1L;

    /**
     * Construit l'exception avec un message.
     *
     * @param message description de l'erreur
     */
    public OutOfStockException(String message) {
        super(message);
    }
}
