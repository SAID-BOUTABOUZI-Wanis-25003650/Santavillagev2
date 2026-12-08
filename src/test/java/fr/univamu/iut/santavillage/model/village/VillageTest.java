package fr.univamu.iut.santavillage.model.village;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.univamu.iut.santavillage.exception.EntryRefusedException;
import fr.univamu.iut.santavillage.exception.MaintenanceNotPossibleException;
import fr.univamu.iut.santavillage.exception.ResidentNotFoundException;
import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.model.building.Building;
import fr.univamu.iut.santavillage.model.building.ClockTower;
import fr.univamu.iut.santavillage.model.building.Dormitory;
import fr.univamu.iut.santavillage.model.building.Enclosure;
import fr.univamu.iut.santavillage.model.building.SantaHouse;
import fr.univamu.iut.santavillage.model.building.Storehouse;
import fr.univamu.iut.santavillage.model.building.ToyShop;
import fr.univamu.iut.santavillage.model.building.Workshop;
import fr.univamu.iut.santavillage.model.resident.Elf;
import fr.univamu.iut.santavillage.model.resident.Reindeer;
import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.resident.Sex;
import fr.univamu.iut.santavillage.model.resident.VisitingChild;
import fr.univamu.iut.santavillage.model.resident.Werewolf;
import fr.univamu.iut.santavillage.util.sort.MergeSort;

class VillageTest {

    private Village village;
    private Workshop workshop;
    private ToyShop toyShop;
    private Elf elf;
    private VisitingChild child;

    @BeforeEach
    void setUp() throws VillageException {
        workshop = new Workshop("Atelier", 200, 5);
        toyShop = new ToyShop("Boutique", 100, 5);
        elf = new Elf("Bushy", Sex.MALE, 200);
        child = new VisitingChild("Léo", Sex.MALE, 7);
        village = new VillageBuilder().named("Test").withMaxArea(1000).withMaxCapacity(3)
                .withBuilding(new SantaHouse(100)).withBuilding(new ClockTower(20))
                .withBuilding(workshop).withBuilding(toyShop)
                .withResident(elf, workshop).withResident(child, toyShop)
                .build();
    }

    @Test
    void invalidVillageIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Village(" ", 10, 10));
        assertThrows(IllegalArgumentException.class, () -> new Village("V", 0, 10));
        assertThrows(IllegalArgumentException.class, () -> new Village("V", 10, 0));
    }

    @Test
    void countsAndDescribesResidents() {
        assertEquals(2, village.getResidentCount());
        assertEquals(List.of(elf, child), village.getAllResidents());
        String description = village.describeAllResidents();
        assertTrue(description.contains("Bushy") && description.contains("Léo"));
        assertTrue(village.describe().contains("Test"));
        assertSame(Santa.INSTANCE, village.getSanta());
        assertEquals(1000, village.getMaxArea());
        assertEquals(3, village.getMaxCapacity());
        assertEquals("Test", village.getName());
    }

    @Test
    void totalMagicCountsChildrenTwice() {
        assertEquals(Resident.INITIAL_MAGIC * 3, village.getTotalMagic());
    }

    @Test
    void areaAndUniquenessAreEnforced() {
        assertThrows(VillageException.class, () -> village.addBuilding(new Workshop("Géant", 900, 5)));
        assertThrows(VillageException.class, () -> village.addBuilding(new ClockTower(10)));
        assertThrows(VillageException.class, () -> village.addBuilding(new SantaHouse(10)));
        assertThrows(VillageException.class, () -> village.addBuilding(new Workshop("atelier", 10, 5)));
        assertEquals(420, village.getUsedArea());
    }

    @Test
    void capacityIsEnforced() throws VillageException {
        village.addResident(new Elf("Holly", Sex.FEMALE, 100), workshop);
        assertThrows(VillageException.class, () -> village.addResident(new Elf("Ivy", Sex.FEMALE, 10), workshop));
        assertThrows(VillageException.class,
                () -> village.addResident(new Elf("Ivy", Sex.FEMALE, 10), new Workshop("Ailleurs", 10, 2)));
    }

    @Test
    void findsBuildingsAndResidents() throws VillageException {
        assertSame(workshop, village.findBuilding("ATELIER").orElseThrow());
        assertTrue(village.findBuilding("inconnu").isEmpty());
        assertSame(workshop, village.findBuildingOf(elf).orElseThrow());
        assertSame(elf, village.findResident(elf.getId()));
        assertThrows(ResidentNotFoundException.class, () -> village.findResident(-1));
        assertTrue(village.getClockTower().isPresent());
        assertTrue(village.getSantaHouse().isPresent());
        assertEquals(List.of(workshop, toyShop), village.getHostingBuildings());
        assertTrue(village.getStorehouses().isEmpty());
        assertTrue(village.getEnclosures().isEmpty());
        assertEquals(1, village.getBuildingsOfType(ToyShop.class).size());
    }

    @Test
    void rankingIsSortedByMagic() {
        elf.increaseMagic(30);
        assertEquals(List.of(elf, child), village.getRanking(new MergeSort()));
    }

    @Test
    void santaExaminesAndMaintains() throws VillageException {
        Santa santa = village.getSanta();
        assertTrue(santa.examine(workshop).contains("Bushy"));
        assertThrows(MaintenanceNotPossibleException.class, () -> santa.requestMaintenance(workshop));
        Building empty = new Storehouse("Réserve", 10, 5);
        assertThrows(MaintenanceNotPossibleException.class, () -> santa.requestMaintenance(empty));
        assertEquals("Père Noël", santa.toString());
    }

    @Test
    void santaTransfersResidents() throws VillageException {
        Santa santa = village.getSanta();
        santa.transfer(elf, workshop, toyShop);
        assertTrue(toyShop.getResidents().contains(elf));
        assertFalse(workshop.getResidents().contains(elf));
        assertThrows(ResidentNotFoundException.class, () -> santa.transfer(elf, workshop, toyShop));
        assertThrows(EntryRefusedException.class, () -> santa.transfer(elf, toyShop, toyShop));
    }

    @Test
    void refusedTransferKeepsResidentInPlace() throws VillageException {
        Dormitory femaleDorm = new Dormitory("Chalet", 50, 2, Sex.FEMALE);
        village.addBuilding(femaleDorm);
        assertThrows(EntryRefusedException.class, () -> village.getSanta().transfer(elf, workshop, femaleDorm));
        assertTrue(workshop.getResidents().contains(elf));
    }

    @Test
    void packWerewolvesCannotBeTransferredIndividually() throws VillageException {
        Village wild = new Village("Sauvage", 5000, 20);
        Enclosure first = new Enclosure("Enclos 1", 500, 10, true);
        Enclosure second = new Enclosure("Enclos 2", 500, 10, true);
        wild.addBuilding(first);
        wild.addBuilding(second);
        Werewolf male = new Werewolf("M", Sex.MALE, 4);
        Werewolf female = new Werewolf("F", Sex.FEMALE, 4);
        wild.addResident(male, first);
        wild.addResident(female, first);
        wild.getColony().foundNewPacks();
        assertThrows(EntryRefusedException.class, () -> wild.getSanta().transfer(male, first, second));
        male.leavePack();
        wild.getSanta().transfer(male, first, second);
        assertTrue(second.getResidents().contains(male));
        assertThrows(EntryRefusedException.class, () -> wild.addResident(new Reindeer("R", Sex.MALE, 3), first));
    }
}
