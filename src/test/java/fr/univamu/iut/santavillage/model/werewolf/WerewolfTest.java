package fr.univamu.iut.santavillage.model.werewolf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;
import java.util.random.RandomGenerator;

import org.junit.jupiter.api.Test;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;
import fr.univamu.iut.santavillage.model.building.Enclosure;
import fr.univamu.iut.santavillage.model.resident.Sex;
import fr.univamu.iut.santavillage.model.resident.Werewolf;

class WerewolfTest {

    /**
     * Générateur dont nextDouble renvoie toujours la même valeur.
     */
    private static RandomGenerator fixedDouble(double value) {
        return new RandomGenerator() {
            @Override
            public long nextLong() {
                return 0;
            }

            @Override
            public double nextDouble() {
                return value;
            }
        };
    }

    @Test
    void invalidCharacteristicsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Werewolf("A", Sex.MALE, 3, 0, 10));
        assertThrows(IllegalArgumentException.class, () -> new Werewolf("A", Sex.MALE, 3, 101, 10));
        assertThrows(IllegalArgumentException.class, () -> new Werewolf("A", Sex.MALE, 3, 50, -1));
        assertThrows(IllegalArgumentException.class, () -> new Werewolf("A", Sex.MALE, 3, 50, 101));
    }

    @Test
    void ageCategoryFollowsAge() {
        assertEquals(AgeCategory.YOUNG, new Werewolf("A", Sex.MALE, 1).getAgeCategory());
        assertEquals(AgeCategory.ADULT, new Werewolf("A", Sex.MALE, 2).getAgeCategory());
        assertEquals(AgeCategory.OLD, new Werewolf("A", Sex.MALE, 8).getAgeCategory());
    }

    @Test
    void levelDependsOnStrengthDominationRankAndAge() {
        Werewolf werewolf = new Werewolf("Fripon", Sex.MALE, 4, 60, 10);
        assertEquals(60 + AgeCategory.ADULT.getLevelBonus(), werewolf.getLevel());
        werewolf.increaseDomination();
        assertEquals(62 + AgeCategory.ADULT.getLevelBonus(), werewolf.getLevel());
        werewolf.setRank(Rank.OMEGA);
        assertEquals(62 + AgeCategory.ADULT.getLevelBonus(), werewolf.getLevel());
        werewolf.setRank(Rank.ALPHA);
        assertTrue(werewolf.getLevel() > 62 + AgeCategory.ADULT.getLevelBonus());
        werewolf.decreaseDomination();
        werewolf.resetDomination();
        assertEquals(0, werewolf.getDominationFactor());
    }

    @Test
    void impetuosityMakesOpponentsLookWeaker() {
        Werewolf careful = new Werewolf("Prudent", Sex.MALE, 4, 50, 0);
        Werewolf reckless = new Werewolf("Fougueux", Sex.MALE, 4, 50, 100);
        Werewolf strong = new Werewolf("Costaud", Sex.MALE, 4, 90, 0);
        assertFalse(careful.considersWeakerOrEqual(strong));
        assertTrue(reckless.considersWeakerOrEqual(strong));
        assertTrue(careful.considersWeakerOrEqual(reckless));
    }

    @Test
    void solitaryCannotHowlBelonging() {
        Werewolf solitary = new Werewolf("Loup", Sex.MALE, 4);
        assertTrue(solitary.isSolitary());
        assertTrue(solitary.howlBelonging().isEmpty());
        assertFalse(solitary.leavePack());
    }

    @Test
    void humanFormLetsSolitaryPassAsHumanoidTemporarily() throws ActionNotAllowedException {
        Werewolf werewolf = new Werewolf("Loup", Sex.MALE, 4);
        assertFalse(werewolf.transformIntoHuman(fixedDouble(0.99)));
        assertTrue(werewolf.isInHumanForm());
        assertTrue(werewolf.canPassAsHumanoid());
        assertFalse(werewolf.canHowl());
        assertTrue(werewolf.getSpeciesName().contains("humaine"));
        for (int turn = 0; turn < Werewolf.HUMAN_FORM_DURATION; turn++) {
            werewolf.passTime();
        }
        assertFalse(werewolf.isInHumanForm());
        assertFalse(werewolf.canPassAsHumanoid());
    }

    @Test
    void transformationMayMeanLeavingForever() throws ActionNotAllowedException {
        Enclosure enclosure = new Enclosure("Enclos", 100, 10, true);
        Pack pack = new Pack("Test", enclosure);
        Werewolf werewolf = new Werewolf("Loup", Sex.MALE, 4);
        pack.add(werewolf);
        assertTrue(werewolf.transformIntoHuman(fixedDouble(0.0)));
        assertFalse(werewolf.isAlive());
        assertFalse(pack.contains(werewolf));
        assertThrows(ActionNotAllowedException.class, () -> werewolf.transformIntoHuman(new Random(1)));
    }

    @Test
    void escapeProbabilityIsBounded() {
        assertTrue(new Werewolf("Fort", Sex.MALE, 4, 100, 0).getEscapeProbability() < 0.2);
        double probability = new Werewolf("Faible", Sex.MALE, 1, 1, 0).getEscapeProbability();
        assertTrue(probability <= 0.4 && probability >= 0.05);
    }

    @Test
    void hearingBelongingHowls() {
        Enclosure first = new Enclosure("Enclos 1", 100, 10, true);
        Enclosure second = new Enclosure("Enclos 2", 100, 10, true);
        Pack pack = new Pack("A", first);
        Pack rival = new Pack("B", second);
        Werewolf emitter = new Werewolf("Émetteur", Sex.MALE, 4);
        Werewolf mate = new Werewolf("Compagnon", Sex.FEMALE, 4);
        Werewolf calmRival = new Werewolf("Calme", Sex.MALE, 4, 50, 0);
        Werewolf hotRival = new Werewolf("Fougueux", Sex.MALE, 4, 50, 90);
        pack.add(emitter);
        pack.add(mate);
        rival.add(calmRival);
        rival.add(hotRival);

        Howl howl = emitter.howlBelonging().orElseThrow();
        assertTrue(emitter.isNoisy());
        assertTrue(emitter.hear(howl).isEmpty());
        Howl reply = mate.hear(howl).orElseThrow();
        assertTrue(reply instanceof BelongingHowl belonging && belonging.reply() && belonging.pack() == pack);
        assertTrue(calmRival.hear(howl).isEmpty());
        assertTrue(hotRival.hear(howl).orElseThrow() instanceof BelongingHowl b && b.pack() == rival);
        // Une réponse n'appelle pas de réponse.
        assertTrue(emitter.hear(reply).isEmpty());
        // Les autres types de hurlements ne déclenchent pas de réponse automatique.
        assertTrue(mate.hear(new DominationHowl(emitter, mate)).isEmpty());
        assertTrue(new Werewolf("Seul", Sex.MALE, 4).hear(howl).isEmpty());
        assertTrue(mate.describe().contains("meute A"));
    }

    @Test
    void howlDescriptions() {
        Werewolf a = new Werewolf("A", Sex.MALE, 4);
        Werewolf b = new Werewolf("B", Sex.MALE, 4);
        Pack pack = new Pack("P", new Enclosure("E", 10, 2, true));
        List<Howl> howls = List.of(new BelongingHowl(a, pack, true), new DominationHowl(a, b),
                new SubmissionHowl(b, a), new AggressionHowl(b, a));
        for (Howl howl : howls) {
            assertTrue(howl.describe().contains(howl.kind()));
            assertEquals(howl.emitter(), howls.indexOf(howl) < 2 ? a : b);
        }
    }

    @Test
    void ranks() {
        assertTrue(Rank.ALPHA.dominates(Rank.BETA));
        assertFalse(Rank.OMEGA.dominates(Rank.PSI));
        assertEquals(Rank.GAMMA, Rank.BETA.lower());
        assertEquals(Rank.PSI, Rank.PSI.lower());
        assertEquals(Rank.BETA, Rank.ordinaryRank(0));
        assertEquals(Rank.PSI, Rank.ordinaryRank(1000));
        assertEquals("α", Rank.ALPHA.toString());
        assertEquals('ω', Rank.OMEGA.getLetter());
    }
}
