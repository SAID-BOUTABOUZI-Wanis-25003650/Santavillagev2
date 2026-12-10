package fr.univamu.iut.santavillage.ui.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableCellRenderer;

import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.model.building.Building;
import fr.univamu.iut.santavillage.model.building.BuildingType;
import fr.univamu.iut.santavillage.model.building.Cleanliness;
import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.village.Village;
import fr.univamu.iut.santavillage.simulation.GameStatus;
import fr.univamu.iut.santavillage.simulation.SantaVillageGame;
import fr.univamu.iut.santavillage.simulation.SimulationEngine;
import fr.univamu.iut.santavillage.simulation.SimulationListener;
import fr.univamu.iut.santavillage.simulation.TurnReport;
import fr.univamu.iut.santavillage.util.sort.MergeSort;

/**
 * Fenêtre principale de l'interface graphique Swing : liste des bâtiments,
 * personnages du bâtiment sélectionné, jauge de magie de Noël, journal des
 * événements et boutons d'action du Père Noël.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim
 */
public class SantaVillageFrame extends JFrame implements SimulationListener {

    private static final long serialVersionUID = 1L;
    private static final Color CHRISTMAS_RED = new Color(178, 34, 34);
    private static final Color CHRISTMAS_GREEN = new Color(0, 110, 51);
    private static final Color WARNING_ORANGE = new Color(230, 120, 0);
    private static final Color LIGHT_RED = new Color(255, 205, 210);
    private static final Color SELECTION_BLUE = new Color(187, 222, 251);
    private static final Color LIGHT_ORANGE = new Color(255, 224, 178);
    private static final Font TEXT_FONT = new Font(Font.SANS_SERIF, Font.PLAIN, 15);

    private final transient SantaVillageGame game;
    private final transient Village village;
    private final DefaultListModel<Building> buildingListModel = new DefaultListModel<>();
    private final JList<Building> buildingList = new JList<>(buildingListModel);
    private final ResidentTableModel residentTableModel = new ResidentTableModel();
    private final JTable residentTable = new JTable(residentTableModel);
    private final JTextArea logArea = new JTextArea();
    private final JLabel summaryLabel = new JLabel();
    private final JLabel clockLabel = new JLabel();
    private final JLabel magicLabel = new JLabel();
    private final JProgressBar magicBar = new JProgressBar();
    private final JButton nextTurnButton = new JButton("Temps suivant ▶");
    private final Timer clockTimer;

