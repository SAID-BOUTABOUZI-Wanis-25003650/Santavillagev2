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
        this.game = SantaVillageGame.newDefaultGame(Difficulty.NORMAL, 7);
        this.village = this.game.getVillage();
    }

    @AfterEach
    void tearDown() {
        this.game.close();
    }

    private Building building(String name) {
        return this.village.findBuilding(name).orElseThrow();
    }

    @Test
    void actionsAreLimitedPerTurn() throws VillageException {
        Building workshop = this.building("Atelier des Jouets");
        for (int i = 0; i < Difficulty.NORMAL.getActionsPerTurn(); i++) {
            assertTrue(this.game.examine(workshop).contains("Atelier"));
        }
        assertEquals(0, this.game.getRemainingActions());
        assertThrows(ActionLimitReachedException.class, () -> this.game.examine(workshop));
        this.game.endTurn();
        assertEquals(Difficulty.NORMAL.getActionsPerTurn(), this.game.getRemainingActions());
    }

    @Test
    void failedActionDoesNotConsumeBudget() {
        assertThrows(MaintenanceNotPossibleException.class, () -> this.game.requestMaintenance(this.building("Atelier des Jouets")));
        assertEquals(Difficulty.NORMAL.getActionsPerTurn(), this.game.getRemainingActions());
    }

    @Test
    void transferMovesResident() throws VillageException {
        Building toyShop = this.building("Boutique Mille Jouets");
        Building confectionery = this.building("Confiserie Sucre d'Orge");
        Resident child = toyShop.getResidents().stream().filter(Resident::isHumanoid)
                .filter(r -> r.getName().equals("Léo")).findFirst().orElseThrow();
        this.game.transfer(child, confectionery);
        assertTrue(confectionery.getResidents().contains(child));
        assertEquals(Difficulty.NORMAL.getActionsPerTurn() - 1, this.game.getRemainingActions());
    }

    @Test
    void buildingNewBuildings() throws VillageException {
        Building built = this.game.build(BuildingType.CONFECTIONERY, "Nouvelle confiserie");
        assertTrue(built instanceof Confectionery);
        assertTrue(this.village.getBuildings().contains(built));
        assertThrows(VillageException.class, () -> this.game.build(BuildingType.PLAYGROUND, "Nouvelle confiserie"));
    }

    @Test
    void everyBuildingTypeCanBeCreated() {
        for (BuildingType type : BuildingType.values()) {
            Building building = type.create("B " + type, this.village.getStorehouses().get(0));
            assertEquals(type.getArea(), building.getArea());
            assertTrue(type.toString().length() > 2);
        }
        assertThrows(NullPointerException.class, () -> BuildingType.CONFECTIONERY.create("C", null));
    }

    @Test
    void summaryAndStatus() {
        assertTrue(this.game.summary().contains("magie de Noël"));
        assertEquals(GameStatus.RUNNING, this.game.getStatus());
        assertEquals(Difficulty.NORMAL, this.game.getDifficulty());
        TurnReport report = this.game.endTurn();
        assertEquals(1, report.turn());
        assertEquals(1, this.game.getEngine().getTurn());
    }

    @Test
    void listenersAreNotified() {
        int[] calls = {0};
        this.game.addListener(report -> calls[0]++);
        this.game.endTurn();
        assertEquals(1, calls[0]);
    }

    @Test
    void finishedGameRefusesActions() {
        while (!this.game.getStatus().isOver()) {
            this.game.endTurn();
        }
        assertThrows(ActionLimitReachedException.class, () -> this.game.examine(this.building("Atelier des Jouets")));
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
        this.game.startClock();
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
