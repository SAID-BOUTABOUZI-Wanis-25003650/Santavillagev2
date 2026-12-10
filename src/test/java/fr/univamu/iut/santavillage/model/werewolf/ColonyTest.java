package fr.univamu.iut.santavillage.model.werewolf;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.model.building.Enclosure;
import fr.univamu.iut.santavillage.model.resident.Sex;
import fr.univamu.iut.santavillage.model.resident.Werewolf;

class ColonyTest {

    private Enclosure north;
    private Enclosure south;
    private Colony colony;

    @BeforeEach
    void setUp() {
        this.north = new Enclosure("Enclos nord", 400, 30, true);
        this.south = new Enclosure("Enclos sud", 400, 30, true);
        this.colony = new Colony(() -> List.of(north, south));
    }

    private void populate(Enclosure enclosure, int males, int females) throws VillageException {
        for (int i = 0; i < males; i++) {
            enclosure.welcome(new Werewolf("M" + i, Sex.MALE, 3 + i, 40 + 10 * i, 10 * i));
        }
        for (int i = 0; i < females; i++) {
            enclosure.welcome(new Werewolf("F" + i, Sex.FEMALE, 3 + i, 40 + 10 * i, 10 * i));
        }
    }

    @Test
    void newPackIsFoundedWithMaleAndFemaleSolitaries() throws VillageException {
        this.populate(this.north, 1, 0);
        assertTrue(this.colony.foundNewPacks().isEmpty());
        this.populate(this.north, 0, 1);
        List<Pack> founded = this.colony.foundNewPacks();
        assertEquals(1, founded.size());
        assertTrue(this.colony.getPack(this.north).isPresent());
        assertTrue(this.colony.getPack(this.south).isEmpty());
        assertEquals(2, this.colony.getAllWerewolves().size());
        assertTrue(this.colony.foundNewPacks().isEmpty());
    }

    @Test
    void onlyOnePackPerPlace() throws VillageException {
        this.populate(this.north, 2, 2);
        this.colony.foundNewPacks();
        assertThrows(IllegalStateException.class, () -> this.colony.foundPack(this.north, List.of()));
    }

    @Test
    void howlsAreHeardFromEverywhere() throws VillageException {
        this.populate(this.north, 2, 2);
        this.populate(this.south, 2, 2);
        this.colony.foundNewPacks();
        Pack northPack = this.colony.getPack(this.north).orElseThrow();
        Werewolf emitter = northPack.getMembers().get(0);
        List<Howl> transcript = this.colony.broadcast(emitter.howlBelonging().orElseThrow());
        // 3 réponses de la meute + au plus 2 réponses de la meute rivale.
        assertTrue(transcript.size() >= 4);
        long rivalReplies = transcript.stream()
                .filter(howl -> howl instanceof BelongingHowl belonging && belonging.pack() != northPack).count();
        assertTrue(rivalReplies <= 2);
    }

    @Test
    void matingSeasonFollowsCycle() {
        assertTrue(Colony.isMatingSeason(1));
        assertFalse(Colony.isMatingSeason(2));
        assertTrue(Colony.isMatingSeason(1 + Colony.MATING_CYCLE_DAYS));
    }

    @Test
    void reproductionHappensOncePerSeason() throws VillageException {
        this.populate(this.north, 2, 2);
        this.colony.evolve(1, new Random(11));
        long youngAfterFirst = this.countNewborns();
        assertTrue(youngAfterFirst >= 1, "une portée naît pendant la saison des amours");
        this.colony.evolve(1, new Random(12));
        assertEquals(youngAfterFirst, this.countNewborns(), "une seule portée par saison");
        this.colony.evolve(2, new Random(13));
        assertEquals(youngAfterFirst, this.countNewborns(), "pas de portée hors saison");
    }

    private long countNewborns() {
        return this.colony.getAllWerewolves().stream().filter(w -> w.getName().startsWith("Louveteau")).count();
    }

    @Test
    void longSimulationKeepsPacksConsistent() throws VillageException {
        this.populate(this.north, 4, 4);
        this.populate(this.south, 3, 3);
        Random random = new Random(2024);
        for (int step = 0; step < 300; step++) {
            List<String> log = this.colony.evolve(1 + step / 4, random);
            for (String line : log) {
                assertFalse(line.isBlank());
            }
            this.north.runActivities(random);
            this.south.runActivities(random);
            for (Pack pack : this.colony.getPacks()) {
                long alphaMales = pack.getMembers().stream()
                        .filter(w -> w.getSex() == Sex.MALE && w.getRank() == Rank.ALPHA).count();
                long alphaFemales = pack.getMembers().stream()
                        .filter(w -> w.getSex() == Sex.FEMALE && w.getRank() == Rank.ALPHA).count();
                assertTrue(alphaMales <= 1, "un seul mâle α");
                assertTrue(alphaFemales <= 1, "une seule femelle α");
                for (Werewolf member : pack) {
                    assertTrue(member.isAlive());
                    assertEquals(pack, member.getPack());
                    assertTrue(pack.getTerritory().getResidents().contains(member));
                }
            }
        }
        assertFalse(this.colony.describeAllWerewolves().isBlank());
    }

    @Test
    void describeEmptyColony() {
        assertTrue(this.colony.describeAllWerewolves().contains("Aucune meute"));
        assertTrue(this.colony.getPacks().isEmpty());
    }
}
