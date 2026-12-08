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
        workshop = new Workshop("Atelier", 100, 2);
        elf = new Elf("Bushy", Sex.MALE, 100);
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
        workshop.welcome(elf);
        assertEquals(1, workshop.getResidentCount());
        assertTrue(workshop.getResidents().contains(elf));
        assertThrows(EntryRefusedException.class, () -> workshop.welcome(elf));
        assertTrue(workshop.remove(elf));
        assertFalse(workshop.remove(elf));
    }

    @Test
    void residentsViewIsReadOnly() throws VillageException {
        workshop.welcome(elf);
        List<? extends Resident> residents = workshop.getResidents();
        assertThrows(UnsupportedOperationException.class, residents::clear);
    }

    @Test
    void capacityIsEnforced() throws VillageException {
        workshop.welcome(elf);
        workshop.welcome(new Elf("Pepper", Sex.MALE, 10));
        assertTrue(workshop.isFull());
        assertThrows(BuildingFullException.class, () -> workshop.welcome(new Elf("Ivy", Sex.FEMALE, 10)));
    }

    @Test
    void creaturesAreRefused() {
        assertFalse(workshop.admits(new Reindeer("Comète", Sex.MALE, 3)));
        assertThrows(EntryRefusedException.class, () -> workshop.welcome(new Reindeer("Comète", Sex.MALE, 3)));
    }

    @Test
    void deadResidentIsRefusedAndRemovedDuringActivities() throws VillageException {
        Elf ghost = new Elf("Fantôme", Sex.MALE, 10);
        ghost.die();
        assertThrows(EntryRefusedException.class, () -> workshop.welcome(ghost));
        workshop.welcome(elf);
        elf.die();
        workshop.runActivities(new Random(1));
        assertEquals(0, workshop.getResidentCount());
    }

    @Test
    void maintenanceRequiresDirtyAndEmptyBuilding() throws VillageException {
        assertThrows(MaintenanceNotPossibleException.class, workshop::maintain);
        workshop.getDirty();
        workshop.getDirty();
        assertEquals(Cleanliness.BAD, workshop.getCleanliness());
        workshop.welcome(elf);
        assertFalse(workshop.canBeMaintained());
        assertThrows(MaintenanceNotPossibleException.class, workshop::maintain);
        workshop.remove(elf);
        assertTrue(workshop.canBeMaintained());
        workshop.maintain();
        assertEquals(Cleanliness.GOOD, workshop.getCleanliness());
    }

    @Test
    void dirtyBuildingDrainsMagic() throws VillageException {
        workshop.getDirty();
        workshop.getDirty();
        workshop.welcome(elf);
        int before = elf.getChristmasMagic();
        workshop.runActivities(new Random(1));
        // -1 (saleté) +4 (travail)
        assertEquals(before - ResidentBuilding.DIRTY_MAGIC_LOSS + 4, elf.getChristmasMagic());
    }

    @Test
    void workshopMakesToys() throws VillageException {
        workshop.welcome(elf);
        workshop.runActivities(new Random(1));
        assertEquals(1, workshop.getToysMade());
        assertTrue(elf.isWorking());
        assertTrue(workshop.describe().contains("Bushy"));
    }

    @Test
    void totalMagicSumsContributions() throws VillageException {
        workshop.welcome(elf);
        assertEquals(elf.getMagicContribution(), workshop.getTotalMagic());
    }

    @Test
    void cleanlinessDegradation() {
        assertEquals(Cleanliness.CORRECT, Cleanliness.GOOD.degrade(1));
        assertEquals(Cleanliness.BAD, Cleanliness.GOOD.degrade(5));
        assertThrows(IllegalArgumentException.class, () -> Cleanliness.GOOD.degrade(-1));
        assertTrue(Cleanliness.BAD.isDirty());
    }
}
