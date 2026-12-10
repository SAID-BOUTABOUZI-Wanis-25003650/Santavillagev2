package fr.univamu.iut.santavillage.model.building;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.univamu.iut.santavillage.exception.BuildingFullException;
import fr.univamu.iut.santavillage.exception.EntryRefusedException;
import fr.univamu.iut.santavillage.exception.MaintenanceNotPossibleException;
import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.model.resident.Elf;
import fr.univamu.iut.santavillage.model.resident.Reindeer;
import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.resident.Sex;

class BuildingTest {

    private Workshop workshop;
    private Elf elf;

    @BeforeEach
    void setUp() {
        this.workshop = new Workshop("Atelier", 100, 2);
        this.elf = new Elf("Bushy", Sex.MALE, 100);
    }

    @Test
    void invalidConstructionIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Workshop(" ", 10, 1));
        assertThrows(IllegalArgumentException.class, () -> new Workshop("A", 0, 1));
        assertThrows(IllegalArgumentException.class, () -> new Workshop("A", 10, -1));
        assertThrows(IllegalArgumentException.class, () -> new Workshop("A", 10, 0));
    }

    @Test
    void welcomeAndRemove() throws VillageException {
        this.workshop.welcome(this.elf);
        assertEquals(1, this.workshop.getResidentCount());
        assertTrue(this.workshop.getResidents().contains(this.elf));
        assertThrows(EntryRefusedException.class, () -> this.workshop.welcome(this.elf));
        assertTrue(this.workshop.remove(this.elf));
        assertFalse(this.workshop.remove(this.elf));
    }

    @Test
    void residentsViewIsReadOnly() throws VillageException {
        this.workshop.welcome(this.elf);
        List<? extends Resident> residents = this.workshop.getResidents();
        assertThrows(UnsupportedOperationException.class, residents::clear);
    }

    @Test
    void capacityIsEnforced() throws VillageException {
        this.workshop.welcome(this.elf);
        this.workshop.welcome(new Elf("Pepper", Sex.MALE, 10));
        assertTrue(this.workshop.isFull());
        assertThrows(BuildingFullException.class, () -> this.workshop.welcome(new Elf("Ivy", Sex.FEMALE, 10)));
    }

    @Test
    void creaturesAreRefused() {
        assertFalse(this.workshop.admits(new Reindeer("Comète", Sex.MALE, 3)));
        assertThrows(EntryRefusedException.class, () -> this.workshop.welcome(new Reindeer("Comète", Sex.MALE, 3)));
    }

    @Test
    void deadResidentIsRefusedAndRemovedDuringActivities() throws VillageException {
        Elf ghost = new Elf("Fantôme", Sex.MALE, 10);
        ghost.die();
        assertThrows(EntryRefusedException.class, () -> this.workshop.welcome(ghost));
        this.workshop.welcome(this.elf);
        this.elf.die();
        this.workshop.runActivities(new Random(1));
        assertEquals(0, this.workshop.getResidentCount());
    }

    @Test
    void maintenanceRequiresDirtyAndEmptyBuilding() throws VillageException {
        assertThrows(MaintenanceNotPossibleException.class, this.workshop::maintain);
        this.workshop.getDirty();
        this.workshop.getDirty();
        assertEquals(Cleanliness.BAD, this.workshop.getCleanliness());
        this.workshop.welcome(this.elf);
        assertFalse(this.workshop.canBeMaintained());
        assertThrows(MaintenanceNotPossibleException.class, this.workshop::maintain);
        this.workshop.remove(this.elf);
        assertTrue(this.workshop.canBeMaintained());
        this.workshop.maintain();
        assertEquals(Cleanliness.GOOD, this.workshop.getCleanliness());
    }

    @Test
    void dirtyBuildingDrainsMagic() throws VillageException {
        this.workshop.getDirty();
        this.workshop.getDirty();
        this.workshop.welcome(this.elf);
        int before = this.elf.getChristmasMagic();
        this.workshop.runActivities(new Random(1));
        // -1 (saleté) +4 (travail)
        assertEquals(before - ResidentBuilding.DIRTY_MAGIC_LOSS + 4, this.elf.getChristmasMagic());
    }

    @Test
    void workshopMakesToys() throws VillageException {
        this.workshop.welcome(this.elf);
        this.workshop.runActivities(new Random(1));
        assertEquals(1, this.workshop.getToysMade());
        assertTrue(this.elf.isWorking());
        assertTrue(this.workshop.describe().contains("Bushy"));
    }

    @Test
    void totalMagicSumsContributions() throws VillageException {
        this.workshop.welcome(this.elf);
        assertEquals(this.elf.getMagicContribution(), this.workshop.getTotalMagic());
    }

    @Test
    void cleanlinessDegradation() {
        assertEquals(Cleanliness.CORRECT, Cleanliness.GOOD.degrade(1));
        assertEquals(Cleanliness.BAD, Cleanliness.GOOD.degrade(5));
        assertThrows(IllegalArgumentException.class, () -> Cleanliness.GOOD.degrade(-1));
        assertTrue(Cleanliness.BAD.isDirty());
    }
}
