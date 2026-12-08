package fr.univamu.iut.santavillage.model.werewolf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.model.building.Enclosure;
import fr.univamu.iut.santavillage.model.resident.Sex;
import fr.univamu.iut.santavillage.model.resident.Werewolf;
import fr.univamu.iut.santavillage.util.sort.QuickSort;

class PackTest {

    private Enclosure enclosure;
    private Pack pack;
    private Werewolf strongMale;
    private Werewolf mediumMale;
    private Werewolf weakMale;
    private Werewolf strongFemale;
    private Werewolf mediumFemale;
    private Werewolf youngMale;

    @BeforeEach
    void setUp() throws VillageException {
        enclosure = new Enclosure("Enclos des loups", 500, 30, true);
        pack = new Pack("Lune", enclosure);
        strongMale = new Werewolf("Fenrir", Sex.MALE, 5, 90, 20);
        mediumMale = new Werewolf("Akela", Sex.MALE, 4, 70, 20);
        weakMale = new Werewolf("Chétif", Sex.MALE, 4, 20, 20);
        strongFemale = new Werewolf("Raksha", Sex.FEMALE, 5, 80, 20);
        mediumFemale = new Werewolf("Luna", Sex.FEMALE, 3, 60, 20);
        youngMale = new Werewolf("Petit", Sex.MALE, 0, 40, 20);
        for (Werewolf werewolf : List.of(strongMale, mediumMale, weakMale, strongFemale, mediumFemale, youngMale)) {
            enclosure.welcome(werewolf);
        }
        pack.createHierarchy(List.of(strongMale, mediumMale, weakMale, strongFemale, mediumFemale, youngMale));
    }

    @Test
    void hierarchyIsCreatedFromStrengthAndLevel() {
        AlphaCouple couple = pack.getAlphaCouple().orElseThrow();
        assertSame(strongMale, couple.male());
        assertSame(strongFemale, couple.female());
        assertEquals(Rank.ALPHA, strongMale.getRank());
        assertEquals(Rank.ALPHA, strongFemale.getRank());
        assertEquals(Rank.BETA, mediumMale.getRank());
        assertEquals(Rank.BETA, mediumFemale.getRank());
        assertEquals(Rank.OMEGA, weakMale.getRank());
        assertEquals(6, pack.size());
        assertSame(pack, weakMale.getPack());
        assertEquals(List.of(weakMale), pack.getOmegas());
        List<Werewolf> ordered = pack.getMembersByHierarchy();
        assertEquals(Rank.ALPHA, ordered.get(0).getRank());
        assertSame(weakMale, ordered.get(ordered.size() - 1));
        assertTrue(pack.describeMembers().contains("Fenrir"));
    }

    @Test
    void hierarchyWithAnotherSortAlgorithm() {
        Pack other = new Pack("Autre", enclosure, new QuickSort());
        other.createHierarchy(List.of(strongMale, mediumMale, strongFemale));
        assertSame(other, strongMale.getPack());
        assertFalse(pack.contains(strongMale));
        assertEquals(Rank.ALPHA, strongMale.getRank());
    }

