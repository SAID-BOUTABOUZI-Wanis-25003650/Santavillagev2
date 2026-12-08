package fr.univamu.iut.santavillage.model.resident;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Random;

import org.junit.jupiter.api.Test;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;

class SpeciesTest {

    @Test
    void elfCanWorkHaveFunAndBeFantastic() throws ActionNotAllowedException {
        Elf elf = new Elf("Bushy", Sex.MALE, 200);
        elf.work();
        elf.haveFun();
        assertTrue(elf.behaveFantastically().contains("Bushy"));
        assertEquals(Resident.INITIAL_MAGIC + 4 + 3 + 3, elf.getChristmasMagic());
    }

    @Test
    void elfBecomesPranksterTemporarily() throws ActionNotAllowedException {
        Elf elf = new Elf("Bushy", Sex.MALE, 200);
        assertThrows(ActionNotAllowedException.class, () -> elf.playPrank(new Random(1)));
        elf.becomePrankster(2);
        assertTrue(elf.isPrankster());
        assertEquals("lutin farceur", elf.getSpeciesName());
        assertNotNull(elf.playPrank(new Random(1)));
        elf.passTime();
        elf.passTime();
        assertFalse(elf.isPrankster());
        assertThrows(IllegalArgumentException.class, () -> elf.becomePrankster(0));
    }

    @Test
    void childMagicCountsDouble() {
        VisitingChild child = new VisitingChild("Luna", Sex.FEMALE, 7);
        assertEquals(Resident.INITIAL_MAGIC * VisitingChild.MAGIC_MULTIPLIER, child.getMagicContribution());
    }

    @Test
    void snowmanMeltsWhenIndoorTooLong() {
        LivingSnowman snowman = new LivingSnowman("Givre", Sex.MALE, 1);
        for (int turn = 0; turn < LivingSnowman.MAX_INDOOR_TURNS; turn++) {
            assertFalse(snowman.spendTurn(true));
        }
        assertTrue(snowman.spendTurn(true));
        assertFalse(snowman.isAlive());
        assertFalse(snowman.spendTurn(true));
    }

    @Test
    void snowmanRecoversOutside() {
        LivingSnowman snowman = new LivingSnowman("Givre", Sex.MALE, 1);
        snowman.spendTurn(true);
        snowman.spendTurn(false);
        assertEquals(0, snowman.getIndoorTurns());
    }

    @Test
    void fantasticCreatures() throws ActionNotAllowedException {
        assertTrue(new NorthernSpirit("Aurore", Sex.FEMALE, 999).behaveFantastically().contains("aurore"));
        assertTrue(new LivingSnowman("Givre", Sex.MALE, 1).behaveFantastically().contains("neige"));
        assertTrue(new Werewolf("Fripon", Sex.MALE, 4).behaveFantastically().contains("lune"));
        assertTrue(new ChristmasFairy("Clochette", Sex.FEMALE, 150).behaveFantastically().contains("étoile"));
    }

    @Test
    void everySpeciesHasASound() {
        Resident[] residents = {
            new Elf("a", Sex.MALE, 1), new PostalElf("b", Sex.MALE, 1),
            new ChristmasFairy("c", Sex.FEMALE, 1), new VisitingChild("d", Sex.FEMALE, 1),
            new Reindeer("e", Sex.MALE, 1), new Werewolf("f", Sex.MALE, 1),
            new LivingSnowman("g", Sex.MALE, 1), new NorthernSpirit("h", Sex.FEMALE, 1)
        };
        for (Resident resident : residents) {
            assertTrue(resident.makeSound().length() > resident.getName().length());
            assertFalse(resident.getSpeciesName().isBlank());
        }
    }
}
