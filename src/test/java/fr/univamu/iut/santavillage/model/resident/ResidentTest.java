package fr.univamu.iut.santavillage.model.resident;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;
import fr.univamu.iut.santavillage.model.food.Food;

class ResidentTest {

    private PostalElf postman;

    @BeforeEach
    void setUp() {
        this.postman = new PostalElf("Pepper", Sex.MALE, 120);
    }

    @Test
    void newResidentIsHealthy() {
        assertEquals("Pepper", this.postman.getName());
        assertEquals(Sex.MALE, this.postman.getSex());
        assertEquals(120, this.postman.getAge());
        assertEquals(0, this.postman.getHunger());
        assertEquals(0, this.postman.getFatigue());
        assertEquals(Resident.INITIAL_MAGIC, this.postman.getChristmasMagic());
        assertTrue(this.postman.isAlive());
        assertFalse(this.postman.isResting());
    }

    @Test
    void invalidConstructionIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Reindeer(" ", Sex.MALE, 2));
        assertThrows(IllegalArgumentException.class, () -> new Reindeer("Comète", Sex.MALE, -1));
        assertThrows(NullPointerException.class, () -> new Reindeer("Comète", null, 2));
    }

    @Test
    void eatingReducesHunger() throws ActionNotAllowedException {
        this.postman.starve(50);
        this.postman.eat(Food.OATMEAL);
        assertEquals(50 - Food.OATMEAL.getNutritionalValue(), this.postman.getHunger());
        assertEquals(Activity.EATING, this.postman.getActivity());
    }

    @Test
    void hungerNeverGoesBelowZero() throws ActionNotAllowedException {
        this.postman.eat(Food.OATMEAL);
        assertEquals(0, this.postman.getHunger());
    }

    @Test
    void restingResidentCannotEat() {
        this.postman.rest();
        assertTrue(this.postman.isResting());
        assertThrows(ActionNotAllowedException.class, () -> this.postman.eat(Food.BISCUIT));
    }

    @Test
    void restingRecoversFatigueAndWakesUp() {
        this.postman.tire(20);
        this.postman.rest();
        this.postman.passTime();
        assertEquals(20 - Resident.REST_RECOVERY, this.postman.getFatigue());
        assertTrue(this.postman.isResting());
        this.postman.passTime();
        assertEquals(0, this.postman.getFatigue());
        assertFalse(this.postman.isResting());
    }

    @Test
    void timeMakesResidentHungryAndTired() {
        this.postman.passTime();
        assertEquals(Resident.TIME_HUNGER, this.postman.getHunger());
        assertEquals(Resident.TIME_FATIGUE, this.postman.getFatigue());
    }

    @Test
    void distressDecreasesMagic() {
        this.postman.starve(Resident.DISTRESS_THRESHOLD);
        this.postman.passTime();
        assertEquals(Resident.INITIAL_MAGIC - Resident.DISTRESS_MAGIC_LOSS, this.postman.getChristmasMagic());
    }

    @Test
    void magicIsBounded() {
        this.postman.increaseMagic(500);
        assertEquals(Resident.MAX_GAUGE, this.postman.getChristmasMagic());
        this.postman.decreaseMagic(500);
        assertEquals(Resident.MIN_GAUGE, this.postman.getChristmasMagic());
        assertThrows(IllegalArgumentException.class, () -> this.postman.increaseMagic(-1));
    }

    @Test
    void workIncreasesMagicFatigueAndHunger() throws ActionNotAllowedException {
        this.postman.work();
        assertEquals(Resident.INITIAL_MAGIC + Humanoid.WORK_MAGIC_GAIN, this.postman.getChristmasMagic());
        assertEquals(Resident.ACTIVITY_FATIGUE, this.postman.getFatigue());
        assertEquals(Resident.ACTIVITY_HUNGER, this.postman.getHunger());
        assertTrue(this.postman.isWorking());
        assertEquals(1, this.postman.getSortedLetters());
    }

    @Test
    void soundMakesResidentNoisyUntilNextTurn() {
        String sound = this.postman.makeSound();
        assertTrue(sound.contains("Pepper"));
        assertTrue(this.postman.isNoisy());
        this.postman.passTime();
        assertFalse(this.postman.isNoisy());
    }

    @Test
    void movingWakesTheResidentUp() throws ActionNotAllowedException {
        this.postman.rest();
        String description = this.postman.move("la poste");
        assertTrue(description.contains("la poste"));
        assertFalse(this.postman.isResting());
    }

    @Test
    void deadResidentCannotActNorContribute() {
        this.postman.die();
        assertFalse(this.postman.isAlive());
        assertEquals(0, this.postman.getMagicContribution());
        assertThrows(ActionNotAllowedException.class, () -> this.postman.move("ailleurs"));
        assertThrows(ActionNotAllowedException.class, this.postman::work);
    }

    @Test
    void humanoidAndCreatureAreDistinguished() {
        assertTrue(this.postman.isHumanoid());
        assertFalse(new Reindeer("Tornade", Sex.FEMALE, 3).isHumanoid());
    }

    @Test
    void naturalOrderIsByDecreasingMagic() {
        Reindeer reindeer = new Reindeer("Tornade", Sex.FEMALE, 3);
        reindeer.increaseMagic(10);
        assertTrue(reindeer.compareTo(this.postman) < 0);
        assertTrue(this.postman.compareTo(reindeer) > 0);
    }

    @Test
    void identityIsBasedOnId() {
        PostalElf homonym = new PostalElf("Pepper", Sex.MALE, 120);
        assertNotEquals(this.postman, homonym);
        assertEquals(this.postman, this.postman);
        assertNotEquals(this.postman.hashCode(), homonym.hashCode());
    }

    @Test
    void ageing() {
        this.postman.growOlder();
        assertEquals(121, this.postman.getAge());
        assertTrue(this.postman.describe().contains("Pepper"));
    }
}
