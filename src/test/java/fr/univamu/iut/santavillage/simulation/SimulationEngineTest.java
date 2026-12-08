package fr.univamu.iut.santavillage.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.model.building.ClockTower;
import fr.univamu.iut.santavillage.model.building.ToyShop;
import fr.univamu.iut.santavillage.model.resident.Elf;
import fr.univamu.iut.santavillage.model.resident.Sex;
import fr.univamu.iut.santavillage.model.resident.VisitingChild;
import fr.univamu.iut.santavillage.model.village.Village;
import fr.univamu.iut.santavillage.model.village.VillageBuilder;

class SimulationEngineTest {

    private static Village smallVillage(ToyShop shop) throws VillageException {
        return new VillageBuilder().withBuilding(new ClockTower(10)).withBuilding(shop)
                .withResident(new VisitingChild("Léo", Sex.MALE, 7), shop)
                .withResident(new Elf("Bushy", Sex.MALE, 100), shop)
                .build();
    }

    @Test
    void villageWithoutClockTowerIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new SimulationEngine(new Village("V", 100, 10), Difficulty.NORMAL, 1));
    }

    @Test
    void stepRunsActivitiesAdvancesClockAndNotifies() throws VillageException {
        ToyShop shop = new ToyShop("Boutique", 50, 5);
        Village village = smallVillage(shop);
        try (SimulationEngine engine = new SimulationEngine(village, Difficulty.NORMAL, 42, List.of())) {
            List<TurnReport> received = new ArrayList<>();
            SimulationListener listener = received::add;
            engine.addListener(listener);
            int before = village.getTotalMagic();
            TurnReport report = engine.step();
            assertEquals(1, report.turn());
            assertEquals("jour 1, 09:00", report.time());
            assertTrue(report.totalMagic() > before);
            assertEquals(List.of(report), received);
            assertEquals(List.of(report), engine.getHistory());
            assertEquals(village.getTotalMagic(), village.getClockTower().orElseThrow().getTotalMagic());
            engine.removeListener(listener);
            engine.step();
            assertEquals(1, received.size());
            assertEquals(2, engine.getTurn());
            assertEquals(village, engine.getVillage());
        }
    }

    @Test
    void historyIsBounded() throws VillageException {
        ToyShop shop = new ToyShop("Boutique", 50, 5);
        try (SimulationEngine engine = new SimulationEngine(smallVillage(shop), Difficulty.EASY, 1, List.of(
                (village, context) -> List.of("événement")))) {
            for (int i = 0; i < SimulationEngine.HISTORY_SIZE + 5 && !engine.getStatus().isOver(); i++) {
                assertTrue(engine.step().events().contains("événement"));
            }
            assertTrue(engine.getHistory().size() <= SimulationEngine.HISTORY_SIZE);
        }
    }

    @Test
    void gameIsWonOnlyAfterPreparation() throws VillageException {
        ToyShop shop = new ToyShop("Boutique", 50, 5);
        Village village = smallVillage(shop);
        try (SimulationEngine engine = new SimulationEngine(village, Difficulty.EASY, 3, List.of(
                (v, context) -> {
                    v.getAllResidents().forEach(resident -> resident.increaseMagic(100));
                    return List.of();
                }))) {
            for (int turn = 1; turn < SimulationEngine.PREPARATION_TURNS; turn++) {
                assertEquals(GameStatus.RUNNING, engine.step().status());
            }
            assertEquals(GameStatus.WON, engine.step().status());
            assertTrue(engine.getStatus().isOver());
            assertThrows(IllegalStateException.class, engine::step);
        }
    }

    @Test
    void gameIsLostWhenMagicFades() throws VillageException {
        ToyShop shop = new ToyShop("Boutique", 50, 5);
        Village village = smallVillage(shop);
        try (SimulationEngine engine = new SimulationEngine(village, Difficulty.HARD, 3, List.of(
                (v, context) -> {
                    v.getAllResidents().forEach(resident -> resident.decreaseMagic(100));
                    return List.of();
                }))) {
            assertEquals(GameStatus.LOST, engine.step().status());
            assertTrue(engine.getLoseThreshold() < engine.getWinThreshold());
        }
    }

    @Test
    void defaultScenarioRunsManyTurnsConsistently() throws VillageException {
        Village village = VillageScenario.createDefaultWithPacks();
        assertEquals(2, village.getStorehouses().size());
        assertEquals(1, village.getColony().getPacks().size());
        try (SimulationEngine engine = new SimulationEngine(village, Difficulty.NORMAL, 2026)) {
            while (!engine.getStatus().isOver() && engine.getTurn() < 200) {
                TurnReport report = engine.step();
                for (String event : report.events()) {
                    assertFalse(event.isBlank());
                }
                village.getAllResidents().forEach(resident -> assertTrue(resident.isAlive()));
            }
            // Sans intervention du Père Noël, la magie finit par s'éteindre.
            assertEquals(GameStatus.LOST, engine.getStatus());
        }
    }

    @Test
    void difficultyThresholds() {
        assertEquals(120, Difficulty.NORMAL.winThreshold(100));
        assertEquals(60, Difficulty.NORMAL.loseThreshold(100));
        assertTrue(Difficulty.EASY.getActionsPerTurn() > Difficulty.HARD.getActionsPerTurn());
        assertEquals("normal", Difficulty.NORMAL.toString());
        assertFalse(GameStatus.RUNNING.isOver());
        assertTrue(GameStatus.WON.toString().contains("tournée"));
    }
}
