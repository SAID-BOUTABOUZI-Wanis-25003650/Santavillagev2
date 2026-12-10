package fr.univamu.iut.santavillage.ui.console;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.model.building.Building;
import fr.univamu.iut.santavillage.simulation.Difficulty;
import fr.univamu.iut.santavillage.simulation.SantaVillageGame;

class ConsoleUITest {

    /**
     * Exécute l'interface avec une saisie scriptée et renvoie la sortie.
     */
    private static String run(SantaVillageGame game, String input) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
        ConsoleIO io = new ConsoleIO(new BufferedReader(new StringReader(input)), out);
        new ConsoleUI(game, io).run();
        return buffer.toString(StandardCharsets.UTF_8);
    }

    @Test
    void displaysAndQuits() throws VillageException {
        try (SantaVillageGame game = SantaVillageGame.newDefaultGame(Difficulty.NORMAL, 1)) {
            String output = run(game, "1\n2\n3\n4\n0\n");
            assertTrue(output.contains("Bienvenue"));
            assertTrue(output.contains("Atelier des Jouets"));
            assertTrue(output.contains("Fenrir"));
            assertTrue(output.contains("Classement"));
            assertTrue(output.contains("Au revoir"));
        }
    }

    @Test
    void helpExplainsTheGoal() throws VillageException {
        try (SantaVillageGame game = SantaVillageGame.newDefaultGame(Difficulty.NORMAL, 1)) {
            int pages = game.tutorial().size();
            String output = run(game, "10\n" + pages + "\n0\n0\n");
            assertTrue(output.contains("Comment jouer"));
            assertTrue(output.contains(String.valueOf(game.getEngine().getWinThreshold())));
            assertTrue(output.contains("lycanthropes"));
            assertEquals(Difficulty.NORMAL.getActionsPerTurn(), game.getRemainingActions());
        }
    }

    @Test
    void invalidInputIsAskedAgain() throws VillageException {
        try (SantaVillageGame game = SantaVillageGame.newDefaultGame(Difficulty.NORMAL, 1)) {
            String output = run(game, "abc\n42\n0\n");
            assertTrue(output.contains("Saisie invalide"));
        }
    }

    @Test
    void endOfInputStopsGracefully() throws VillageException {
        try (SantaVillageGame game = SantaVillageGame.newDefaultGame(Difficulty.NORMAL, 1)) {
            assertTrue(run(game, "").contains("Au revoir"));
        }
    }

    @Test
    void examineConsumesAnAction() throws VillageException {
        try (SantaVillageGame game = SantaVillageGame.newDefaultGame(Difficulty.NORMAL, 1)) {
            List<Building> buildings = game.getVillage().getBuildings();
            int workshopIndex = buildings.indexOf(game.getVillage().findBuilding("Atelier des Jouets").orElseThrow()) + 1;
            String output = run(game, "5\n" + workshopIndex + "\n0\n");
            assertTrue(output.contains("Alabaster"));
            assertEquals(Difficulty.NORMAL.getActionsPerTurn() - 1, game.getRemainingActions());
        }
    }

    @Test
    void failedMaintenanceIsReported() throws VillageException {
        try (SantaVillageGame game = SantaVillageGame.newDefaultGame(Difficulty.NORMAL, 1)) {
            String output = run(game, "6\n1\n0\n");
            assertTrue(output.contains("Impossible"));
        }
    }

    @Test
    void transferThroughMenus() throws VillageException {
        try (SantaVillageGame game = SantaVillageGame.newDefaultGame(Difficulty.NORMAL, 1)) {
            // Bâtiment source n°1 parmi les bâtiments occupés, 1er personnage, 1re destination possible.
            String output = run(game, "7\n1\n1\n1\n0\n");
            assertTrue(output.contains("a été transféré"));
        }
    }

    @Test
    void cancellingMenusDoesNothing() throws VillageException {
        try (SantaVillageGame game = SantaVillageGame.newDefaultGame(Difficulty.NORMAL, 1)) {
            run(game, "5\n0\n6\n0\n7\n0\n8\n0\n0\n");
            assertEquals(Difficulty.NORMAL.getActionsPerTurn(), game.getRemainingActions());
        }
    }

    @Test
    void buildThroughMenus() throws VillageException {
        try (SantaVillageGame game = SantaVillageGame.newDefaultGame(Difficulty.NORMAL, 1)) {
            String output = run(game, "8\n7\nPoste annexe\n0\n");
            assertTrue(output.contains("a été construit"));
            assertTrue(game.getVillage().findBuilding("Poste annexe").isPresent());
        }
    }

    @Test
    void turnsAreReportedUntilTheEnd() throws VillageException {
        try (SantaVillageGame game = SantaVillageGame.newDefaultGame(Difficulty.HARD, 1)) {
            String output = run(game, "9\n".repeat(300));
            assertTrue(output.contains("Unité de temps n°1"));
            assertTrue(output.contains("Noël est annulé"));
        }
    }

    @Test
    void chooseHandlesEmptyLists() {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        ConsoleIO io = new ConsoleIO(new BufferedReader(new StringReader("")),
                new PrintStream(buffer, true, StandardCharsets.UTF_8));
        assertEquals(Optional.empty(), io.choose("Titre", List.of(), Object::toString));
        assertTrue(buffer.toString(StandardCharsets.UTF_8).contains("aucun choix"));
    }
}
