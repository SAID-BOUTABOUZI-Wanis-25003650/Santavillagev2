package fr.univamu.iut.santavillage.exception;

/**
 * Levée lorsqu'un bâtiment a atteint sa capacité d'accueil.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public class BuildingFullException extends VillageException {

    private static final long serialVersionUID = 1L;

    /**
     * Construit l'exception avec un message.
     *
     * @param message description de l'erreur
     */
    public BuildingFullException(String message) {
        super(message);
    }
}
