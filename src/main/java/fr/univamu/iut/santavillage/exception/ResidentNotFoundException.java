package fr.univamu.iut.santavillage.exception;

/**
 * Levée lorsqu'un personnage recherché est introuvable.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public class ResidentNotFoundException extends VillageException {

    private static final long serialVersionUID = 1L;

    /**
     * Construit l'exception avec un message.
     *
     * @param message description de l'erreur
     */
    public ResidentNotFoundException(String message) {
        super(message);
    }
}
