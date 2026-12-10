package fr.univamu.iut.santavillage.model.werewolf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.random.RandomGenerator;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;
import fr.univamu.iut.santavillage.model.building.Enclosure;
import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.resident.Sex;
import fr.univamu.iut.santavillage.model.resident.Werewolf;
import fr.univamu.iut.santavillage.util.RandomPicker;

/**
 * Colonie de lycanthropes : ensemble des meutes du village. Il y a au plus
 * une meute par enclos, éventuellement accompagnée de lycanthropes solitaires.
 *
 * <p>La colonie diffuse les hurlements à tous les lycanthropes (modèle
 * <em>Observateur</em>) et modélise l'aspect temporel de la vie des meutes
 * avec {@link #evolve(int, RandomGenerator)}.</p>
 *
 * @author DAMEZ Jean
 */
public class Colony {

    /**
     * Durée (en jours) d'un cycle de saisons des amours.
     */
    public static final int MATING_CYCLE_DAYS = 6;
    /**
     * Durée (en jours) de la saison des amours au sein d'un cycle.
     */
    public static final int MATING_SEASON_DAYS = 1;
    /**
     * Probabilité qu'un lycanthrope vieillisse d'un an à chaque unité de temps.
     */
    public static final double AGEING_PROBABILITY = 0.04;
    /**
     * Âge au-delà duquel un lycanthrope meurt de vieillesse.
     */
    public static final int MAX_AGE = 14;
    /**
     * Probabilité qu'un lycanthrope se transforme en humain à chaque unité de temps.
     */
    public static final double HUMAN_TRANSFORMATION_PROBABILITY = 0.03;
    /**
     * Probabilité qu'un ω ou un prétendant α malheureux se disperse.
     */
    public static final double DISPERSAL_PROBABILITY = 0.25;
    /**
     * Probabilité qu'un membre agresse un ω.
     */
    public static final double OMEGA_AGGRESSION_PROBABILITY = 0.3;
    /**
     * Faim apaisée par une chasse en meute.
     */
    public static final int PACK_HUNT_FOOD = 10;
    /**
     * Faim apaisée par une chasse en solitaire.
     */
    public static final int SOLITARY_HUNT_FOOD = 5;

    private final Supplier<? extends Collection<Enclosure>> territories;
    private final Map<Enclosure, Pack> packsByTerritory;
    private final Map<Pack, Integer> lastMatingSeason;
    private int foundedPacks;

    /**
     * Construit une colonie.
     *
     * @param territories fournisseur des enclos du village dans lesquels peuvent vivre des lycanthropes
     */
    public Colony(Supplier<? extends Collection<Enclosure>> territories) {
        this.territories = Objects.requireNonNull(territories);
        this.packsByTerritory = new HashMap<>();
        this.lastMatingSeason = new HashMap<>();
    }

    // ------------------------------------------------------------------
    // Meutes
    // ------------------------------------------------------------------

    /**
     * Fonde une meute dans un enclos à partir d'un ensemble de lycanthropes.
     *
     * @param territory enclos de la meute
     * @param founders  lycanthropes fondateurs
     * @return la meute créée
     * @throws IllegalStateException si une meute occupe déjà cet enclos
     */
    public Pack foundPack(Enclosure territory, Collection<Werewolf> founders) {
        Pack existing = this.packsByTerritory.get(territory);
        if (existing != null && !existing.isEmpty()) {
            throw new IllegalStateException("Une meute occupe déjà " + territory.getName() + ".");
        }
        this.foundedPacks++;
        Pack pack = new Pack(PackNames.name(foundedPacks), territory);
        pack.createHierarchy(founders);
        this.packsByTerritory.put(territory, pack);
        return pack;
    }

    /**
     * Fonde une nouvelle meute dans chaque enclos sans meute où se trouvent
     * au moins un mâle et une femelle solitaires adultes.
     *
     * @return les meutes fondées
     */
    public List<Pack> foundNewPacks() {
        this.packsByTerritory.values().removeIf(Pack::isEmpty);
        List<Pack> founded = new ArrayList<>();
        for (Enclosure territory : this.territories.get()) {
            if (this.packsByTerritory.containsKey(territory)) {
                continue;
            }
            List<Werewolf> solitaries = solitariesIn(territory);
            boolean hasMale = solitaries.stream().anyMatch(w -> w.getSex() == Sex.MALE && w.isAdult());
            boolean hasFemale = solitaries.stream().anyMatch(w -> w.getSex() == Sex.FEMALE && w.isAdult());
            if (hasMale && hasFemale) {
                founded.add(this.foundPack(territory, solitaries));
            }
        }
        return founded;
    }

    /**
     * @param territory enclos
     * @return la meute occupant l'enclos, s'il y en a une
     */
    public Optional<Pack> getPack(Enclosure territory) {
        return Optional.ofNullable(this.packsByTerritory.get(territory)).filter(pack -> !pack.isEmpty());
    }

