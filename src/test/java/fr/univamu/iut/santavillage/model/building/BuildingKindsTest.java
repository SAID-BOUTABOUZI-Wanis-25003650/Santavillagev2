package fr.univamu.iut.santavillage.model.building;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.LocalTime;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.Test;

import fr.univamu.iut.santavillage.exception.EntryRefusedException;
import fr.univamu.iut.santavillage.exception.MaintenanceNotPossibleException;
import fr.univamu.iut.santavillage.exception.OutOfStockException;
import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.model.food.Food;
import fr.univamu.iut.santavillage.model.resident.Activity;
import fr.univamu.iut.santavillage.model.resident.ChristmasFairy;
import fr.univamu.iut.santavillage.model.resident.Elf;
import fr.univamu.iut.santavillage.model.resident.LivingSnowman;
import fr.univamu.iut.santavillage.model.resident.NorthernSpirit;
import fr.univamu.iut.santavillage.model.resident.PostalElf;
import fr.univamu.iut.santavillage.model.resident.Reindeer;
import fr.univamu.iut.santavillage.model.resident.ResidentType;
import fr.univamu.iut.santavillage.model.resident.Sex;
import fr.univamu.iut.santavillage.model.resident.VisitingChild;
import fr.univamu.iut.santavillage.model.resident.Werewolf;

class BuildingKindsTest {

    private final Random random = new Random(7);

    @Test
    void dormitoryIsNotMixedAndLetsRest() throws VillageException {
        Dormitory dormitory = new Dormitory("Chalet des lutins", 80, 4, Sex.MALE);
        Elf elf = new Elf("Bushy", Sex.MALE, 100);
        elf.tire(30);
        dormitory.welcome(elf);
        assertFalse(dormitory.admits(new Elf("Ivy", Sex.FEMALE, 10)));
        assertFalse(dormitory.admits(new Reindeer("Comète", Sex.MALE, 2)));
        dormitory.runActivities(this.random);
        assertTrue(elf.isResting());
        assertTrue(dormitory.getKindName().contains("masculin"));
    }

    @Test
    void enclosureHostsOneCreatureTypeAtATime() throws VillageException {
        Enclosure enclosure = new Enclosure("Enclos", 300, 5, true);
        assertNull(enclosure.getHostedType());
        Reindeer reindeer = new Reindeer("Comète", Sex.MALE, 3);
        enclosure.welcome(reindeer);
        assertEquals(ResidentType.REINDEER, enclosure.getHostedType());
        assertTrue(enclosure.admits(new Reindeer("Danseuse", Sex.FEMALE, 3)));
        assertFalse(enclosure.admits(new Werewolf("Fripon", Sex.MALE, 3)));
        assertFalse(enclosure.admits(new Elf("Bushy", Sex.MALE, 3)));
        reindeer.tire(Enclosure.REST_THRESHOLD);
        enclosure.runActivities(this.random);
        assertTrue(reindeer.isResting());
    }

    @Test
    void confectioneryFeedsFromStorehouse() throws VillageException {
        Storehouse storehouse = new Storehouse("Réserve", 50, 10);
        Confectionery confectionery = new Confectionery("Confiserie", 60, 5, storehouse);
        Reindeer reindeer = new Reindeer("Comète", Sex.MALE, 3);
        reindeer.starve(50);
        confectionery.welcome(reindeer);
        List<String> log = confectionery.runActivities(this.random);
        assertEquals(1, log.size());
        assertEquals(50, reindeer.getHunger());

        storehouse.store(Food.OATMEAL, 1);
        confectionery.runActivities(this.random);
        assertEquals(50 - Food.OATMEAL.getNutritionalValue(), reindeer.getHunger());
        assertEquals(0, storehouse.getQuantity(Food.OATMEAL));
        assertEquals(storehouse, confectionery.getSupplier());
    }

    @Test
    void postOfficeOnlyForPostalElves() throws VillageException {
        PostOffice postOffice = new PostOffice("Poste", 40, 3);
        PostalElf postman = new PostalElf("Pepper", Sex.MALE, 50);
        postOffice.welcome(postman);
        assertFalse(postOffice.admits(new Elf("Bushy", Sex.MALE, 3)));
        postOffice.runActivities(this.random);
        assertEquals(1, postman.getSortedLetters());
    }

    @Test
    void magicSchoolOnlyForFantasticBeings() throws VillageException {
        MagicSchool school = new MagicSchool("École", 120, 5);
        NorthernSpirit spirit = new NorthernSpirit("Aurore", Sex.FEMALE, 800);
        school.welcome(spirit);
        assertTrue(school.admits(new ChristmasFairy("Clochette", Sex.FEMALE, 10)));
        assertFalse(school.admits(new Reindeer("Comète", Sex.MALE, 3)));
        assertFalse(school.admits(new PostalElf("Pepper", Sex.MALE, 3)));
        school.runActivities(this.random);
        assertEquals(Activity.BEING_FANTASTIC, spirit.getActivity());
    }

