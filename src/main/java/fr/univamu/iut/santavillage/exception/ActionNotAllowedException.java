package fr.univamu.iut.santavillage.exception;

/**
 * Levée lorsqu'un personnage tente une action qui lui est impossible
 * (par exemple manger pendant qu'il se repose).
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public class ActionNotAllowedException extends VillageException {

    private static final long serialVersionUID = 1L;

    /**
     * Construit l'exception avec un message.
     *
     * @param message description de l'action refusée
     */
    public ActionNotAllowedException(String message) {
        super(message);
    }
}