    /**
     * @return les meutes non vides de la colonie
     */
    public List<Pack> getPacks() {
        return this.packsByTerritory.values().stream().filter(pack -> !pack.isEmpty()).toList();
    }

    /**
     * @return tous les lycanthropes vivants des enclos de la colonie, en meute ou solitaires
     */
    public List<Werewolf> getAllWerewolves() {
        List<Werewolf> werewolves = new ArrayList<>();
        for (Enclosure territory : this.territories.get()) {
            for (Resident resident : territory.getResidents()) {
                if (resident instanceof Werewolf werewolf && werewolf.isAlive()) {
                    werewolves.add(werewolf);
                }
            }
        }
        return werewolves;
    }

    /**
     * @return les caractéristiques de tous les lycanthropes de toutes les meutes, puis des solitaires
     */
    public String describeAllWerewolves() {
        StringBuilder text = new StringBuilder();
        List<Pack> packs = this.getPacks();
        if (packs.isEmpty()) {
            text.append("Aucune meute dans la colonie.").append(System.lineSeparator());
        }
        for (Pack pack : packs) {
            text.append(pack.describeMembers());
        }
        List<Werewolf> solitaries = this.getAllWerewolves().stream().filter(Werewolf::isSolitary).toList();
        if (!solitaries.isEmpty()) {
            text.append("Solitaires :").append(System.lineSeparator());
            for (Werewolf solitary : solitaries) {
                text.append("  ").append(solitary.describe()).append(System.lineSeparator());
            }
        }
        return text.toString();
    }

    // ------------------------------------------------------------------
    // Hurlements
    // ------------------------------------------------------------------

    /**
     * Diffuse un hurlement à tous les lycanthropes (perçu depuis n'importe
     * où), puis diffuse les réponses, qui n'appellent pas d'autre réponse.
     *
     * @param howl hurlement initial
     * @return le hurlement initial suivi de toutes les réponses
     */
    public List<Howl> broadcast(Howl howl) {
        List<Howl> transcript = new ArrayList<>();
        transcript.add(howl);
        List<? extends HowlListener> listeners = this.getAllWerewolves();
        for (HowlListener listener : listeners) {
            listener.hear(howl).ifPresent(transcript::add);
        }
        return transcript;
    }

    // ------------------------------------------------------------------
    // Aspect temporel
    // ------------------------------------------------------------------

    /**
     * @param day jour courant (à partir de 1)
     * @return {@code true} si c'est la saison des amours
     */
    public static boolean isMatingSeason(int day) {
        return (day - 1) % MATING_CYCLE_DAYS < MATING_SEASON_DAYS;
    }

    /**
     * Fait évoluer la colonie pendant une unité de temps : fondation de
     * nouvelles meutes, reproduction en saison des amours, évolution des
     * hiérarchies, vieillissement, hurlements aléatoires et transformations
     * en humain.
     *
     * @param day    jour courant
     * @param random générateur aléatoire
     * @return le journal des événements
     */
    public List<String> evolve(int day, RandomGenerator random) {
        List<String> log = new ArrayList<>();
        for (Pack pack : this.foundNewPacks()) {
            log.add("Une nouvelle meute est fondée : " + pack.describe());
        }
        if (isMatingSeason(day)) {
            this.reproduceAll(day, random, log);
        }
        for (Pack pack : this.getPacks()) {
            this.evolveHierarchy(pack, random, log);
        }
        this.hunt();
        this.ageWerewolves(random, log);
        this.randomHowl(random, log);
        this.transformSomeIntoHumans(random, log);
        for (Pack pack : this.packsByTerritory.values()) {
            pack.removeDeadMembers();
        }
        return log;
    }

    private void reproduceAll(int day, RandomGenerator random, List<String> log) {
        int season = (day - 1) / MATING_CYCLE_DAYS;
        for (Pack pack : this.getPacks()) {
            if (this.lastMatingSeason.getOrDefault(pack, -1) == season) {
                continue;
            }
            this.lastMatingSeason.put(pack, season);
            List<Werewolf> litter = pack.reproduce(random);
            if (!litter.isEmpty()) {
                log.add("Saison des amours : " + litter.size() + " louveteau(x) né(s) dans la meute " + pack.getName() + ".");
            }
        }
    }