    @Test
    void toyShopEntertainsAndRefusesCreatures() throws VillageException {
        ToyShop shop = new ToyShop("Boutique", 70, 5);
        VisitingChild child = new VisitingChild("Luna", Sex.FEMALE, 7);
        shop.welcome(child);
        assertThrows(EntryRefusedException.class, () -> shop.welcome(new Reindeer("Comète", Sex.MALE, 3)));
        int before = child.getChristmasMagic();
        shop.runActivities(this.random);
        assertEquals(before + 3, child.getChristmasMagic());
    }

    @Test
    void childrenHaveFunEverywhere() throws VillageException {
        Dormitory dormitory = new Dormitory("Chalet", 80, 4, Sex.FEMALE);
        VisitingChild child = new VisitingChild("Luna", Sex.FEMALE, 7);
        dormitory.welcome(child);
        dormitory.runActivities(this.random);
        assertEquals(Activity.HAVING_FUN, child.getActivity());
    }

    @Test
    void playgroundIsOpenAndGetsDirtyFaster() throws VillageException {
        Playground playground = new Playground("Aire", 500, 10);
        assertTrue(playground.isOpen());
        playground.getDirty();
        assertEquals(Cleanliness.BAD, playground.getCleanliness());
        Elf elf = new Elf("Bushy", Sex.MALE, 3);
        LivingSnowman snowman = new LivingSnowman("Givre", Sex.MALE, 1);
        playground.welcome(elf);
        playground.welcome(snowman);
        assertFalse(playground.admits(new Reindeer("Comète", Sex.MALE, 3)));
        for (int turn = 0; turn < 10; turn++) {
            playground.runActivities(this.random);
            elf.passTime();
            snowman.passTime();
        }
        assertTrue(snowman.isAlive());
    }

    @Test
    void snowmanMeltsInsideClosedBuilding() throws VillageException {
        MagicSchool school = new MagicSchool("École", 120, 5);
        LivingSnowman snowman = new LivingSnowman("Givre", Sex.MALE, 1);
        school.welcome(snowman);
        List<String> log = List.of();
        for (int turn = 0; turn <= LivingSnowman.MAX_INDOOR_TURNS; turn++) {
            log = school.runActivities(this.random);
        }
        assertFalse(snowman.isAlive());
        assertEquals(0, school.getResidentCount());
        assertTrue(log.get(0).contains("fondu"));
    }

    @Test
    void storehouseLimitsQuantities() throws OutOfStockException {
        Storehouse storehouse = new Storehouse("Réserve", 50, 5);
        assertEquals(5, storehouse.store(Food.CANDY, 8));
        assertEquals(0, storehouse.store(Food.CANDY, 1));
        storehouse.take(Food.CANDY);
        assertEquals(4, storehouse.getQuantity(Food.CANDY));
        assertThrows(OutOfStockException.class, () -> storehouse.take(Food.BISCUIT));
        storehouse.store(Food.BISCUIT, 1);
        assertEquals(Food.BISCUIT, storehouse.takeMostNourishing());
        assertEquals(4, storehouse.getTotalQuantity());
        assertEquals(4, storehouse.getStock().get(Food.CANDY));
        assertThrows(IllegalArgumentException.class, () -> storehouse.store(Food.CANDY, -1));
        assertThrows(IllegalArgumentException.class, () -> new Storehouse("R", 10, 0));
        assertTrue(storehouse.describe().contains("bonbon=4"));
    }

    @Test
    void storehouseNeedsNoMaintenanceAndHostsNobody() {
        Storehouse storehouse = new Storehouse("Réserve", 50, 5);
        storehouse.getDirty();
        assertEquals(Cleanliness.GOOD, storehouse.getCleanliness());
        assertThrows(MaintenanceNotPossibleException.class, storehouse::maintain);
        assertFalse(storehouse.canHostResidents());
        assertThrows(EntryRefusedException.class, () -> storehouse.welcome(new Elf("Bushy", Sex.MALE, 3)));
        assertFalse(storehouse.remove(new Elf("Bushy", Sex.MALE, 3)));
        assertTrue(storehouse.runActivities(this.random).isEmpty());
    }

    @Test
    void santaHouseHostsNobody() {
        SantaHouse house = new SantaHouse(200);
        assertFalse(house.admits(new Elf("Bushy", Sex.MALE, 3)));
        assertEquals(0, house.getResidentCount());
    }

    @Test
    void clockTowerTellsTimeAndMagic() {
        ClockTower tower = new ClockTower(30);
        assertEquals(ClockTower.START_TIME, tower.getTime());
        tower.advance(Duration.ofHours(17));
        assertEquals(LocalTime.of(1, 0), tower.getTime());
        assertEquals(2, tower.getDay());
        assertEquals("jour 2, 01:00", tower.tellTime());
        tower.recordMagic(1234);
        assertEquals(1234, tower.getTotalMagic());
        assertTrue(tower.describe().contains("1234"));
        assertThrows(IllegalArgumentException.class, () -> tower.advance(Duration.ofMinutes(-1)));
    }
}
