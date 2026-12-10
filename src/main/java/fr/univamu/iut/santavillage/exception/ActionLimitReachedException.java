package fr.univamu.iut.santavillage.exception;

/**
 * Levée lorsque le Père Noël a épuisé ses actions pour l'unité de temps courante.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public class ActionLimitReachedException extends VillageException {

    private static final long serialVersionUID = 1L;

    /**
     * Construit l'exception avec un message.
     *
     * @param message description de l'erreur
     */
    public ActionLimitReachedException(String message) {
        super(message);
    }
}
