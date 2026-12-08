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
        postman = new PostalElf("Pepper", Sex.MALE, 120);
    }

    @Test
    void newResidentIsHealthy() {
        assertEquals("Pepper", postman.getName());
        assertEquals(Sex.MALE, postman.getSex());
        assertEquals(120, postman.getAge());
        assertEquals(0, postman.getHunger());
        assertEquals(0, postman.getFatigue());
        assertEquals(Resident.INITIAL_MAGIC, postman.getChristmasMagic());
        assertTrue(postman.isAlive());
        assertFalse(postman.isResting());
    }

    @Test
    void invalidConstructionIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Reindeer(" ", Sex.MALE, 2));
        assertThrows(IllegalArgumentException.class, () -> new Reindeer("Comète", Sex.MALE, -1));
        assertThrows(NullPointerException.class, () -> new Reindeer("Comète", null, 2));
    }

    @Test
    void eatingReducesHunger() throws ActionNotAllowedException {
        postman.starve(50);
        postman.eat(Food.OATMEAL);
        assertEquals(50 - Food.OATMEAL.getNutritionalValue(), postman.getHunger());
        assertEquals(Activity.EATING, postman.getActivity());
    }

    @Test
    void hungerNeverGoesBelowZero() throws ActionNotAllowedException {
        postman.eat(Food.OATMEAL);
        assertEquals(0, postman.getHunger());
    }

    @Test
    void restingResidentCannotEat() {
        postman.rest();
        assertTrue(postman.isResting());
        assertThrows(ActionNotAllowedException.class, () -> postman.eat(Food.BISCUIT));
    }

    @Test
    void restingRecoversFatigueAndWakesUp() {
        postman.tire(20);
        postman.rest();
        postman.passTime();
        assertEquals(20 - Resident.REST_RECOVERY, postman.getFatigue());
        assertTrue(postman.isResting());
        postman.passTime();
        assertEquals(0, postman.getFatigue());
        assertFalse(postman.isResting());
    }

    @Test
    void timeMakesResidentHungryAndTired() {
        postman.passTime();
        assertEquals(Resident.TIME_HUNGER, postman.getHunger());
        assertEquals(Resident.TIME_FATIGUE, postman.getFatigue());
    }

    @Test
    void distressDecreasesMagic() {
        postman.starve(Resident.DISTRESS_THRESHOLD);
        postman.passTime();
        assertEquals(Resident.INITIAL_MAGIC - Resident.DISTRESS_MAGIC_LOSS, postman.getChristmasMagic());
    }

    @Test
    void magicIsBounded() {
        postman.increaseMagic(500);
        assertEquals(Resident.MAX_GAUGE, postman.getChristmasMagic());
        postman.decreaseMagic(500);
        assertEquals(Resident.MIN_GAUGE, postman.getChristmasMagic());
        assertThrows(IllegalArgumentException.class, () -> postman.increaseMagic(-1));
    }

    @Test
    void workIncreasesMagicFatigueAndHunger() throws ActionNotAllowedException {
        postman.work();
        assertEquals(Resident.INITIAL_MAGIC + Humanoid.WORK_MAGIC_GAIN, postman.getChristmasMagic());
        assertEquals(Resident.ACTIVITY_FATIGUE, postman.getFatigue());
        assertEquals(Resident.ACTIVITY_HUNGER, postman.getHunger());
        assertTrue(postman.isWorking());
        assertEquals(1, postman.getSortedLetters());
    }

    @Test
    void soundMakesResidentNoisyUntilNextTurn() {
        String sound = postman.makeSound();
        assertTrue(sound.contains("Pepper"));
        assertTrue(postman.isNoisy());
        postman.passTime();
        assertFalse(postman.isNoisy());
    }

    @Test
    void movingWakesTheResidentUp() throws ActionNotAllowedException {
        postman.rest();
        String description = postman.move("la poste");
        assertTrue(description.contains("la poste"));
        assertFalse(postman.isResting());
    }

    @Test
    void deadResidentCannotActNorContribute() {
        postman.die();
        assertFalse(postman.isAlive());
        assertEquals(0, postman.getMagicContribution());
        assertThrows(ActionNotAllowedException.class, () -> postman.move("ailleurs"));
        assertThrows(ActionNotAllowedException.class, postman::work);
    }

    @Test
    void humanoidAndCreatureAreDistinguished() {
        assertTrue(postman.isHumanoid());
        assertFalse(new Reindeer("Tornade", Sex.FEMALE, 3).isHumanoid());
    }

    @Test
    void naturalOrderIsByDecreasingMagic() {
        Reindeer reindeer = new Reindeer("Tornade", Sex.FEMALE, 3);
        reindeer.increaseMagic(10);
        assertTrue(reindeer.compareTo(postman) < 0);
        assertTrue(postman.compareTo(reindeer) > 0);
    }

    @Test
    void identityIsBasedOnId() {
        PostalElf homonym = new PostalElf("Pepper", Sex.MALE, 120);
        assertNotEquals(postman, homonym);
        assertEquals(postman, postman);
        assertNotEquals(postman.hashCode(), homonym.hashCode());
    }

    @Test
    void ageing() {
        postman.growOlder();
        assertEquals(121, postman.getAge());
        assertTrue(postman.describe().contains("Pepper"));
    }
}
