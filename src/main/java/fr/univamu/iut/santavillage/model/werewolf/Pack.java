package fr.univamu.iut.santavillage.model.werewolf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.random.RandomGenerator;

import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.model.building.Enclosure;
import fr.univamu.iut.santavillage.model.resident.Sex;
import fr.univamu.iut.santavillage.model.resident.Werewolf;
import fr.univamu.iut.santavillage.util.sort.MergeSort;
import fr.univamu.iut.santavillage.util.sort.SortAlgorithm;

/**
 * Meute de lycanthropes, organisée selon une hiérarchie stricte dirigée par
 * le couple α. Les hiérarchies des mâles et des femelles sont distinctes :
 * un lycanthrope ne cherche à dominer que des congénères du même sexe.
 *
 * @author DAMEZ Jean
 */
public class Pack implements Iterable<Werewolf> {

    /**
     * Un adulte dont la force est inférieure à ce ratio de la force moyenne est déclaré ω.
     */
    public static final double OMEGA_STRENGTH_RATIO = 0.6;
    /**
     * Facteur de domination en dessous duquel un lycanthrope perd naturellement un rang.
     */
    public static final int DEMOTION_THRESHOLD = -2;
    /**
     * Nombre de lycanthropes partageant un même rang ordinaire lors de la création d'une hiérarchie.
     */
    public static final int MEMBERS_PER_RANK = 2;

    /**
     * Ordre hiérarchique : rang croissant, puis niveau décroissant.
     */
    public static final Comparator<Werewolf> HIERARCHY_ORDER = Comparator
            .comparing((Werewolf werewolf) -> werewolf.getRank() == null ? Rank.OMEGA : werewolf.getRank())
            .thenComparing(Comparator.comparingInt(Werewolf::getLevel).reversed());

    private final String name;
    private final Enclosure territory;
    private final List<Werewolf> members;
    private final SortAlgorithm sorter;
    private AlphaCouple alphaCouple;

    /**
     * Construit une meute vide.
     *
     * @param name      nom de la meute
     * @param territory enclos dans lequel vit la meute
     */
    public Pack(String name, Enclosure territory) {
        this(name, territory, new MergeSort());
    }

