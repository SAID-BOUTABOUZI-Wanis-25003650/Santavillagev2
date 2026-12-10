package fr.univamu.iut.santavillage.exception;

/**
 * Levée lorsqu'un bâtiment refuse d'accueillir un personnage (type interdit, personnage absent, etc.).
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public class EntryRefusedException extends VillageException {

    private static final long serialVersionUID = 1L;

    /**
     * Construit l'exception avec un message.
     *
     * @param message description de l'erreur
     */
    public EntryRefusedException(String message) {
        super(message);
    }
}