    @Test
    void invalidNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Pack(" ", enclosure));
    }

    @Test
    void cannotDominateAlphaFemaleOrOtherSex() {
        List<Howl> howls = new ArrayList<>();
        assertEquals(DominationOutcome.NOT_ATTEMPTED, pack.attemptDomination(mediumFemale, strongFemale, howls));
        assertEquals(DominationOutcome.NOT_ATTEMPTED, pack.attemptDomination(mediumMale, mediumFemale, howls));
        assertEquals(DominationOutcome.NOT_ATTEMPTED, pack.attemptDomination(mediumMale, mediumMale, howls));
        assertTrue(howls.isEmpty());
    }

    @Test
    void cannotDominateSomeoneConsideredStronger() {
        List<Howl> howls = new ArrayList<>();
        assertEquals(DominationOutcome.NOT_ATTEMPTED, pack.attemptDomination(weakMale, strongMale, howls));
    }

    @Test
    void youngCannotChallengeAlphaMale() {
        Werewolf reckless = new Werewolf("Fou", Sex.MALE, 0, 100, 100);
        pack.add(reckless);
        assertEquals(DominationOutcome.NOT_ATTEMPTED, pack.attemptDomination(reckless, strongMale, new ArrayList<>()));
    }

    @Test
    void successfulDominationSwapsRanks() {
        Werewolf challenger = new Werewolf("Challenger", Sex.MALE, 4, 85, 50);
        pack.add(challenger);
        Rank challengerRank = challenger.getRank();
        mediumMale.decreaseDomination();
        mediumMale.decreaseDomination();
        List<Howl> howls = new ArrayList<>();
        assertEquals(DominationOutcome.SUCCESS, pack.attemptDomination(challenger, mediumMale, howls));
        assertEquals(Rank.BETA, challenger.getRank());
        assertEquals(challengerRank, mediumMale.getRank());
        assertEquals(1, challenger.getDominationFactor());
        assertEquals(-3, mediumMale.getDominationFactor());
        assertTrue(howls.get(0) instanceof DominationHowl);
        assertTrue(howls.get(1) instanceof SubmissionHowl);
    }

    @Test
    void failedDominationTriggersAggression() {
        Werewolf reckless = new Werewolf("Téméraire", Sex.MALE, 4, 50, 100);
        pack.add(reckless);
        List<Howl> howls = new ArrayList<>();
        assertEquals(DominationOutcome.FAILURE, pack.attemptDomination(reckless, mediumMale, howls));
        assertEquals(-1, reckless.getDominationFactor());
        assertTrue(howls.get(1) instanceof AggressionHowl aggression && aggression.emitter() == mediumMale);
    }

    @Test
    void dominatingOmegaAlwaysSucceedsWithoutTakingItsRank() {
        Rank before = mediumMale.getRank();
        assertEquals(DominationOutcome.SUCCESS, pack.attemptDomination(mediumMale, weakMale, new ArrayList<>()));
        assertEquals(before, mediumMale.getRank());
        assertEquals(Rank.OMEGA, weakMale.getRank());
    }

    @Test
    void defeatingAlphaMaleFormsNewCouple() {
        Werewolf usurper = new Werewolf("Usurpateur", Sex.MALE, 4, 100, 0);
        pack.add(usurper);
        for (int i = 0; i < 20; i++) {
            usurper.increaseDomination();
        }
        Rank usurperRank = usurper.getRank();
        assertEquals(DominationOutcome.SUCCESS, pack.attemptDomination(usurper, strongMale, new ArrayList<>()));
        assertEquals(Rank.ALPHA, usurper.getRank());
        assertEquals(usurperRank, strongMale.getRank());
        AlphaCouple couple = pack.getAlphaCouple().orElseThrow();
        assertSame(usurper, couple.male());
    }

    @Test
    void deposedFemaleTakesRankOfFormerConsort() {
        // La femelle β devient plus haut niveau que la femelle α.
        for (int i = 0; i < 40; i++) {
            mediumFemale.increaseDomination();
        }
        Werewolf usurper = new Werewolf("Usurpateur", Sex.MALE, 4, 100, 0);
        pack.add(usurper);
        for (int i = 0; i < 20; i++) {
            usurper.increaseDomination();
        }
        pack.attemptDomination(usurper, strongMale, new ArrayList<>());
        assertSame(mediumFemale, pack.getAlphaCouple().orElseThrow().female());
        assertEquals(strongMale.getRank(), strongFemale.getRank());
    }

    @Test
    void formAlphaCoupleRequiresAdultMaleMember() {
        assertThrows(IllegalArgumentException.class, () -> pack.formAlphaCouple(strongFemale));
        assertThrows(IllegalArgumentException.class, () -> pack.formAlphaCouple(youngMale));
        assertThrows(IllegalArgumentException.class,
                () -> pack.formAlphaCouple(new Werewolf("Étranger", Sex.MALE, 4)));
        pack.formAlphaCouple(mediumMale);
        assertEquals(Rank.ALPHA, mediumMale.getRank());
        assertEquals(Rank.BETA, strongMale.getRank());
    }

    @Test
    void removingAlphaReorganizesCouple() {
        assertTrue(strongMale.leavePack());
        assertTrue(strongMale.isSolitary());
        assertNull(strongMale.getRank());
        assertSame(mediumMale, pack.getAlphaCouple().orElseThrow().male());
        assertTrue(pack.remove(strongFemale));
        assertSame(mediumFemale, pack.getAlphaCouple().orElseThrow().female());
        assertFalse(pack.remove(strongFemale));
    }

    @Test
    void naturalRankDecrease() {
        Werewolf secondBeta = new Werewolf("Bêta2", Sex.MALE, 4, 65, 0);
        pack.add(secondBeta);
        secondBeta.setRank(Rank.BETA);
        for (int i = 0; i < 3; i++) {
            mediumMale.decreaseDomination();
        }
        List<Werewolf> demoted = pack.decreaseRanksNaturally();
        assertEquals(List.of(mediumMale), demoted);
        assertEquals(Rank.GAMMA, mediumMale.getRank());
        assertEquals(0, mediumMale.getDominationFactor());
        // Le dernier β ne descend pas.
        for (int i = 0; i < 3; i++) {
            secondBeta.decreaseDomination();
        }
        assertTrue(pack.decreaseRanksNaturally().isEmpty());
    }

    @Test
    void reproductionProducesYoungInTerritory() {
        List<Werewolf> litter = pack.reproduce(new Random(5));
        assertFalse(litter.isEmpty());
        assertTrue(litter.size() <= AlphaCouple.MAX_LITTER);
        for (Werewolf young : litter) {
            assertEquals(Rank.GAMMA, young.getRank());
            assertSame(pack, young.getPack());
            assertTrue(enclosure.getResidents().contains(young));
            assertEquals(0, young.getAge());
        }
    }

    @Test
    void reproductionIsLimitedByTerritoryCapacity() throws VillageException {
        Enclosure small = new Enclosure("Petit enclos", 50, 3, true);
        Pack smallPack = new Pack("Petite", small);
        Werewolf male = new Werewolf("M", Sex.MALE, 4);
        Werewolf female = new Werewolf("F", Sex.FEMALE, 4);
        small.welcome(male);
        small.welcome(female);
        smallPack.createHierarchy(List.of(male, female));
        List<Werewolf> litter = smallPack.reproduce(new Random(1));
        assertTrue(litter.size() <= 1);
        assertEquals(Rank.BETA, litter.isEmpty() ? Rank.BETA : litter.get(0).getRank());
    }

    @Test
    void noReproductionWithoutCouple() {
        Pack lonely = new Pack("Seul", enclosure);
        lonely.add(new Werewolf("M", Sex.MALE, 4));
        assertTrue(lonely.getAlphaCouple().isEmpty());
        assertTrue(lonely.reproduce(new Random(1)).isEmpty());
    }

    @Test
    void deadMembersAreRemoved() {
        weakMale.die();
        assertEquals(List.of(weakMale), pack.removeDeadMembers());
        assertFalse(pack.contains(weakMale));
    }

    @Test
    void alphaCoupleValidation() {
        assertThrows(IllegalArgumentException.class, () -> new AlphaCouple(strongFemale, strongMale));
        assertTrue(new AlphaCouple(strongMale, strongFemale).describe().contains("Fenrir"));
    }

    @Test
    void iterationAndEmptiness() {
        int count = 0;
        for (Werewolf member : pack) {
            assertTrue(pack.contains(member));
            count++;
        }
        assertEquals(pack.size(), count);
        assertFalse(pack.isEmpty());
        assertEquals("Lune", pack.toString());
        assertSame(enclosure, pack.getTerritory());
        assertTrue(pack.currentAlpha(Sex.FEMALE).isPresent());
    }
}
