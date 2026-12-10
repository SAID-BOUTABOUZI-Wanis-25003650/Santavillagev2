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
        this.enclosure = new Enclosure("Enclos des loups", 500, 30, true);
        this.pack = new Pack("Lune", enclosure);
        this.strongMale = new Werewolf("Fenrir", Sex.MALE, 5, 90, 20);
        this.mediumMale = new Werewolf("Akela", Sex.MALE, 4, 70, 20);
        this.weakMale = new Werewolf("Chétif", Sex.MALE, 4, 20, 20);
        this.strongFemale = new Werewolf("Raksha", Sex.FEMALE, 5, 80, 20);
        this.mediumFemale = new Werewolf("Luna", Sex.FEMALE, 3, 60, 20);
        this.youngMale = new Werewolf("Petit", Sex.MALE, 0, 40, 20);
        for (Werewolf werewolf : List.of(this.strongMale, this.mediumMale, this.weakMale, this.strongFemale, this.mediumFemale, this.youngMale)) {
            this.enclosure.welcome(werewolf);
        }
        this.pack.createHierarchy(List.of(this.strongMale, this.mediumMale, this.weakMale, this.strongFemale, this.mediumFemale, this.youngMale));
    }

    @Test
    void hierarchyIsCreatedFromStrengthAndLevel() {
        AlphaCouple couple = this.pack.getAlphaCouple().orElseThrow();
        assertSame(this.strongMale, couple.male());
        assertSame(this.strongFemale, couple.female());
        assertEquals(Rank.ALPHA, this.strongMale.getRank());
        assertEquals(Rank.ALPHA, this.strongFemale.getRank());
        assertEquals(Rank.BETA, this.mediumMale.getRank());
        assertEquals(Rank.BETA, this.mediumFemale.getRank());
        assertEquals(Rank.OMEGA, this.weakMale.getRank());
        assertEquals(6, this.pack.size());
        assertSame(this.pack, this.weakMale.getPack());
        assertEquals(List.of(this.weakMale), this.pack.getOmegas());
        List<Werewolf> ordered = this.pack.getMembersByHierarchy();
        assertEquals(Rank.ALPHA, ordered.get(0).getRank());
        assertSame(this.weakMale, ordered.get(ordered.size() - 1));
        assertTrue(this.pack.describeMembers().contains("Fenrir"));
    }

    @Test
    void hierarchyWithAnotherSortAlgorithm() {
        Pack other = new Pack("Autre", enclosure, new QuickSort());
        other.createHierarchy(List.of(this.strongMale, this.mediumMale, this.strongFemale));
        assertSame(other, this.strongMale.getPack());
        assertFalse(this.pack.contains(this.strongMale));
        assertEquals(Rank.ALPHA, this.strongMale.getRank());
    }

    @Test
    void invalidNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Pack(" ", enclosure));
    }

    @Test
    void cannotDominateAlphaFemaleOrOtherSex() {
        List<Howl> howls = new ArrayList<>();
        assertEquals(DominationOutcome.NOT_ATTEMPTED, this.pack.attemptDomination(this.mediumFemale, this.strongFemale, howls));
        assertEquals(DominationOutcome.NOT_ATTEMPTED, this.pack.attemptDomination(this.mediumMale, this.mediumFemale, howls));
        assertEquals(DominationOutcome.NOT_ATTEMPTED, this.pack.attemptDomination(this.mediumMale, this.mediumMale, howls));
        assertTrue(howls.isEmpty());
    }

    @Test
    void cannotDominateSomeoneConsideredStronger() {
        List<Howl> howls = new ArrayList<>();
        assertEquals(DominationOutcome.NOT_ATTEMPTED, this.pack.attemptDomination(this.weakMale, this.strongMale, howls));
    }

    @Test
    void youngCannotChallengeAlphaMale() {
        Werewolf reckless = new Werewolf("Fou", Sex.MALE, 0, 100, 100);
        this.pack.add(reckless);
        assertEquals(DominationOutcome.NOT_ATTEMPTED, this.pack.attemptDomination(reckless, this.strongMale, new ArrayList<>()));
    }

    @Test
    void successfulDominationSwapsRanks() {
        Werewolf challenger = new Werewolf("Challenger", Sex.MALE, 4, 85, 50);
        this.pack.add(challenger);
        Rank challengerRank = challenger.getRank();
        this.mediumMale.decreaseDomination();
        this.mediumMale.decreaseDomination();
        List<Howl> howls = new ArrayList<>();
        assertEquals(DominationOutcome.SUCCESS, this.pack.attemptDomination(challenger, this.mediumMale, howls));
        assertEquals(Rank.BETA, challenger.getRank());
        assertEquals(challengerRank, this.mediumMale.getRank());
        assertEquals(1, challenger.getDominationFactor());
        assertEquals(-3, this.mediumMale.getDominationFactor());
        assertTrue(howls.get(0) instanceof DominationHowl);
        assertTrue(howls.get(1) instanceof SubmissionHowl);
    }

    @Test
    void failedDominationTriggersAggression() {
        Werewolf reckless = new Werewolf("Téméraire", Sex.MALE, 4, 50, 100);
        this.pack.add(reckless);
        List<Howl> howls = new ArrayList<>();
        assertEquals(DominationOutcome.FAILURE, this.pack.attemptDomination(reckless, this.mediumMale, howls));
        assertEquals(-1, reckless.getDominationFactor());
        assertTrue(howls.get(1) instanceof AggressionHowl aggression && aggression.emitter() == this.mediumMale);
    }

    @Test
    void dominatingOmegaAlwaysSucceedsWithoutTakingItsRank() {
        Rank before = this.mediumMale.getRank();
        assertEquals(DominationOutcome.SUCCESS, this.pack.attemptDomination(this.mediumMale, this.weakMale, new ArrayList<>()));
        assertEquals(before, this.mediumMale.getRank());
        assertEquals(Rank.OMEGA, this.weakMale.getRank());
    }

    @Test
    void defeatingAlphaMaleFormsNewCouple() {
        Werewolf usurper = new Werewolf("Usurpateur", Sex.MALE, 4, 100, 0);
        this.pack.add(usurper);
        for (int i = 0; i < 20; i++) {
            usurper.increaseDomination();
        }
        Rank usurperRank = usurper.getRank();
        assertEquals(DominationOutcome.SUCCESS, this.pack.attemptDomination(usurper, this.strongMale, new ArrayList<>()));
        assertEquals(Rank.ALPHA, usurper.getRank());
        assertEquals(usurperRank, this.strongMale.getRank());
        AlphaCouple couple = this.pack.getAlphaCouple().orElseThrow();
        assertSame(usurper, couple.male());
    }

    @Test
    void deposedFemaleTakesRankOfFormerConsort() {
        // La femelle β devient plus haut niveau que la femelle α.
        for (int i = 0; i < 40; i++) {
            this.mediumFemale.increaseDomination();
        }
        Werewolf usurper = new Werewolf("Usurpateur", Sex.MALE, 4, 100, 0);
        this.pack.add(usurper);
        for (int i = 0; i < 20; i++) {
            usurper.increaseDomination();
        }
        this.pack.attemptDomination(usurper, this.strongMale, new ArrayList<>());
        assertSame(this.mediumFemale, this.pack.getAlphaCouple().orElseThrow().female());
        assertEquals(this.strongMale.getRank(), this.strongFemale.getRank());
    }

    @Test
    void formAlphaCoupleRequiresAdultMaleMember() {
        assertThrows(IllegalArgumentException.class, () -> this.pack.formAlphaCouple(this.strongFemale));
        assertThrows(IllegalArgumentException.class, () -> this.pack.formAlphaCouple(this.youngMale));
        assertThrows(IllegalArgumentException.class,
                () -> this.pack.formAlphaCouple(new Werewolf("Étranger", Sex.MALE, 4)));
        this.pack.formAlphaCouple(this.mediumMale);
        assertEquals(Rank.ALPHA, this.mediumMale.getRank());
        assertEquals(Rank.BETA, this.strongMale.getRank());
    }

    @Test
    void removingAlphaReorganizesCouple() {
        assertTrue(this.strongMale.leavePack());
        assertTrue(this.strongMale.isSolitary());
        assertNull(this.strongMale.getRank());
        assertSame(this.mediumMale, this.pack.getAlphaCouple().orElseThrow().male());
        assertTrue(this.pack.remove(this.strongFemale));
        assertSame(this.mediumFemale, this.pack.getAlphaCouple().orElseThrow().female());
        assertFalse(this.pack.remove(this.strongFemale));
    }

    @Test
    void naturalRankDecrease() {
        Werewolf secondBeta = new Werewolf("Bêta2", Sex.MALE, 4, 65, 0);
        this.pack.add(secondBeta);
        secondBeta.setRank(Rank.BETA);
        for (int i = 0; i < 3; i++) {
            this.mediumMale.decreaseDomination();
        }
        List<Werewolf> demoted = this.pack.decreaseRanksNaturally();
        assertEquals(List.of(this.mediumMale), demoted);
        assertEquals(Rank.GAMMA, this.mediumMale.getRank());
        assertEquals(0, this.mediumMale.getDominationFactor());
        // Le dernier β ne descend pas.
        for (int i = 0; i < 3; i++) {
            secondBeta.decreaseDomination();
        }
        assertTrue(this.pack.decreaseRanksNaturally().isEmpty());
    }

    @Test
    void reproductionProducesYoungInTerritory() {
        List<Werewolf> litter = this.pack.reproduce(new Random(5));
        assertFalse(litter.isEmpty());
        assertTrue(litter.size() <= AlphaCouple.MAX_LITTER);
        for (Werewolf young : litter) {
            assertEquals(Rank.GAMMA, young.getRank());
            assertSame(this.pack, young.getPack());
            assertTrue(this.enclosure.getResidents().contains(young));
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
        this.weakMale.die();
        assertEquals(List.of(this.weakMale), this.pack.removeDeadMembers());
        assertFalse(this.pack.contains(this.weakMale));
    }

    @Test
    void alphaCoupleValidation() {
        assertThrows(IllegalArgumentException.class, () -> new AlphaCouple(strongFemale, strongMale));
        assertTrue(new AlphaCouple(strongMale, strongFemale).describe().contains("Fenrir"));
    }

    @Test
    void iterationAndEmptiness() {
        int count = 0;
        for (Werewolf member : this.pack) {
            assertTrue(this.pack.contains(member));
            count++;
        }
        assertEquals(this.pack.size(), count);
        assertFalse(this.pack.isEmpty());
        assertEquals("Lune", this.pack.toString());
        assertSame(this.enclosure, this.pack.getTerritory());
        assertTrue(this.pack.currentAlpha(Sex.FEMALE).isPresent());
    }
}
