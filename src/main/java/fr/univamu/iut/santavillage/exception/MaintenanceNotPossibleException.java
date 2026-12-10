package fr.univamu.iut.santavillage.exception;

/**
 * Levée lorsqu'un bâtiment ne peut pas être entretenu (propre, occupé ou sans entretien).
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public class MaintenanceNotPossibleException extends VillageException {

    private static final long serialVersionUID = 1L;

    /**
     * Construit l'exception avec un message.
     *
     * @param message description de l'erreur
     */
    public MaintenanceNotPossibleException(String message) {
        super(message);
    }
}