    /**
     * Construit la fenêtre.
     *
     * @param game partie à diriger
     */
    public SantaVillageFrame(SantaVillageGame game) {
        super(game.getVillage().getName());
        this.game = Objects.requireNonNull(game);
        this.village = game.getVillage();
        this.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        this.setLayout(new BorderLayout(8, 8));
        this.add(this.createHeader(), BorderLayout.NORTH);
        this.add(this.createCenter(), BorderLayout.CENTER);
        this.add(this.createActions(), BorderLayout.SOUTH);
        this.setPreferredSize(new Dimension(1400, 860));
        this.pack();
        this.setLocationRelativeTo(null);

        game.addListener(this);
        this.clockTimer = new Timer(1000, event -> clockLabel.setText(currentTime()));
        this.clockTimer.start();
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent event) {
                clockTimer.stop();
                game.close();
            }
        });
        this.log("Bienvenue au " + this.village.getName() + " ! Faites monter la magie de Noël pour lancer la tournée.");
        this.log("La tournée ne peut partir qu'après " + SimulationEngine.PREPARATION_TURNS + " unités de temps de préparation.");
        this.refresh();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(8, 4));
        header.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 16));
        JLabel title = new JLabel("Village du Père Noël — difficulté " + game.getDifficulty());
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        title.setForeground(CHRISTMAS_RED);
        this.clockLabel.setFont(this.clockLabel.getFont().deriveFont(Font.BOLD, 18f));
        this.magicBar.setStringPainted(false);
        this.magicBar.setPreferredSize(new Dimension(0, 18));
        this.magicLabel.setFont(TEXT_FONT.deriveFont(Font.BOLD, 18f));
        this.summaryLabel.setFont(TEXT_FONT);
        this.magicBar.setForeground(CHRISTMAS_GREEN);
        JPanel top = new JPanel(new BorderLayout());
        top.add(title, BorderLayout.WEST);
        top.add(this.clockLabel, BorderLayout.EAST);
        header.add(top, BorderLayout.NORTH);
        JPanel magicPanel = new JPanel(new BorderLayout(4, 2));
        magicPanel.add(this.magicLabel, BorderLayout.NORTH);
        magicPanel.add(this.magicBar, BorderLayout.CENTER);
        header.add(magicPanel, BorderLayout.CENTER);
        header.add(this.summaryLabel, BorderLayout.SOUTH);
        return header;
    }

    private JSplitPane createCenter() {
        this.buildingList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.buildingList.setCellRenderer(new BuildingRenderer());
        this.buildingList.setFont(TEXT_FONT);
        this.buildingList.setSelectionBackground(SELECTION_BLUE);
        this.buildingList.setSelectionForeground(Color.BLACK);
        this.buildingList.addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                this.refreshResidents();
            }
        });
        JScrollPane buildingScroll = new JScrollPane(buildingList);
        buildingScroll.setBorder(BorderFactory.createTitledBorder("Bâtiments"));

        this.residentTable.setAutoCreateRowSorter(true);
        this.residentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        this.residentTable.setFont(TEXT_FONT);
        this.residentTable.setSelectionBackground(SELECTION_BLUE);
        this.residentTable.setSelectionForeground(Color.BLACK);
        this.residentTable.setRowHeight(28);
        this.residentTable.getTableHeader().setFont(TEXT_FONT.deriveFont(Font.BOLD));
        // Faim et fatigue en couleur : orange à 50, rouge à 80 (le personnage perd de la magie).
        GaugeRenderer gauge = new GaugeRenderer();
        this.residentTable.getColumnModel().getColumn(5).setCellRenderer(gauge);
        this.residentTable.getColumnModel().getColumn(6).setCellRenderer(gauge);
        this.residentTable.getColumnModel().getColumn(0).setMaxWidth(50);
        this.residentTable.getColumnModel().getColumn(1).setPreferredWidth(170);
        JScrollPane residentScroll = new JScrollPane(residentTable);
        residentScroll.setBorder(BorderFactory.createTitledBorder("Personnages du bâtiment sélectionné"));

        this.logArea.setEditable(false);
        this.logArea.setLineWrap(true);
        this.logArea.setWrapStyleWord(true);
        this.logArea.setFont(TEXT_FONT);
        this.logArea.setMargin(new java.awt.Insets(6, 8, 6, 8));
        JScrollPane logScroll = new JScrollPane(logArea);
        logScroll.setBorder(BorderFactory.createTitledBorder("Journal du village"));

        JSplitPane right = new JSplitPane(JSplitPane.VERTICAL_SPLIT, residentScroll, logScroll);
        right.setResizeWeight(0.6);
        JSplitPane center = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildingScroll, right);
        center.setResizeWeight(0.3);
        center.setDividerLocation(500);
        return center;
    }

    private JPanel createActions() {
        JPanel actions = new JPanel(new GridLayout(2, 0, 6, 6));
        actions.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        actions.add(button("Examiner", "Voir le détail du bâtiment sélectionné (1 action)", this::examine));
        actions.add(button("Faire entretenir", "Nettoyer le bâtiment sélectionné : il doit être sale et vide (1 action)", this::maintain));
        actions.add(button("Transférer", "Déplacer le personnage sélectionné dans le tableau (1 action)", this::transfer));
        actions.add(button("Construire", "Construire un nouveau bâtiment (1 action)", this::build));
        actions.add(button("Colonie", "Voir les meutes de lycanthropes (gratuit)", this::showColony));
        actions.add(button("Classement", "Personnages triés par magie de Noël (gratuit)", this::showRanking));
        actions.add(button("Comment jouer ?", "Revoir le but du jeu et les règles", this::showHelp));
        this.nextTurnButton.addActionListener(event -> this.nextTurn());
        this.nextTurnButton.setForeground(CHRISTMAS_RED);
        this.nextTurnButton.setFont(TEXT_FONT.deriveFont(Font.BOLD));
        this.nextTurnButton.setToolTipText("Passer à l'unité de temps suivante : les personnages agissent et tu récupères tes actions");
        actions.add(this.nextTurnButton);
        return actions;
    }

    private static JButton button(String label, String tooltip, Runnable action) {
        JButton button = new JButton(label);
        button.setFont(TEXT_FONT);
        button.setToolTipText(tooltip);
        button.addActionListener(event -> action.run());
        return button;
    }

    private void examine() {
        this.selectedBuilding().ifPresent(building -> this.perform(() -> this.showText("Examen", this.game.examine(building))));
    }

    private void maintain() {
        this.selectedBuilding().ifPresent(building -> this.perform(() -> {
            this.game.requestMaintenance(building);
            this.log(building.getName() + " a été entretenu.");
        }));
    }

    private void transfer() {
        Optional<Resident> resident = this.selectedResident();
        if (resident.isEmpty()) {
            this.warn("Sélectionnez d'abord un personnage dans le tableau.");
            return;
        }
        Building source = this.buildingList.getSelectedValue();
        List<Building> destinations = this.village.getHostingBuildings().stream()
                .filter(building -> building != source && building.admits(resident.get())).toList();
        if (destinations.isEmpty()) {
            this.warn("Aucun bâtiment ne peut accueillir " + resident.get() + ".");
            return;
        }
        JComboBox<Building> choice = new JComboBox<>(destinations.toArray(new Building[0]));
        choice.setRenderer(new BuildingRenderer());
        int answer = JOptionPane.showConfirmDialog(this, choice, "Transférer " + resident.get() + " vers…",
                JOptionPane.OK_CANCEL_OPTION);
        if (answer == JOptionPane.OK_OPTION && choice.getSelectedItem() instanceof Building destination) {
            this.perform(() -> {
                this.game.transfer(resident.get(), destination);
                this.log(resident.get() + " a été transféré vers " + destination.getName() + ".");
            });
        }
    }

    private void build() {
        JComboBox<BuildingType> type = new JComboBox<>(BuildingType.values());
        int answer = JOptionPane.showConfirmDialog(this, type,
                String.format("Construire (%.0f m² libres)", this.village.getMaxArea() - this.village.getUsedArea()),
                JOptionPane.OK_CANCEL_OPTION);
        if (answer != JOptionPane.OK_OPTION) {
            return;
        }
        String name = JOptionPane.showInputDialog(this, "Nom du nouveau bâtiment :");
        if (name != null && !name.isBlank()) {
            this.perform(() -> this.log(this.game.build((BuildingType) type.getSelectedItem(), name).getName() + " a été construit."));
        }
    }

    private void showColony() {
        this.showText("Colonie de lycanthropes", this.village.getColony().describeAllWerewolves());
    }

    private void showRanking() {
        StringBuilder text = new StringBuilder();
        List<Resident> ranking = this.village.getRanking(new MergeSort());
        for (int index = 0; index < ranking.size(); index++) {
            Resident resident = ranking.get(index);
            text.append(String.format("%2d. %-32s magie %3d%n", index + 1, resident, resident.getChristmasMagic()));
        }
        this.showText("Classement par magie de Noël", text.toString());
    }

    private void nextTurn() {
        if (!this.game.getStatus().isOver()) {
            this.game.endTurn();
        }
    }

    /**
     * Action du Père Noël pouvant échouer.
     */
    @FunctionalInterface
    private interface SantaAction {

        /**
         * Exécute l'action.
         *
         * @throws VillageException si l'action échoue
         */
        void run() throws VillageException;
    }

    private void perform(SantaAction action) {
        try {
            action.run();
        } catch (VillageException e) {
            this.warn(e.getMessage());
        }
        this.refresh();
    }

    @Override
    public void onTurnCompleted(TurnReport report) {
        SwingUtilities.invokeLater(() -> {
            this.log("— Unité de temps n°" + report.turn() + " (" + report.time() + "), magie " + report.totalMagic() + " —");
            report.events().forEach(event -> this.log("  • " + event));
            this.refresh();
            if (report.status().isOver()) {
                this.nextTurnButton.setEnabled(false);
                JOptionPane.showMessageDialog(this, report.status().toString(), "Fin de la partie",
                        report.status() == GameStatus.WON ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
            }
        });
    }

    private void refresh() {
        Building selected = this.buildingList.getSelectedValue();
        this.buildingListModel.clear();
        this.village.getBuildings().forEach(this.buildingListModel::addElement);
        Building toSelect = selected != null ? selected
                : this.village.getHostingBuildings().stream().findFirst().orElse(this.buildingListModel.firstElement());
        this.buildingList.setSelectedValue(toSelect, true);
        this.refreshResidents();
        int magic = this.village.getTotalMagic();
        int lose = this.game.getEngine().getLoseThreshold();
        int win = this.game.getEngine().getWinThreshold();
        this.magicBar.setMinimum(lose);
        this.magicBar.setMaximum(win);
        this.magicBar.setValue(Math.max(lose, Math.min(win, magic)));
        // La barre change de couleur quand on se rapproche de la défaite.
        double ratio = (magic - lose) / (double) (win - lose);
        this.magicLabel.setForeground(ratio < 0.33 ? CHRISTMAS_RED : ratio < 0.6 ? WARNING_ORANGE : CHRISTMAS_GREEN);
        this.magicLabel.setText("Magie de Noël : " + magic + "   (défaite à " + lose + ", victoire à " + win + ")");
        this.summaryLabel.setText(String.format("%s  |  actions restantes : %d  |  unité de temps n°%d",
                this.village.describe(), this.game.getRemainingActions(), this.game.getEngine().getTurn()));
        this.clockLabel.setText(this.currentTime());
    }

    private void refreshResidents() {
        Building building = this.buildingList.getSelectedValue();
        this.residentTableModel.setResidents(building == null ? List.of() : List.copyOf(building.getResidents()));
    }

    private String currentTime() {
        return "Horloge : " + this.village.getClockTower().map(tower -> tower.tellTime()).orElse("?");
    }

    private Optional<Building> selectedBuilding() {
        Building building = this.buildingList.getSelectedValue();
        if (building == null) {
            this.warn("Sélectionnez d'abord un bâtiment.");
        }
        return Optional.ofNullable(building);
    }

    private Optional<Resident> selectedResident() {
        int row = this.residentTable.getSelectedRow();
        return row < 0 ? Optional.empty()
                : Optional.of(this.residentTableModel.getResidentAt(this.residentTable.convertRowIndexToModel(row)));
    }

    private void log(String line) {
        this.logArea.append(line + System.lineSeparator());
        this.logArea.setCaretPosition(this.logArea.getDocument().getLength());
    }

    private void warn(String message) {
        JOptionPane.showMessageDialog(this, message, "Action impossible", JOptionPane.WARNING_MESSAGE);
    }

    /**
     * Affiche le tutoriel « Comment jouer ? ».
     */
    public void showHelp() {
        this.showText("Comment jouer ?", this.game.howToPlay());
    }

    private void showText(String title, String text) {
        JTextArea area = new JTextArea(text, 22, 100);
        area.setEditable(false);
        area.setMargin(new java.awt.Insets(8, 10, 8, 10));
        area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        JOptionPane.showMessageDialog(this, new JScrollPane(area), title, JOptionPane.PLAIN_MESSAGE);
    }

    /**
     * Affichage d'un bâtiment dans une liste : nom, type, occupation et propreté.
     */
    private static final class BuildingRenderer extends DefaultListCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected,
                boolean focused) {
            super.getListCellRendererComponent(list, value, index, selected, focused);
            if (value instanceof Building building) {
                // Deux lignes : le nom, puis le type, l'occupation et la propreté en couleur.
                StringBuilder text = new StringBuilder("<html><b>").append(building.getName()).append("</b><br>")
                        .append(building.getKindName());
                if (building.canHostResidents()) {
                    text.append(" · ").append(building.getResidentCount()).append('/').append(building.getCapacity())
                            .append(" pers.");
                }
                if (building.requiresMaintenance()) {
                    Cleanliness cleanliness = building.getCleanliness();
                    String color = cleanliness == Cleanliness.BAD ? "#c62828"
                            : cleanliness == Cleanliness.CORRECT ? "#e67800" : "#2e7d32";
                    text.append(" · <font color='").append(color).append("'>● ")
                            .append(cleanliness.isDirty() ? "sale" : "propreté " + cleanliness).append("</font>");
                }
                this.setText(text.append("</html>").toString());
                this.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
            }
            return this;
        }
    }

    /**
     * Affichage d'une jauge (faim ou fatigue) : fond orange à 50, rouge à 80.
     */
    private static final class GaugeRenderer extends DefaultTableCellRenderer {

        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected, boolean focused,
                int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            this.setHorizontalAlignment(CENTER);
            if (!selected) {
                int gauge = value instanceof Integer number ? number : 0;
                this.setBackground(gauge >= 80 ? LIGHT_RED : gauge >= 50 ? LIGHT_ORANGE : table.getBackground());
            }
            return this;
        }
    }
}
