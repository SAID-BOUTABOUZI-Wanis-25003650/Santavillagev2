package fr.univamu.iut.santavillage.simulation;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

import fr.univamu.iut.santavillage.exception.ActionLimitReachedException;
import fr.univamu.iut.santavillage.exception.ResidentNotFoundException;
import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.model.building.Building;
import fr.univamu.iut.santavillage.model.building.BuildingType;
import fr.univamu.iut.santavillage.model.building.Storehouse;
import fr.univamu.iut.santavillage.model.resident.LivingSnowman;
import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.village.Santa;
import fr.univamu.iut.santavillage.model.village.Village;
import fr.univamu.iut.santavillage.model.werewolf.Colony;

/**
 * Partie en cours (modèle de conception Façade) : point d'accès
 * unique des interfaces utilisateur. Elle dirige le Père Noël en limitant
 * son nombre d'actions par unité de temps et délègue l'écoulement du temps
 * au SimulationEngine.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public class SantaVillageGame implements AutoCloseable {

    private final Village village;
    private final Santa santa;
    private final SimulationEngine engine;
    private final ActionBudget budget;
    private final ClockTicker clockTicker;
    private final Difficulty difficulty;

    /**
     * Construit une partie sur un village donné.
     *
     * @param village    village (avec une tour de l'horloge)
     * @param difficulty difficulté
     * @param seed       graine du générateur aléatoire
     */
    public SantaVillageGame(Village village, Difficulty difficulty, long seed) {
        this.village = Objects.requireNonNull(village);
        this.difficulty = Objects.requireNonNull(difficulty);
        this.santa = village.getSanta();
        this.engine = new SimulationEngine(village, difficulty, seed);
        this.budget = new ActionBudget(difficulty.getActionsPerTurn());
        this.clockTicker = new ClockTicker(village.getClockTower().orElseThrow());
    }

    /**
     * Crée une partie sur le village du scénario par défaut.
     *
     * @param difficulty difficulté
     * @param seed       graine du générateur aléatoire
     * @return la partie
     * @throws VillageException si le scénario est incohérent
     */
    public static SantaVillageGame newDefaultGame(Difficulty difficulty, long seed) throws VillageException {
        return new SantaVillageGame(VillageScenario.createDefaultWithPacks(), difficulty, seed);
    }

    /**
     * Le Père Noël examine un bâtiment.
     *
     * @param building bâtiment
     * @return les caractéristiques du bâtiment et de ses personnages
     * @throws ActionLimitReachedException si le Père Noël n'a plus d'action
     */
    public String examine(Building building) throws ActionLimitReachedException {
        this.ensurePlaying();
        this.budget.ensureAvailable();
        String description = this.santa.examine(building);
        this.budget.consume();
        return description;
    }

    /**
     * Le Père Noël demande l'entretien d'un bâtiment.
     *
     * @param building bâtiment
     * @throws VillageException si l'entretien est impossible ou si le Père Noël n'a plus d'action
     */
    public void requestMaintenance(Building building) throws VillageException {
        this.ensurePlaying();
        this.budget.ensureAvailable();
        this.santa.requestMaintenance(building);
        this.budget.consume();
    }

    /**
     * Le Père Noël transfère un personnage vers un autre bâtiment.
     *
     * @param resident    personnage
     * @param destination bâtiment d'arrivée
     * @throws VillageException si le transfert est impossible ou si le Père Noël n'a plus d'action
     */
    public void transfer(Resident resident, Building destination) throws VillageException {
        this.ensurePlaying();
        this.budget.ensureAvailable();
        Building source = this.village.findBuildingOf(resident)
                .orElseThrow(() -> new ResidentNotFoundException(resident + " n'est dans aucun bâtiment."));
        this.santa.transfer(resident, source, destination);
        this.budget.consume();
    }

    /**
     * Le Père Noël fait construire un nouveau bâtiment (fonctionnalité supplémentaire).
     *
     * @param type type de bâtiment
     * @param name nom du bâtiment
     * @return le bâtiment construit
     * @throws VillageException si la construction est impossible ou si le Père Noël n'a plus d'action
     */
    public Building build(BuildingType type, String name) throws VillageException {
        this.ensurePlaying();
        this.budget.ensureAvailable();
        Storehouse supplier = this.village.getStorehouses().stream().findFirst().orElse(null);
        if (type == BuildingType.CONFECTIONERY && supplier == null) {
            throw new VillageException("Construisez d'abord une réserve pour approvisionner la confiserie.");
        }
        Building building = type.create(name, supplier);
        this.village.addBuilding(building);
        this.budget.consume();
        return building;
    }

    /**
     * Termine l'unité de temps courante : la simulation avance et le Père
     * Noël récupère toutes ses actions.
     *
     * @return le compte rendu de l'unité de temps
     */
    public TurnReport endTurn() {
        TurnReport report = this.engine.step();
        this.budget.reset();
        return report;
    }

    /**
     * Démarre l'horloge temps réel de la tour (une minute simulée par seconde).
     */
    public void startClock() {
        this.clockTicker.start(Duration.ofSeconds(1));
    }

    /**
     * Abonne un observateur aux comptes rendus de la simulation.
     *
     * @param listener observateur
     */
    public void addListener(SimulationListener listener) {
        this.engine.addListener(listener);
    }

    /**
     * @return le village
     */
    public Village getVillage() {
        return this.village;
    }

    /**
     * @return le moteur de simulation
     */
    public SimulationEngine getEngine() {
        return this.engine;
    }

    /**
     * @return l'état de la partie
     */
    public GameStatus getStatus() {
        return this.engine.getStatus();
    }

    /**
     * @return le nombre d'actions restantes au Père Noël
     */
    public int getRemainingActions() {
        return this.budget.getRemaining();
    }

    /**
     * @return la difficulté de la partie
     */
    public Difficulty getDifficulty() {
        return this.difficulty;
    }

    /**
     * @return un résumé de la situation : heure, magie et objectifs
     */
    public String summary() {
        return String.format("%s | magie de Noël %d (défaite ≤ %d, victoire ≥ %d) | actions restantes : %d/%d",
                this.village.getClockTower().map(tower -> tower.tellTime()).orElse("?"), this.village.getTotalMagic(),
                this.engine.getLoseThreshold(), this.engine.getWinThreshold(), this.budget.getRemaining(), this.budget.getMaxActions());
    }

    /**
     * Le tutoriel, page par page : l'essentiel d'abord, puis le détail.
     *
     * @return les pages du tutoriel, avec les seuils de la partie en cours
     */
    public List<TutorialPage> tutorial() {
        int win = this.engine.getWinThreshold();
        int lose = this.engine.getLoseThreshold();
        int actions = this.budget.getMaxActions();
        return List.of(
                new TutorialPage("L'essentiel", """
                        Tu es le Père Noël. Ton but : faire monter la magie de Noël du village.

                          VICTOIRE : la magie atteint %d (à partir de l'unité de temps n°%d)
                          DÉFAITE  : la magie tombe à %d ou moins

                        Un tour de jeu :
                          1. tu fais jusqu'à %d actions (transférer, entretenir, construire, examiner) ;
                          2. tu passes au « Temps suivant » : les personnages agissent tout seuls
                             et tu récupères tes actions.

                        Les 4 règles qui comptent le plus :
                          - mets chaque personnage dans un bâtiment où il gagne de la magie
                            (atelier, aire de jeux, école de magie...) ;
                          - faim ou fatigue à 80 ou plus = il perd de la magie à chaque tour :
                            envoie-le à la confiserie (faim) ou au dortoir (fatigue) ;
                          - un bâtiment sale fait perdre de la magie aux humanoïdes : vide-le puis
                            fais-le entretenir ;
                          - ne mets jamais d'humanoïdes avec des loups : ils peuvent être dévorés.

                        Pages suivantes : tes actions, les personnages, les bâtiments, la propreté,
                        les constructions et les loups.""".formatted(win, SimulationEngine.PREPARATION_TURNS, lose, actions)),
                new TutorialPage("Tes actions", """
                        Tu as %d actions par unité de temps. Les affichages sont gratuits.

                          Transférer (1 action)   : déplacer un personnage vers un autre bâtiment.
                                                    Seuls les bâtiments qui l'acceptent sont proposés.
                          Entretenir (1 action)   : nettoyer un bâtiment. Il doit être SALE et VIDE.
                          Construire (1 action)   : ajouter un bâtiment, s'il reste de la place.
                          Examiner   (1 action)   : voir le détail d'un bâtiment et de ses occupants.
                          Temps suivant (gratuit) : les personnages agissent, des événements arrivent,
                                                    et tes actions reviennent.

                        Gratuit : afficher le village, les personnages, la colonie de loups et
                        le classement par magie.""".formatted(actions)),
                new TutorialPage("Les personnages", """
                        Chaque personnage a une faim, une fatigue et une magie (de 0 à 100).
                        Il gagne de la magie en faisant son activité dans le bon bâtiment.

                        Humanoïdes :
                          lutin              : travaille, se divertit et fait de la magie.
                                               Devient parfois farceur (farces dans son bâtiment).
                          elfe postier       : travaille, seulement au bureau de poste.
                          fée de Noël        : travaille et fait de la magie.
                          enfant visiteur    : se divertit. Sa magie compte DOUBLE.

                        Créatures :
                          renne              : vit dans un enclos et s'y repose.
                          bonhomme de neige  : fait de la magie. Il FOND s'il reste plus de %d
                                               unités de temps à l'intérieur : garde-le dehors
                                               (enclos ouvert, aire de jeux).
                          esprit du Nord     : fait de la magie.
                          lycanthrope        : vit en meute (voir la page des loups).

                        Un personnage qui dort ne mange pas et ne voit pas les farces.""".formatted(
                        LivingSnowman.MAX_INDOOR_TURNS)),
                new TutorialPage("Les bâtiments", """
                        À quoi sert chaque bâtiment, et qui peut y aller :

                          chalet dortoir         : les humanoïdes s'y reposent (un masculin, un féminin).
                          confiserie             : tout le monde y mange quand il a faim.
                                                   Elle prend la nourriture dans une réserve.
                          atelier de fabrication : lutins et fées y travaillent (+ magie).
                          bureau de poste        : les elfes postiers y travaillent (+ magie).
                          école de magie         : les êtres fantastiques y font de la magie.
                          boutique de jouets     : on s'y divertit (pas de créatures).
                          aire de jeux           : dehors ; on s'y divertit ou on fait de la magie.
                                                   Elle se salit deux fois plus vite.
                          enclos, enclos ouvert  : une seule espèce de créature par enclos.
                                                   Les créatures s'y reposent.

                        N'accueillent personne :
                          réserve                : stock de nourriture, livré régulièrement.
                          maison du Père Noël    : décor du village.
                          tour de l'horloge      : donne l'heure du village.

                        Pour transférer quelqu'un, le bâtiment doit l'accepter ET avoir de la place."""),
                new TutorialPage("Propreté et entretien", """
                        Les bâtiments se salissent avec le temps : bon -> correct -> sale.

                          - Un bâtiment SALE fait perdre 1 de magie par tour à chaque humanoïde
                            qui s'y trouve. Les créatures, elles, ne sont pas gênées.
                          - Pour l'entretenir, il doit être sale ET vide : transfère d'abord ses
                            occupants ailleurs, puis « Faire entretenir ».
                          - La réserve n'a jamais besoin d'entretien.

                        Et l'enclos des loups ?
                          C'est le territoire de la meute : les loups y vivent et s'y reposent.
                          Un loup en meute ne peut pas être déplacé, donc l'enclos n'est jamais vide
                          et on ne peut pas le nettoyer. Ce n'est pas grave : la saleté ne gêne pas
                          les loups. Ne perds pas d'actions dessus.

                        Priorité : les bâtiments où il y a des humanoïdes (dortoirs, atelier,
                        confiserie, aire de jeux...)."""),
                new TutorialPage("Construire", """
                        Construire coûte 1 action et prend de la superficie (le village est limité).
                        Construis quand un bâtiment utile est plein. Exemples :

                          confiserie       : trop de personnages affamés (il faut une réserve).
                          chalet dortoir   : trop de personnages fatigués, dortoir plein.
                          atelier          : plus de lutins et de fées au travail = plus de magie.
                          école de magie   : pour les êtres fantastiques (lutins, fées, esprits...).
                          enclos ouvert    : pour séparer des créatures, garder un bonhomme de neige
                                             dehors, ou laisser des loups solitaires fonder une meute.
                          réserve          : plus de nourriture pour les confiseries.

                        Un nouveau bâtiment est vide : pense ensuite à y transférer des personnages."""),
                new TutorialPage("Les lycanthropes (loups-garous)", """
                        Ils vivent en meutes, une par enclos. Tu ne les contrôles PAS : la meute
                        vit toute seule.

                          - Rangs : α (alpha, le chef), puis β, γ, δ... et ω (oméga, le souffre-douleur).
                            Le mâle α et la femelle α forment le couple qui a les petits.
                          - Les loups se défient entre eux pour monter en rang : le plus fort (force,
                            âge, rang) gagne et prend la place de l'autre.
                          - Un loup vaincu ou un ω peut quitter la meute : il devient SOLITAIRE.
                          - Saison des amours un jour sur %d : le couple α a de 1 à 7 louveteaux.
                          - Les meutes chassent pour manger. Parfois un loup prend forme humaine.

                        Ce que tu peux faire :
                          - déplacer un loup SOLITAIRE (un loup en meute ne bouge pas seul) ;
                          - un mâle et une femelle adultes solitaires dans le même enclos fondent
                            une nouvelle meute ;
                          - surveiller : un loup avec des humanoïdes peut en dévorer un (surtout
                            s'ils dorment), et ceux qui le voient perdent 20 de magie.

                        Pour voir les meutes et les rangs : choix 3 (console) ou bouton Colonie.""".formatted(
                        Colony.MATING_CYCLE_DAYS)));
    }

    /**
     * Le tutoriel complet en un seul texte.
     *
     * @return toutes les pages du tutoriel à la suite
     */
    public String howToPlay() {
        StringBuilder text = new StringBuilder("=== Comment jouer ? ===").append(System.lineSeparator());
        for (TutorialPage page : this.tutorial()) {
            text.append(System.lineSeparator()).append("--- ").append(page.title()).append(" ---")
                    .append(System.lineSeparator()).append(page.text()).append(System.lineSeparator());
        }
        return text.toString();
    }

    private void ensurePlaying() throws ActionLimitReachedException {
        if (this.getStatus().isOver()) {
            throw new ActionLimitReachedException("La partie est terminée : " + getStatus());
        }
    }

    /**
     * Arrête l'horloge et les fils d'exécution de la simulation.
     */
    @Override
    public void close() {
        this.clockTicker.close();
        this.engine.close();
    }
}
