package fr.univamu.iut.santavillage.ui.gui;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.GraphicsEnvironment;

import javax.swing.SwingUtilities;

import org.junit.jupiter.api.Test;

import fr.univamu.iut.santavillage.simulation.Difficulty;
import fr.univamu.iut.santavillage.simulation.SantaVillageGame;

/**
 * Test de fumée de la fenêtre : ignoré sur une machine sans écran (intégration continue).
 */
class SantaVillageFrameTest {

    @Test
    void frameIsBuiltAndFollowsTurns() throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Pas d'écran disponible");
        SantaVillageGame game = SantaVillageGame.newDefaultGame(Difficulty.NORMAL, 1);
        SantaVillageFrame[] frame = new SantaVillageFrame[1];
        SwingUtilities.invokeAndWait(() -> frame[0] = new SantaVillageFrame(game));
        game.endTurn();
        SwingUtilities.invokeAndWait(() -> {
            assertTrue(frame[0].getTitle().contains("Village"));
            frame[0].dispose();
        });
    }
}
