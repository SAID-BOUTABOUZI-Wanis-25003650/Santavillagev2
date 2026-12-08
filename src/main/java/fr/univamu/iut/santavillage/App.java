package fr.univamu.iut.santavillage;

/**
 * Point d'entrée de l'application « Village du Père Noël ».
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim
 * @version 1.0.0
 */
public final class App {

    /** Nom affiché de l'application. */
    public static final String APPLICATION_NAME = "Village du Père Noël";

    private App() {
        // Classe utilitaire : pas d'instanciation.
    }

    /**
     * Lance l'application.
     *
     * @param args arguments de la ligne de commande (non utilisés pour l'instant)
     */
    public static void main(String[] args) {
        System.out.println(APPLICATION_NAME);
    }
}
