package fr.univamu.iut.santavillage.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.univamu.iut.santavillage.exception.ActionLimitReachedException;
import fr.univamu.iut.santavillage.exception.MaintenanceNotPossibleException;
import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.model.building.Building;
import fr.univamu.iut.santavillage.model.building.BuildingType;
import fr.univamu.iut.santavillage.model.building.ClockTower;
import fr.univamu.iut.santavillage.model.building.Confectionery;
import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.village.Village;

class SantaVillageGameTest {

    private SantaVillageGame game;
    private Village village;

    @BeforeEach
    void setUp() throws VillageException {
        game = SantaVillageGame.newDefaultGame(Difficulty.NORMAL, 7);
        village = game.getVillage();
    }

    @AfterEach
    void tearDown() {
        game.close();
    }

    private Building building(String name) {
        return village.findBuilding(name).orElseThrow();
    }

    @Test
    void actionsAreLimitedPerTurn() throws VillageException {
        Building workshop = building("Atelier des Jouets");
        for (int i = 0; i < Difficulty.NORMAL.getActionsPerTurn(); i++) {
            assertTrue(game.examine(workshop).contains("Atelier"));
        }
        assertEquals(0, game.getRemainingActions());
        assertThrows(ActionLimitReachedException.class, () -> game.examine(workshop));
        game.endTurn();
        assertEquals(Difficulty.NORMAL.getActionsPerTurn(), game.getRemainingActions());
    }

    @Test
    void failedActionDoesNotConsumeBudget() {
        assertThrows(MaintenanceNotPossibleException.class, () -> game.requestMaintenance(building("Atelier des Jouets")));
        assertEquals(Difficulty.NORMAL.getActionsPerTurn(), game.getRemainingActions());
    }

    @Test
    void transferMovesResident() throws VillageException {
        Building toyShop = building("Boutique Mille Jouets");
        Building confectionery = building("Confiserie Sucre d'Orge");
        Resident child = toyShop.getResidents().stream().filter(Resident::isHumanoid)
                .filter(r -> r.getName().equals("Léo")).findFirst().orElseThrow();
        game.transfer(child, confectionery);
        assertTrue(confectionery.getResidents().contains(child));
        assertEquals(Difficulty.NORMAL.getActionsPerTurn() - 1, game.getRemainingActions());
    }

    @Test
    void buildingNewBuildings() throws VillageException {
        Building built = game.build(BuildingType.CONFECTIONERY, "Nouvelle confiserie");
        assertTrue(built instanceof Confectionery);
        assertTrue(village.getBuildings().contains(built));
        assertThrows(VillageException.class, () -> game.build(BuildingType.PLAYGROUND, "Nouvelle confiserie"));
    }

    @Test
    void everyBuildingTypeCanBeCreated() {
        for (BuildingType type : BuildingType.values()) {
            Building building = type.create("B " + type, village.getStorehouses().get(0));
            assertEquals(type.getArea(), building.getArea());
            assertTrue(type.toString().length() > 2);
        }
        assertThrows(NullPointerException.class, () -> BuildingType.CONFECTIONERY.create("C", null));
    }

    @Test
    void summaryAndStatus() {
        assertTrue(game.summary().contains("magie de Noël"));
        assertEquals(GameStatus.RUNNING, game.getStatus());
        assertEquals(Difficulty.NORMAL, game.getDifficulty());
        TurnReport report = game.endTurn();
        assertEquals(1, report.turn());
        assertEquals(1, game.getEngine().getTurn());
    }

    @Test
    void listenersAreNotified() {
        int[] calls = {0};
        game.addListener(report -> calls[0]++);
        game.endTurn();
        assertEquals(1, calls[0]);
    }

    @Test
    void finishedGameRefusesActions() {
        while (!game.getStatus().isOver()) {
            game.endTurn();
        }
        assertThrows(ActionLimitReachedException.class, () -> game.examine(building("Atelier des Jouets")));
    }

    @Test
    void clockTickerAdvancesTimeInBackground() throws InterruptedException {
        ClockTower tower = new ClockTower(10);
        try (ClockTicker ticker = new ClockTicker(tower)) {
            ticker.start(Duration.ofMillis(5));
            ticker.start(Duration.ofMillis(5));
            assertTrue(ticker.isRunning());
            Thread.sleep(200);
            assertTrue(tower.getTime().isAfter(ClockTower.START_TIME));
        }
        game.startClock();
    }

    @Test
    void actionBudget() throws ActionLimitReachedException {
        ActionBudget budget = new ActionBudget(1);
        budget.consume();
        assertThrows(ActionLimitReachedException.class, budget::consume);
        budget.reset();
        assertEquals(1, budget.getRemaining());
        assertEquals(1, budget.getMaxActions());
        assertThrows(IllegalArgumentException.class, () -> new ActionBudget(0));
    }
}
