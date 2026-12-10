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
        this.workshop = new Workshop("Atelier", 200, 5);
        this.toyShop = new ToyShop("Boutique", 100, 5);
        this.elf = new Elf("Bushy", Sex.MALE, 200);
        this.child = new VisitingChild("Léo", Sex.MALE, 7);
        this.village = new VillageBuilder().named("Test").withMaxArea(1000).withMaxCapacity(3)
                .withBuilding(new SantaHouse(100)).withBuilding(new ClockTower(20))
                .withBuilding(this.workshop).withBuilding(this.toyShop)
                .withResident(this.elf, this.workshop).withResident(this.child, this.toyShop)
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
        assertEquals(2, this.village.getResidentCount());
        assertEquals(List.of(this.elf, this.child), this.village.getAllResidents());
        String description = this.village.describeAllResidents();
        assertTrue(description.contains("Bushy") && description.contains("Léo"));
        assertTrue(this.village.describe().contains("Test"));
        assertSame(Santa.INSTANCE, this.village.getSanta());
        assertEquals(1000, this.village.getMaxArea());
        assertEquals(3, this.village.getMaxCapacity());
        assertEquals("Test", this.village.getName());
    }

    @Test
    void totalMagicCountsChildrenTwice() {
        assertEquals(Resident.INITIAL_MAGIC * 3, this.village.getTotalMagic());
    }

    @Test
    void areaAndUniquenessAreEnforced() {
        assertThrows(VillageException.class, () -> this.village.addBuilding(new Workshop("Géant", 900, 5)));
        assertThrows(VillageException.class, () -> this.village.addBuilding(new ClockTower(10)));
        assertThrows(VillageException.class, () -> this.village.addBuilding(new SantaHouse(10)));
        assertThrows(VillageException.class, () -> this.village.addBuilding(new Workshop("atelier", 10, 5)));
        assertEquals(420, this.village.getUsedArea());
    }

    @Test
    void capacityIsEnforced() throws VillageException {
        this.village.addResident(new Elf("Holly", Sex.FEMALE, 100), this.workshop);
        assertThrows(VillageException.class, () -> this.village.addResident(new Elf("Ivy", Sex.FEMALE, 10), this.workshop));
        assertThrows(VillageException.class,
                () -> this.village.addResident(new Elf("Ivy", Sex.FEMALE, 10), new Workshop("Ailleurs", 10, 2)));
    }

    @Test
    void findsBuildingsAndResidents() throws VillageException {
        assertSame(this.workshop, this.village.findBuilding("ATELIER").orElseThrow());
        assertTrue(this.village.findBuilding("inconnu").isEmpty());
        assertSame(this.workshop, this.village.findBuildingOf(this.elf).orElseThrow());
        assertSame(this.elf, this.village.findResident(this.elf.getId()));
        assertThrows(ResidentNotFoundException.class, () -> this.village.findResident(-1));
        assertTrue(this.village.getClockTower().isPresent());
        assertTrue(this.village.getSantaHouse().isPresent());
        assertEquals(List.of(this.workshop, this.toyShop), this.village.getHostingBuildings());
        assertTrue(this.village.getStorehouses().isEmpty());
        assertTrue(this.village.getEnclosures().isEmpty());
        assertEquals(1, this.village.getBuildingsOfType(ToyShop.class).size());
    }

    @Test
    void rankingIsSortedByMagic() {
        this.elf.increaseMagic(30);
        assertEquals(List.of(this.elf, this.child), this.village.getRanking(new MergeSort()));
    }

    @Test
    void santaExaminesAndMaintains() throws VillageException {
        Santa santa = this.village.getSanta();
        assertTrue(santa.examine(this.workshop).contains("Bushy"));
        assertThrows(MaintenanceNotPossibleException.class, () -> santa.requestMaintenance(this.workshop));
        Building empty = new Storehouse("Réserve", 10, 5);
        assertThrows(MaintenanceNotPossibleException.class, () -> santa.requestMaintenance(empty));
        assertEquals("Père Noël", santa.toString());
    }

    @Test
    void santaTransfersResidents() throws VillageException {
        Santa santa = this.village.getSanta();
        santa.transfer(this.elf, this.workshop, this.toyShop);
        assertTrue(this.toyShop.getResidents().contains(this.elf));
        assertFalse(this.workshop.getResidents().contains(this.elf));
        assertThrows(ResidentNotFoundException.class, () -> santa.transfer(this.elf, this.workshop, this.toyShop));
        assertThrows(EntryRefusedException.class, () -> santa.transfer(this.elf, this.toyShop, this.toyShop));
    }

    @Test
    void refusedTransferKeepsResidentInPlace() throws VillageException {
        Dormitory femaleDorm = new Dormitory("Chalet", 50, 2, Sex.FEMALE);
        this.village.addBuilding(femaleDorm);
        assertThrows(EntryRefusedException.class, () -> this.village.getSanta().transfer(this.elf, this.workshop, femaleDorm));
        assertTrue(this.workshop.getResidents().contains(this.elf));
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
