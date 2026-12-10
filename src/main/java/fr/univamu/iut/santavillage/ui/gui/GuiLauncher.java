package fr.univamu.iut.santavillage.ui.gui;

import java.awt.Font;
import java.util.Optional;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.simulation.Difficulty;
import fr.univamu.iut.santavillage.simulation.SantaVillageGame;

/**
 * Lance l'interface graphique dans le fil d'exécution de Swing.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public final class GuiLauncher {

    private GuiLauncher() {
        // Classe utilitaire : pas d'instanciation.
    }

    /**
     * Lance l'interface graphique.
     *
     * @param difficulty difficulté (demandée à l'utilisateur si absente)
     * @param seed       graine aléatoire
     */
    public static void launch(Optional<Difficulty> difficulty, long seed) {
        SwingUtilities.invokeLater(() -> {
            try {
                // Nimbus : même rendu partout, et la taille du texte est réglable.
                UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
                UIManager.put("defaultFont", new Font(Font.SANS_SERIF, Font.PLAIN, 15));
            } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
                // L'apparence par défaut de Swing convient aussi.
            }
            Optional<Difficulty> chosen = difficulty.or(GuiLauncher::askDifficulty);
            if (chosen.isEmpty()) {
                return;
            }
            try {
                SantaVillageGame game = SantaVillageGame.newDefaultGame(chosen.get(), seed);
                game.startClock();
                SantaVillageFrame frame = new SantaVillageFrame(game);
                frame.setVisible(true);
                // Le tutoriel s'affiche au lancement.
                frame.showHelp();
            } catch (VillageException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private static Optional<Difficulty> askDifficulty() {
        Object choice = JOptionPane.showInputDialog(null, "Choisissez la difficulté :", "Village du Père Noël",
                JOptionPane.QUESTION_MESSAGE, null, Difficulty.values(), Difficulty.NORMAL);
        return Optional.ofNullable((Difficulty) choice);
    }
}