    /**
     * Construit une meute vide avec un algorithme de tri donné.
     *
     * @param name      nom de la meute
     * @param territory enclos dans lequel vit la meute
     * @param sorter    algorithme de tri utilisé pour établir la hiérarchie
     */
    public Pack(String name, Enclosure territory, SortAlgorithm sorter) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Le nom d'une meute ne peut pas être vide.");
        }
        this.name = name.strip();
        this.territory = Objects.requireNonNull(territory);
        this.sorter = Objects.requireNonNull(sorter);
        this.members = new ArrayList<>();
    }

    // ------------------------------------------------------------------
    // Composition de la meute
    // ------------------------------------------------------------------

    /**
     * Crée une nouvelle hiérarchie de meute avec un ensemble de lycanthropes :
     * le couple α est formé du mâle adulte et de la femelle adulte les plus
     * forts, les autres reçoivent un rang selon leur niveau, puis les ω sont
     * déclarés.
     *
     * @param werewolves lycanthropes composant la meute
     */
    public void createHierarchy(Collection<Werewolf> werewolves) {
        for (Werewolf member : new ArrayList<>(members)) {
            this.release(member);
        }
        this.alphaCouple = null;
        for (Werewolf werewolf : werewolves) {
            this.enroll(werewolf);
        }
        Optional<Werewolf> alphaMale = this.strongestAdult(Sex.MALE);
        Optional<Werewolf> alphaFemale = this.strongestAdult(Sex.FEMALE);
        alphaMale.ifPresent(male -> male.setRank(Rank.ALPHA));
        alphaFemale.ifPresent(female -> female.setRank(Rank.ALPHA));
        if (alphaMale.isPresent() && alphaFemale.isPresent()) {
            this.alphaCouple = new AlphaCouple(alphaMale.get(), alphaFemale.get());
        }
        for (Sex sex : Sex.values()) {
            List<Werewolf> others = new ArrayList<>();
            for (Werewolf member : this.members) {
                if (member.getSex() == sex && member.getRank() != Rank.ALPHA) {
                    others.add(member);
                }
            }
            this.sorter.sort(others, Comparator.comparingInt(Werewolf::getLevel).reversed());
            for (int position = 0; position < others.size(); position++) {
                others.get(position).setRank(Rank.ordinaryRank(position / MEMBERS_PER_RANK));
            }
        }
        this.declareOmegas();
    }

    /**
     * Ajoute un lycanthrope à la meute, au rang le plus bas de son sexe (hors ω).
     * S'il appartenait à une autre meute, il la quitte.
     *
     * @param werewolf lycanthrope à ajouter
     */
    public void add(Werewolf werewolf) {
        if (this.members.contains(werewolf)) {
            return;
        }
        Rank lowest = null;
        for (Werewolf member : this.members) {
            Rank rank = member.getRank();
            if (member.getSex() == werewolf.getSex() && rank != null && rank != Rank.OMEGA
                    && (lowest == null || lowest.dominates(rank))) {
                lowest = rank;
            }
        }
        this.enroll(werewolf);
        werewolf.setRank(lowest == null || lowest == Rank.ALPHA ? Rank.BETA : lowest);
        if (this.alphaCouple == null) {
            this.reorganizeAlphaCouple();
        }
    }

    /**
     * Retire un lycanthrope de la meute : il devient solitaire. Si c'était un
     * membre du couple α, le couple est reconstitué.
     *
     * @param werewolf lycanthrope à retirer
     * @return {@code true} s'il faisait partie de la meute
     */
    public boolean remove(Werewolf werewolf) {
        if (!this.members.contains(werewolf)) {
            return false;
        }
        boolean wasAlpha = werewolf.getRank() == Rank.ALPHA;
        this.release(werewolf);
        if (wasAlpha) {
            this.reorganizeAlphaCouple();
        }
        return true;
    }

    /**
     * Constitue un couple α autour d'un mâle α, avec la femelle adulte ayant
     * le plus haut niveau. L'ancien couple est déchu : une femelle déchue
     * prend le même rang que son ancien conjoint.
     *
     * @param male nouveau mâle α (membre adulte de la meute)
     */
    public void formAlphaCouple(Werewolf male) {
        if (!this.members.contains(male) || male.getSex() != Sex.MALE || !male.isAdult()) {
            throw new IllegalArgumentException(male.getName() + " ne peut pas devenir mâle α de la meute " + name + ".");
        }
        // Tout autre mâle encore α (ancien conjoint non dominé, vieux mâle α…) devient β.
        for (Werewolf member : this.members) {
            if (member != male && member.getSex() == Sex.MALE && member.getRank() == Rank.ALPHA) {
                member.setRank(Rank.BETA);
            }
        }
        Rank formerConsortRank = Rank.BETA;
        if (this.alphaCouple != null && this.alphaCouple.male() != male && this.alphaCouple.male().getRank() != null) {
            formerConsortRank = this.alphaCouple.male().getRank();
        }
        male.setRank(Rank.ALPHA);
        Optional<Werewolf> female = this.highestLevelAdult(Sex.FEMALE);
        for (Werewolf member : this.members) {
            if (member.getSex() == Sex.FEMALE && member.getRank() == Rank.ALPHA
                    && female.map(chosen -> chosen != member).orElse(true)) {
                // Une femelle déchue prend le même rang que son ancien conjoint.
                member.setRank(formerConsortRank);
            }
        }
        female.ifPresent(chosen -> chosen.setRank(Rank.ALPHA));
        this.alphaCouple = female.map(chosen -> new AlphaCouple(male, chosen)).orElse(null);
    }

    // ------------------------------------------------------------------
    // Dynamique de la hiérarchie
    // ------------------------------------------------------------------

    /**
     * Un lycanthrope tente d'en dominer un autre. La tentative n'a lieu que
     * si les deux sont du même sexe, que la cible n'est pas la femelle α,
     * que l'agresseur la juge inférieure ou égale en force et, si la cible
     * est le mâle α, que l'agresseur est adulte. L'agresseur l'emporte si son
     * niveau est supérieur ou si la cible est ω ; sinon, la cible se montre
     * agressive.
     *
     * @param aggressor lycanthrope qui tente la domination
     * @param target    lycanthrope visé
     * @param howls     liste recevant les hurlements échangés
     * @return l'issue de la tentative
     */
    public DominationOutcome attemptDomination(Werewolf aggressor, Werewolf target, List<Howl> howls) {
        if (aggressor == target || !this.members.contains(aggressor) || !this.members.contains(target)
                || aggressor.getSex() != target.getSex() || !aggressor.canHowl() || !target.canHowl()) {
            return DominationOutcome.NOT_ATTEMPTED;
        }
        boolean targetIsAlphaMale = target.getRank() == Rank.ALPHA && target.getSex() == Sex.MALE;
        boolean targetIsAlphaFemale = target.getRank() == Rank.ALPHA && target.getSex() == Sex.FEMALE;
        if (targetIsAlphaFemale || !aggressor.considersWeakerOrEqual(target)
                || (targetIsAlphaMale && !aggressor.isAdult())) {
            return DominationOutcome.NOT_ATTEMPTED;
        }
        howls.add(new DominationHowl(aggressor, target));
        if (aggressor.getLevel() > target.getLevel() || target.getRank() == Rank.OMEGA) {
            howls.add(new SubmissionHowl(target, aggressor));
            aggressor.increaseDomination();
            target.decreaseDomination();
            if (target.getRank() != Rank.OMEGA && target.getRank().dominates(aggressor.getRank())) {
                Rank aggressorRank = aggressor.getRank();
                aggressor.setRank(target.getRank());
                target.setRank(aggressorRank);
                if (targetIsAlphaMale) {
                    this.formAlphaCouple(aggressor);
                }
            }
            return DominationOutcome.SUCCESS;
        }
        howls.add(new AggressionHowl(target, aggressor));
        aggressor.decreaseDomination();
        return DominationOutcome.FAILURE;
    }

    /**
     * Fait décroître naturellement le rang des lycanthropes dont le facteur
     * de domination est sous le seuil, sauf s'ils sont les derniers de leur
     * sexe à avoir ce rang.
     *
     * @return les lycanthropes ayant perdu un rang
     */
    public List<Werewolf> decreaseRanksNaturally() {
        List<Werewolf> demoted = new ArrayList<>();
        for (Werewolf member : this.members) {
            Rank rank = member.getRank();
            if (rank == null || rank == Rank.ALPHA || rank == Rank.OMEGA
                    || member.getDominationFactor() >= DEMOTION_THRESHOLD) {
                continue;
            }
            if (this.countWithRank(member.getSex(), rank) > 1 && rank.lower() != rank) {
                member.setRank(rank.lower());
                member.resetDomination();
                demoted.add(member);
            }
        }
        return demoted;
    }

    /**
     * Déclare ω les adultes (hors couple α) dont la force est insuffisante
     * par rapport à la moyenne de la meute.
     *
     * @return les lycanthropes nouvellement déclarés ω
     */
    public List<Werewolf> declareOmegas() {
        List<Werewolf> declared = new ArrayList<>();
        if (this.members.isEmpty()) {
            return declared;
        }
        double averageStrength = this.members.stream().mapToInt(Werewolf::getStrength).average().orElse(0);
        for (Werewolf member : this.members) {
            if (member.isAdult() && member.getRank() != Rank.ALPHA && member.getRank() != Rank.OMEGA
                    && member.getStrength() < averageStrength * OMEGA_STRENGTH_RATIO) {
                member.setRank(Rank.OMEGA);
                declared.add(member);
            }
        }
        return declared;
    }

    /**
     * Lance une reproduction du couple α. Les jeunes sont γ (ou β s'il n'y a
     * pas de β dans la meute) et rejoignent l'enclos de la meute dans la
     * limite des places disponibles.
     *
     * @param random générateur aléatoire
     * @return les jeunes nés et accueillis
     */
    public List<Werewolf> reproduce(RandomGenerator random) {
        if (this.alphaCouple == null || !this.alphaCouple.male().isAlive() || !this.alphaCouple.female().isAlive()) {
            return List.of();
        }
        boolean hasBeta = this.members.stream().anyMatch(member -> member.getRank() == Rank.BETA);
        Rank youngRank = hasBeta ? Rank.GAMMA : Rank.BETA;
        List<Werewolf> born = new ArrayList<>();
        for (Werewolf young : this.alphaCouple.reproduce(random)) {
            try {
                this.territory.welcome(young);
                this.enroll(young);
                young.setRank(youngRank);
                born.add(young);
            } catch (VillageException e) {
                // Enclos plein : la portée est limitée par la place disponible.
                break;
            }
        }
        return born;
    }

    /**
     * Retire de la meute les membres qui ne font plus partie de la simulation.
     *
     * @return les membres retirés
     */
    public List<Werewolf> removeDeadMembers() {
        List<Werewolf> removed = new ArrayList<>();
        Iterator<Werewolf> iterator = this.members.iterator();
        while (iterator.hasNext()) {
            Werewolf member = iterator.next();
            if (!member.isAlive()) {
                removed.add(member);
            }
        }
        for (Werewolf dead : removed) {
            this.remove(dead);
        }
        return removed;
    }

    // ------------------------------------------------------------------
    // Consultation
    // ------------------------------------------------------------------

    /**
     * @return les membres triés par ordre hiérarchique (copie)
     */
    public List<Werewolf> getMembersByHierarchy() {
        List<Werewolf> sorted = new ArrayList<>(members);
        this.sorter.sort(sorted, HIERARCHY_ORDER);
        return sorted;
    }

    /**
     * @return les membres (vue non modifiable)
     */
    public List<Werewolf> getMembers() {
        return Collections.unmodifiableList(this.members);
    }

    /**
     * @return le nombre de membres
     */
    public int size() {
        return this.members.size();
    }

    /**
     * @return {@code true} si la meute n'a plus de membre
     */
    public boolean isEmpty() {
        return this.members.isEmpty();
    }

    /**
     * @param werewolf lycanthrope
     * @return {@code true} s'il appartient à la meute
     */
    public boolean contains(Werewolf werewolf) {
        return this.members.contains(werewolf);
    }

    /**
     * @return le couple α, s'il est constitué
     */
    public Optional<AlphaCouple> getAlphaCouple() {
        return Optional.ofNullable(this.alphaCouple);
    }

    /**
     * @param sex sexe
     * @return le lycanthrope α de ce sexe, s'il existe
     */
    public Optional<Werewolf> currentAlpha(Sex sex) {
        return this.members.stream().filter(member -> member.getSex() == sex && member.getRank() == Rank.ALPHA).findFirst();
    }

    /**
     * @return les lycanthropes ω de la meute
     */
    public List<Werewolf> getOmegas() {
        return this.members.stream().filter(member -> member.getRank() == Rank.OMEGA).toList();
    }

    /**
     * @return le nom de la meute
     */
    public String getName() {
        return this.name;
    }

    /**
     * @return l'enclos de la meute
     */
    public Enclosure getTerritory() {
        return this.territory;
    }

    @Override
    public Iterator<Werewolf> iterator() {
        return this.getMembers().iterator();
    }

    /**
     * @return les caractéristiques de la meute
     */
    public String describe() {
        return String.format("Meute %s (%s) : %d membre(s), %s", this.name, this.territory.getName(), this.members.size(),
                this.alphaCouple == null ? "pas de couple α" : this.alphaCouple.describe());
    }

    /**
     * @return les caractéristiques de la meute et de tous ses membres, par ordre hiérarchique
     */
    public String describeMembers() {
        StringBuilder text = new StringBuilder(describe()).append(System.lineSeparator());
        for (Werewolf member : this.getMembersByHierarchy()) {
            text.append("  ").append(member.describe()).append(System.lineSeparator());
        }
        return text.toString();
    }

    @Override
    public String toString() {
        return this.name;
    }

    // ------------------------------------------------------------------
    // Outils internes
    // ------------------------------------------------------------------

    private void enroll(Werewolf werewolf) {
        if (werewolf.getPack() != null && werewolf.getPack() != this) {
            werewolf.getPack().remove(werewolf);
        }
        if (!this.members.contains(werewolf)) {
            this.members.add(werewolf);
        }
        werewolf.setPack(this);
    }

    private void release(Werewolf werewolf) {
        this.members.remove(werewolf);
        werewolf.setPack(null);
        werewolf.setRank(null);
        if (this.alphaCouple != null && (this.alphaCouple.male() == werewolf || this.alphaCouple.female() == werewolf)) {
            this.alphaCouple = null;
        }
    }

    private void reorganizeAlphaCouple() {
        Optional<Werewolf> male = this.currentAlpha(Sex.MALE).filter(Werewolf::isAdult).or(() -> this.strongestAdult(Sex.MALE));
        if (male.isPresent()) {
            this.formAlphaCouple(male.get());
        } else {
            this.alphaCouple = null;
        }
    }

    private Optional<Werewolf> strongestAdult(Sex sex) {
        return this.members.stream().filter(member -> member.getSex() == sex && member.isAdult())
                .max(Comparator.comparingInt(Werewolf::getStrength));
    }

    private Optional<Werewolf> highestLevelAdult(Sex sex) {
        return this.members.stream().filter(member -> member.getSex() == sex && member.isAdult())
                .max(Comparator.comparingInt(Werewolf::getLevel));
    }

    private long countWithRank(Sex sex, Rank rank) {
        return this.members.stream().filter(member -> member.getSex() == sex && member.getRank() == rank).count();
    }
}