    private void evolveHierarchy(Pack pack, RandomGenerator random, List<String> log) {
        List<Werewolf> members = new ArrayList<>(pack.getMembers());
        Optional<Werewolf> aggressor = RandomPicker.pick(members, random);
        if (aggressor.isPresent()) {
            List<Werewolf> rivals = members.stream()
                    .filter(w -> w != aggressor.get() && w.getSex() == aggressor.get().getSex()).toList();
            Optional<Werewolf> target = RandomPicker.pick(rivals, random);
            if (target.isPresent()) {
                boolean challengesAlpha = target.get().getRank() == Rank.ALPHA;
                List<Howl> howls = new ArrayList<>();
                DominationOutcome outcome = pack.attemptDomination(aggressor.get(), target.get(), howls);
                if (outcome != DominationOutcome.NOT_ATTEMPTED) {
                    log.add(aggressor.get().getName() + " tente de dominer " + target.get().getName() + " : " + outcome + ".");
                }
                if (outcome == DominationOutcome.FAILURE && challengesAlpha
                        && RandomPicker.chance(DISPERSAL_PROBABILITY, random)) {
                    aggressor.get().leavePack();
                    log.add(aggressor.get().getName() + ", vaincu par le mâle α, quitte la meute et devient solitaire.");
                }
            }
        }
        for (Werewolf omega : pack.getOmegas()) {
            if (RandomPicker.chance(DISPERSAL_PROBABILITY / 2, random)) {
                omega.leavePack();
                log.add(omega.getName() + " (ω) quitte la meute " + pack.getName() + " et devient solitaire.");
            } else if (RandomPicker.chance(OMEGA_AGGRESSION_PROBABILITY, random)) {
                RandomPicker.pick(pack.getMembers(), random)
                        .filter(bully -> bully != omega && bully.canHowl())
                        .ifPresent(bully -> log.add(new AggressionHowl(bully, omega).describe() + "."));
            }
        }
        for (Werewolf demoted : pack.decreaseRanksNaturally()) {
            log.add(demoted.getName() + " perd un rang et devient " + demoted.getRank() + ".");
        }
        for (Werewolf omega : pack.declareOmegas()) {
            log.add(omega.getName() + " est déclaré ω de la meute " + pack.getName() + ".");
        }
    }

    /**
     * Les lycanthropes éveillés chassent pour se nourrir : la chasse en meute
     * est plus efficace que la chasse en solitaire.
     */
    private void hunt() {
        for (Werewolf werewolf : this.getAllWerewolves()) {
            if (!werewolf.isResting() && !werewolf.isInHumanForm()) {
                werewolf.feed(werewolf.isSolitary() ? SOLITARY_HUNT_FOOD : PACK_HUNT_FOOD);
            }
        }
    }

    private void ageWerewolves(RandomGenerator random, List<String> log) {
        for (Werewolf werewolf : this.getAllWerewolves()) {
            if (!RandomPicker.chance(AGEING_PROBABILITY, random)) {
                continue;
            }
            werewolf.growOlder();
            if (werewolf.getAge() > MAX_AGE) {
                werewolf.leavePack();
                werewolf.die();
                log.add(werewolf.getName() + " s'éteint de vieillesse à " + werewolf.getAge() + " ans.");
            }
        }
    }

    private void randomHowl(RandomGenerator random, List<String> log) {
        List<Werewolf> howlers = this.getAllWerewolves().stream().filter(w -> !w.isSolitary() && w.canHowl()).toList();
        RandomPicker.pick(howlers, random).flatMap(Werewolf::howlBelonging).ifPresent(howl -> {
            List<Howl> transcript = this.broadcast(howl);
            log.add(howl.describe() + " : " + (transcript.size() - 1) + " réponse(s).");
        });
    }

    private void transformSomeIntoHumans(RandomGenerator random, List<String> log) {
        for (Werewolf werewolf : this.getAllWerewolves()) {
            if (werewolf.isInHumanForm() || !RandomPicker.chance(HUMAN_TRANSFORMATION_PROBABILITY, random)) {
                continue;
            }
            try {
                boolean escaped = werewolf.transformIntoHuman(random);
                log.add(werewolf.getName() + " se transforme en humain"
                        + (escaped ? " et quitte définitivement le village !" : "."));
            } catch (ActionNotAllowedException e) {
                // Le lycanthrope n'est plus actif : rien à faire.
            }
        }
    }

    private static List<Werewolf> solitariesIn(Enclosure territory) {
        List<Werewolf> solitaries = new ArrayList<>();
        for (Resident resident : territory.getResidents()) {
            if (resident instanceof Werewolf werewolf && werewolf.isAlive() && werewolf.isSolitary()) {
                solitaries.add(werewolf);
            }
        }
        return solitaries;
    }

    /**
     * Noms des meutes fondées successivement.
     */
    private static final class PackNames {

        private static final String[] NAMES = {
            "de la Lune d'Argent", "des Crocs Gelés", "de l'Aurore", "du Blizzard", "des Pins Noirs", "du Givre"
        };

        private PackNames() {
        }

        static String name(int index) {
            String base = NAMES[(index - 1) % NAMES.length];
            int generation = (index - 1) / NAMES.length;
            return generation == 0 ? base : base + " " + (generation + 1);
        }
    }
}
