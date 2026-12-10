package fr.univamu.iut.santavillage.ui.console;

import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.model.building.Building;
import fr.univamu.iut.santavillage.model.building.BuildingType;
import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.village.Village;
import fr.univamu.iut.santavillage.simulation.GameStatus;
import fr.univamu.iut.santavillage.simulation.SantaVillageGame;
import fr.univamu.iut.santavillage.simulation.SimulationListener;
import fr.univamu.iut.santavillage.simulation.TurnReport;
import fr.univamu.iut.santavillage.simulation.TutorialPage;
import fr.univamu.iut.santavillage.util.sort.MergeSort;

/**
 * Interface en ligne de commande : un menu permet de diriger le Père Noël.
 * Chaque entrée du menu est une commande (modèle de conception
 * Commande) associée à son numéro.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public class ConsoleUI implements SimulationListener {

    /**
     * Nombre maximal de personnages affichés dans le classement.
     */
    public static final int RANKING_SIZE = 10;

    private final SantaVillageGame game;
    private final Village village;
    private final ConsoleIO io;
    private final Map<Integer, MenuCommand> commands;
    private boolean running;

    /**
     * Action déclenchée par une entrée du menu.
     */
    @FunctionalInterface
    private interface Action {

        /**
         * Exécute l'action.
         *
         * @throws VillageException si l'action du Père Noël échoue
         */
        void run() throws VillageException;
    }

    /**
     * Entrée du menu.
     *
     * @param label  libellé affiché
     * @param cost   coût en actions du Père Noël
     * @param action action déclenchée
     */
    private record MenuCommand(String label, int cost, Action action) {
    }

    /**
     * Construit l'interface en ligne de commande.
     *
     * @param game partie à diriger
     * @param io   entrées / sorties
     */
    public ConsoleUI(SantaVillageGame game, ConsoleIO io) {
        this.game = Objects.requireNonNull(game);
        this.village = game.getVillage();
        this.io = Objects.requireNonNull(io);
        this.commands = new LinkedHashMap<>();
        this.commands.put(1, new MenuCommand("Afficher le village et ses bâtiments", 0, this::showVillage));
        this.commands.put(2, new MenuCommand("Afficher tous les personnages", 0, this::showResidents));
        this.commands.put(3, new MenuCommand("Afficher la colonie de lycanthropes", 0, this::showColony));
        this.commands.put(4, new MenuCommand("Classement des personnages par magie de Noël", 0, this::showRanking));
        this.commands.put(5, new MenuCommand("Examiner un bâtiment", 1, this::examine));
        this.commands.put(6, new MenuCommand("Demander l'entretien d'un bâtiment", 1, this::maintain));
        this.commands.put(7, new MenuCommand("Transférer un personnage", 1, this::transfer));
        this.commands.put(8, new MenuCommand("Construire un bâtiment", 1, this::build));
        this.commands.put(9, new MenuCommand("Passer à l'unité de temps suivante", 0, this::endTurn));
        this.commands.put(10, new MenuCommand("Comment jouer ?", 0, this::showHelp));
        this.commands.put(0, new MenuCommand("Quitter", 0, this::quit));
        game.addListener(this);
    }

    /**
     * Lance la boucle principale du menu, jusqu'à la fin de la partie ou
     * jusqu'à ce que l'utilisateur quitte.
     */
    public void run() {
        this.running = true;
        this.io.println("=== Bienvenue au " + this.village.getName() + " (difficulté " + this.game.getDifficulty() + ") ===");
        this.io.println("Objectif : faire monter la magie de Noël pour lancer la tournée du Père Noël.");
        // Au lancement : seulement la page « L'essentiel », le reste avec le choix 10.
        TutorialPage essential = this.game.tutorial().get(0);
        this.io.println("=== Comment jouer ? " + essential.title() + " ===");
        this.io.println(essential.text());
        this.io.println("(tape 10 pour le tutoriel complet : actions, personnages, bâtiments, loups...)");
        this.io.println(this.village.describe());
        while (this.running && !this.game.getStatus().isOver()) {
            this.showMenu();
            Optional<Integer> choice = this.io.readInt("Votre choix : ", 0, this.commands.size() - 1);
            if (choice.isEmpty()) {
                break;
            }
            this.execute(this.commands.get(choice.get()));
        }
        if (this.game.getStatus().isOver()) {
            this.io.println(this.game.getStatus() == GameStatus.WON
                    ? "*** Bravo ! La magie de Noël est au plus haut : la tournée du Père Noël est lancée ! ***"
                    : "*** Hélas… la magie de Noël s'est éteinte, Noël est annulé. ***");
        }
        this.io.println("Au revoir !");
    }

    private void showMenu() {
        this.io.println("");
        this.io.println("--- " + this.game.summary() + " ---");
        this.commands.forEach((number, command) -> this.io.println(String.format(" %d. %s%s", number, command.label(),
                command.cost() > 0 ? " [" + command.cost() + " action]" : "")));
    }

    private void execute(MenuCommand command) {
        try {
            command.action().run();
        } catch (VillageException e) {
            this.io.println("  Impossible : " + e.getMessage());
        }
    }

    private void showVillage() {
        this.io.println(this.village.describe());
        List<Building> buildings = this.village.getBuildings();
        for (int index = 0; index < buildings.size(); index++) {
            this.io.println(String.format("  %2d. %s", index + 1, this.shortDescription(buildings.get(index))));
        }
    }

    private void showHelp() {
        List<TutorialPage> pages = this.game.tutorial();
        Optional<TutorialPage> page = this.io.choose("Quelle page du tutoriel ?", pages, TutorialPage::title);
        while (page.isPresent()) {
            this.io.println("");
            this.io.println("=== " + page.get().title() + " ===");
            this.io.println(page.get().text());
            this.io.println("");
            page = this.io.choose("Autre page ?", pages, TutorialPage::title);
        }
    }

    private void showResidents() {
        this.io.println(this.village.describeAllResidents());
    }

    private void showColony() {
        this.io.println(this.village.getColony().describeAllWerewolves());
    }

    private void showRanking() {
        List<Resident> ranking = this.village.getRanking(new MergeSort());
        this.io.println("Classement par magie de Noël (tri fusion) :");
        for (int index = 0; index < Math.min(RANKING_SIZE, ranking.size()); index++) {
            Resident resident = ranking.get(index);
            this.io.println(String.format("  %2d. %-30s magie %3d", index + 1, resident, resident.getChristmasMagic()));
        }
    }

    private void examine() throws VillageException {
        Optional<Building> building = this.chooseBuilding("Quel bâtiment examiner ?", this.village.getBuildings());
        if (building.isPresent()) {
            this.io.println(this.game.examine(building.get()));
        }
    }

    private void maintain() throws VillageException {
        List<Building> candidates = this.village.getBuildings().stream().filter(Building::requiresMaintenance).toList();
        Optional<Building> building = this.chooseBuilding("Quel bâtiment faire entretenir ? (il doit être sale et vide)",
                candidates);
        if (building.isPresent()) {
            this.game.requestMaintenance(building.get());
            this.io.println("  " + building.get().getName() + " est maintenant propre.");
        }
    }

    private void transfer() throws VillageException {
        Optional<Building> source = this.chooseBuilding("Depuis quel bâtiment ?", this.village.getHostingBuildings().stream()
                .filter(building -> building.getResidentCount() > 0).toList());
        if (source.isEmpty()) {
            return;
        }
        List<Resident> residents = List.copyOf(source.get().getResidents());
        Optional<Resident> resident = this.io.choose("Quel personnage ?", residents, Resident::describe);
        if (resident.isEmpty()) {
            return;
        }
        List<Building> destinations = this.village.getHostingBuildings().stream()
                .filter(building -> building != source.get() && building.admits(resident.get())).toList();
        Optional<Building> destination = this.chooseBuilding("Vers quel bâtiment ? (seuls ceux qui l'admettent sont proposés)",
                destinations);
        if (destination.isPresent()) {
            this.game.transfer(resident.get(), destination.get());
            this.io.println("  " + resident.get() + " a été transféré vers " + destination.get().getName() + ".");
        }
    }

    private void build() throws VillageException {
        Optional<BuildingType> type = this.io.choose(String.format("Quel bâtiment construire ? (%.0f m² libres)",
                this.village.getMaxArea() - this.village.getUsedArea()), Arrays.asList(BuildingType.values()),
                buildingType -> String.format("%s (%.0f m²)", buildingType, buildingType.getArea()));
        if (type.isEmpty()) {
            return;
        }
        Optional<String> name = this.io.readLine("Nom du nouveau bâtiment : ").filter(text -> !text.isBlank());
        if (name.isPresent()) {
            Building building = this.game.build(type.get(), name.get());
            this.io.println("  " + building.getName() + " a été construit.");
        }
    }

    private void endTurn() {
        this.game.endTurn();
    }

    private void quit() {
        this.running = false;
    }

    @Override
    public void onTurnCompleted(TurnReport report) {
        this.io.println("");
        this.io.println("=== Unité de temps n°" + report.turn() + " terminée (" + report.time() + ") — magie de Noël "
                + report.totalMagic() + " ===");
        if (report.events().isEmpty()) {
            this.io.println("  Rien de notable.");
        }
        for (String event : report.events()) {
            this.io.println("  • " + event);
        }
    }

    private Optional<Building> chooseBuilding(String title, List<Building> buildings) {
        return this.io.choose(title, buildings, this::shortDescription);
    }

    private String shortDescription(Building building) {
        StringBuilder text = new StringBuilder(String.format("%-28s %-28s", building.getName(), building.getKindName()));
        if (building.canHostResidents()) {
            text.append(String.format(" %2d/%-2d", building.getResidentCount(), building.getCapacity()));
        }
        if (building.requiresMaintenance()) {
            text.append(" propreté ").append(building.getCleanliness());
        }
        return text.toString();
    }
}
