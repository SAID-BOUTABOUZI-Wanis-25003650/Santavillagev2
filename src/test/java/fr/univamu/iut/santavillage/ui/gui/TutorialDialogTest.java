package fr.univamu.iut.santavillage.ui.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.GraphicsEnvironment;
import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import fr.univamu.iut.santavillage.simulation.Difficulty;
import fr.univamu.iut.santavillage.simulation.SantaVillageGame;

/**
 * Test du tutoriel : ignoré sur une machine sans écran (intégration continue).
 */
class TutorialDialogTest {

    @Test
    void tutorialHasOnePageMoreThanTheGame() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Pas d'écran disponible");
        try (SantaVillageGame game = SantaVillageGame.newDefaultGame(Difficulty.NORMAL, 1)) {
            SwingUtilities.invokeAndWait(() -> {
                TutorialDialog dialog = new TutorialDialog(null, game.tutorial());
                assertEquals(game.tutorial().size() + 1, dialog.getPageCount());
                assertEquals(0, dialog.getCurrentPage());
                dialog.dispose();
            });
        }
    }
}
