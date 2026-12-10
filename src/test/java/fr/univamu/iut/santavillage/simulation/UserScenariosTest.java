package fr.univamu.iut.santavillage.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.model.building.Building;
import fr.univamu.iut.santavillage.model.building.BuildingType;
import fr.univamu.iut.santavillage.model.building.Cleanliness;
import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.resident.Werewolf;
import fr.univamu.iut.santavillage.model.village.Village;
import fr.univamu.iut.santavillage.model.werewolf.Pack;

/**
 * Tests d'acceptation reprenant les scénarios du manuel d'utilisation.
 */
class UserScenariosTest {

    private SantaVillageGame game;
    private Village village;

    @BeforeEach
    void setUp() throws VillageException {
        this.game = SantaVillageGame.newDefaultGame(Difficulty.NORMAL, 2026);
        this.village = this.game.getVillage();
    }

    @AfterEach
    void tearDown() {
        this.game.close();
    }

    private Building building(String name) {
        return this.village.findBuilding(name).orElseThrow();
    }

    private Resident resident(String name) {
        return this.village.getAllResidents().stream().filter(r -> r.getName().equals(name)).findFirst().orElseThrow();
    }

    @Test
    void scenarioFeedAHungryElf() throws VillageException {
        Resident bushy = this.resident("Bushy");
        bushy.starve(60);
        int hunger = bushy.getHunger();
        this.game.transfer(bushy, this.building("Confiserie Sucre d'Orge"));
        this.game.endTurn();
        assertTrue(bushy.getHunger() < hunger);
    }

    @Test
    void scenarioMaintainADirtyBuilding() throws VillageException {
        Building tearoom = this.building("Salon de thé du Nord");
        tearoom.getDirty();
        tearoom.getDirty();
        assertEquals(Cleanliness.BAD, tearoom.getCleanliness());
        this.game.requestMaintenance(tearoom);
        assertEquals(Cleanliness.GOOD, tearoom.getCleanliness());
    }

    @Test
    void scenarioFoundASecondPack() throws VillageException {
        Werewolf nyx = (Werewolf) this.resident("Nyx");
        assertTrue(nyx.isSolitary());
        this.game.transfer(nyx, this.building("Enclos de la forêt"));
        this.game.endTurn();
        Pack newPack = this.village.getColony().getPack(this.village.getEnclosures().get(1)).orElseThrow();
        assertSame(newPack, nyx.getPack());
        assertEquals(2, this.village.getColony().getPacks().size());
        assertFalse(newPack.getAlphaCouple().isEmpty());
    }

    @Test
    void scenarioBuildANewWorkshop() throws VillageException {
        Building built = this.game.build(BuildingType.WORKSHOP, "Atelier des lutins");
        this.game.transfer(this.resident("Bushy"), built);
        assertEquals(1, built.getResidentCount());
    }
}
