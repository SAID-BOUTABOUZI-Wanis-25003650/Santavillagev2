package fr.univamu.iut.santavillage.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.SplittableRandom;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.model.building.Cleanliness;
import fr.univamu.iut.santavillage.model.building.ClockTower;
import fr.univamu.iut.santavillage.model.building.Playground;
import fr.univamu.iut.santavillage.model.building.Storehouse;
import fr.univamu.iut.santavillage.model.building.Workshop;
import fr.univamu.iut.santavillage.model.resident.Elf;
import fr.univamu.iut.santavillage.model.resident.LivingSnowman;
import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.resident.Sex;
import fr.univamu.iut.santavillage.model.resident.VisitingChild;
import fr.univamu.iut.santavillage.model.resident.Werewolf;
import fr.univamu.iut.santavillage.model.village.Village;
import fr.univamu.iut.santavillage.model.village.VillageBuilder;
import fr.univamu.iut.santavillage.simulation.event.DirtinessEvent;
import fr.univamu.iut.santavillage.simulation.event.FatalEncounterEvent;
import fr.univamu.iut.santavillage.simulation.event.NeedsEvent;
import fr.univamu.iut.santavillage.simulation.event.PrankEvent;
import fr.univamu.iut.santavillage.simulation.event.RestockEvent;
import fr.univamu.iut.santavillage.simulation.event.SimulationEvent.EventContext;
import fr.univamu.iut.santavillage.simulation.event.SoundEvent;

class SimulationEventsTest {

    private Village village;
    private Workshop workshop;
    private Playground playground;
    private Storehouse storehouse;
    private Elf elf;
    private VisitingChild child;
    private Werewolf werewolf;

    @BeforeEach
    void setUp() throws VillageException {
        workshop = new Workshop("Atelier", 100, 5);
        playground = new Playground("Aire", 300, 10);
        storehouse = new Storehouse("Réserve", 50, 10);
        elf = new Elf("Bushy", Sex.MALE, 100);
        child = new VisitingChild("Léo", Sex.MALE, 7);
        werewolf = new Werewolf("Loup", Sex.MALE, 4);
        village = new VillageBuilder().withBuilding(new ClockTower(10)).withBuilding(workshop)
                .withBuilding(playground).withBuilding(storehouse)
                .withResident(elf, workshop).withResident(child, playground).withResident(werewolf, playground)
                .build();
    }

    private static EventContext context(long seed) {
        return new EventContext(1, new SplittableRandom(seed));
    }

    @Test
    void needsMakeResidentsHungryOrTired() {
        for (long seed = 0; seed < 20; seed++) {
            new NeedsEvent().apply(village, context(seed));
        }
        for (Resident resident : village.getAllResidents()) {
            assertTrue(resident.getHunger() > 0 || resident.getFatigue() > 0);
        }
    }

    @Test
    void dirtinessEventuallyHappensAndIsLogged() {
        boolean logged = false;
        for (long seed = 0; seed < 50 && !logged; seed++) {
            logged = !new DirtinessEvent().apply(village, context(seed)).isEmpty();
        }
        assertTrue(logged);
        assertEquals(Cleanliness.GOOD, storehouse.getCleanliness());
    }

    @Test
    void restockFillsStorehouses() {
        for (long seed = 0; seed < 10; seed++) {
            new RestockEvent().apply(village, context(seed));
        }
        assertTrue(storehouse.getTotalQuantity() > 0);
    }

    @Test
    void soundsAreLimitedInLog() {
        for (long seed = 0; seed < 30; seed++) {
            assertTrue(new SoundEvent().apply(village, context(seed)).size() <= SoundEvent.MAX_LOGGED);
        }
    }

    @Test
    void pranksAffectHumanoidsAndCreatures() throws VillageException {
        Playground other = new Playground("Autre aire", 300, 10);
        village.addBuilding(other);
        Elf prankster = new Elf("Farceur", Sex.MALE, 50);
        VisitingChild witness = new VisitingChild("Inès", Sex.FEMALE, 8);
        LivingSnowman victim = new LivingSnowman("Givre", Sex.MALE, 1);
        village.addResident(prankster, other);
        village.addResident(witness, other);
        village.addResident(victim, other);
        prankster.becomePrankster(5);
        List<String> log = new PrankEvent().apply(village, context(1));
        assertTrue(log.stream().anyMatch(line -> line.contains("Farceur")));
        assertEquals(Resident.INITIAL_MAGIC + PrankEvent.PRANK_EFFECT, witness.getChristmasMagic());
        assertEquals(Resident.INITIAL_MAGIC - PrankEvent.PRANK_EFFECT, victim.getChristmasMagic());
    }

    @Test
    void fatalEncounterProbabilityDependsOnContext() {
        double awake = FatalEncounterEvent.probability(child, werewolf);
        child.makeSound();
        double noisy = FatalEncounterEvent.probability(child, werewolf);
        child.rest();
        double resting = FatalEncounterEvent.probability(child, werewolf);
        assertTrue(awake < noisy && noisy < resting);
        assertTrue(FatalEncounterEvent.probability(child, new LivingSnowman("Givre", Sex.MALE, 1)) < awake);
    }

    @Test
    void fatalEncounterDevoursAndShocksWitnesses() throws VillageException {
        VisitingChild witness = new VisitingChild("Inès", Sex.FEMALE, 8);
        village.addResident(witness, playground);
        boolean devoured = false;
        for (long seed = 0; seed < 2000 && !devoured; seed++) {
            child.rest();
            witness.rest();
            devoured = !new FatalEncounterEvent().apply(village, context(seed)).isEmpty();
        }
        assertTrue(devoured);
        assertTrue(!child.isAlive() || !witness.isAlive());
        Resident survivor = child.isAlive() ? child : witness;
        assertTrue(survivor.getChristmasMagic() <= Resident.INITIAL_MAGIC);
        assertFalse(playground.getResidents().contains(child.isAlive() ? witness : child));
    }
}
