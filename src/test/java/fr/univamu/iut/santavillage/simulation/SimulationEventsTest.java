package fr.univamu.iut.santavillage.simulation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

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
        this.workshop = new Workshop("Atelier", 100, 5);
        this.playground = new Playground("Aire", 300, 10);
        this.storehouse = new Storehouse("Réserve", 50, 10);
        this.elf = new Elf("Bushy", Sex.MALE, 100);
        this.child = new VisitingChild("Léo", Sex.MALE, 7);
        this.werewolf = new Werewolf("Loup", Sex.MALE, 4);
        this.village = new VillageBuilder().withBuilding(new ClockTower(10)).withBuilding(this.workshop)
                .withBuilding(this.playground).withBuilding(this.storehouse)
                .withResident(this.elf, this.workshop).withResident(this.child, this.playground).withResident(this.werewolf, this.playground)
                .build();
    }

    private static EventContext context(long seed) {
        return new EventContext(1, new SplittableRandom(seed));
    }

    @Test
    void needsMakeResidentsHungryOrTired() {
        for (long seed = 0; seed < 20; seed++) {
            new NeedsEvent().apply(this.village, context(seed));
        }
        for (Resident resident : this.village.getAllResidents()) {
            assertTrue(resident.getHunger() > 0 || resident.getFatigue() > 0);
        }
    }

    @Test
    void dirtinessEventuallyHappensAndIsLogged() {
        boolean logged = false;
        for (long seed = 0; seed < 50 && !logged; seed++) {
            logged = !new DirtinessEvent().apply(this.village, context(seed)).isEmpty();
        }
        assertTrue(logged);
        assertEquals(Cleanliness.GOOD, this.storehouse.getCleanliness());
    }

    @Test
    void restockFillsStorehouses() {
        for (long seed = 0; seed < 10; seed++) {
            new RestockEvent().apply(this.village, context(seed));
        }
        assertTrue(this.storehouse.getTotalQuantity() > 0);
    }

    @Test
    void soundsAreLimitedInLog() {
        for (long seed = 0; seed < 30; seed++) {
            assertTrue(new SoundEvent().apply(this.village, context(seed)).size() <= SoundEvent.MAX_LOGGED);
        }
    }

    @Test
    void pranksAffectHumanoidsAndCreatures() throws VillageException {
        Playground other = new Playground("Autre aire", 300, 10);
        this.village.addBuilding(other);
        Elf prankster = new Elf("Farceur", Sex.MALE, 50);
        VisitingChild witness = new VisitingChild("Inès", Sex.FEMALE, 8);
        LivingSnowman victim = new LivingSnowman("Givre", Sex.MALE, 1);
        this.village.addResident(prankster, other);
        this.village.addResident(witness, other);
        this.village.addResident(victim, other);
        prankster.becomePrankster(5);
        List<String> log = new PrankEvent().apply(this.village, context(1));
        assertTrue(log.stream().anyMatch(line -> line.contains("Farceur")));
        assertEquals(Resident.INITIAL_MAGIC + PrankEvent.PRANK_EFFECT, witness.getChristmasMagic());
        assertEquals(Resident.INITIAL_MAGIC - PrankEvent.PRANK_EFFECT, victim.getChristmasMagic());
    }

    @Test
    void fatalEncounterProbabilityDependsOnContext() {
        double awake = FatalEncounterEvent.probability(this.child, this.werewolf);
        this.child.makeSound();
        double noisy = FatalEncounterEvent.probability(this.child, this.werewolf);
        this.child.rest();
        double resting = FatalEncounterEvent.probability(this.child, this.werewolf);
        assertTrue(awake < noisy && noisy < resting);
        assertTrue(FatalEncounterEvent.probability(this.child, new LivingSnowman("Givre", Sex.MALE, 1)) < awake);
    }

    @Test
    void fatalEncounterDevoursAndShocksWitnesses() throws VillageException {
        VisitingChild witness = new VisitingChild("Inès", Sex.FEMALE, 8);
        this.village.addResident(witness, this.playground);
        boolean devoured = false;
        for (long seed = 0; seed < 2000 && !devoured; seed++) {
            this.child.rest();
            witness.rest();
            devoured = !new FatalEncounterEvent().apply(this.village, context(seed)).isEmpty();
        }
        assertTrue(devoured);
        assertTrue(!this.child.isAlive() || !witness.isAlive());
        Resident survivor = this.child.isAlive() ? this.child : witness;
        assertTrue(survivor.getChristmasMagic() <= Resident.INITIAL_MAGIC);
        assertFalse(this.playground.getResidents().contains(this.child.isAlive() ? witness : this.child));
    }

    @Test
    void sleepingResidentsDoNotSeePranks() throws VillageException {
        Playground other = new Playground("Autre aire", 300, 10);
        this.village.addBuilding(other);
        Elf prankster = new Elf("Farceur", Sex.MALE, 50);
        VisitingChild sleeper = new VisitingChild("Inès", Sex.FEMALE, 8);
        this.village.addResident(prankster, other);
        this.village.addResident(sleeper, other);
        sleeper.rest();
        prankster.becomePrankster(5);
        new PrankEvent().apply(this.village, context(1));
        assertEquals(Resident.INITIAL_MAGIC, sleeper.getChristmasMagic());
    }

    @Test
    void onlyAwakeHumanoidsWitnessFatalEncounter() throws VillageException {
        for (long seed = 0; seed < 5000; seed++) {
            Playground place = new Playground("Clairière", 300, 10);
            VisitingChild prey = new VisitingChild("Proie", Sex.MALE, 7);
            Elf awake = new Elf("Éveillé", Sex.MALE, 100);
            Elf sleeper = new Elf("Dormeur", Sex.MALE, 100);
            Village scene = new VillageBuilder().withBuilding(new ClockTower(10)).withBuilding(place)
                    .withResident(prey, place).withResident(awake, place).withResident(sleeper, place)
                    .withResident(new Werewolf("Loup", Sex.MALE, 4), place).build();
            prey.rest();
            sleeper.rest();
            new FatalEncounterEvent().apply(scene, context(seed));
            if (!prey.isAlive() && awake.isAlive() && sleeper.isAlive()) {
                assertEquals(Resident.INITIAL_MAGIC - FatalEncounterEvent.WITNESS_MAGIC_LOSS, awake.getChristmasMagic());
                assertEquals(Resident.INITIAL_MAGIC, sleeper.getChristmasMagic());
                return;
            }
        }
        fail("Aucune rencontre funèbre obtenue.");
    }
}
