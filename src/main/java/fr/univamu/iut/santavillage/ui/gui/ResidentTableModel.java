package fr.univamu.iut.santavillage.ui.gui;

import java.util.ArrayList;
import java.util.List;

import javax.swing.table.AbstractTableModel;

import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.resident.Werewolf;

/**
 * Modèle de tableau affichant les personnages d'un bâtiment (adaptateur
 * entre le modèle métier et le composant Swing JTable).
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public class ResidentTableModel extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private static final String[] COLUMNS = {
        "N°", "Nom", "Espèce", "Sexe", "Âge", "Faim", "Fatigue", "Magie", "Activité"
    };

    private final transient List<Resident> residents = new ArrayList<>();

    /**
     * Remplace les personnages affichés.
     *
     * @param newResidents personnages à afficher
     */
    public void setResidents(List<? extends Resident> newResidents) {
        this.residents.clear();
        this.residents.addAll(newResidents);
        this.fireTableDataChanged();
    }

    /**
     * @param row ligne du tableau
     * @return le personnage affiché sur cette ligne
     */
    public Resident getResidentAt(int row) {
        return this.residents.get(row);
    }

    /**
     * Espèce affichée ; pour un lycanthrope on ajoute son rang ou « solitaire ».
     *
     * @param resident le personnage
     * @return le texte de la colonne Espèce
     */
    private String speciesOf(Resident resident) {
        if (resident instanceof Werewolf werewolf) {
            return "loup " + (werewolf.isSolitary() ? "solitaire" : "rang " + werewolf.getRank().getLetter());
        }
        return resident.getSpeciesName();
    }

    @Override
    public int getRowCount() {
        return this.residents.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Class<?> getColumnClass(int column) {
        return switch (column) {
            case 0, 4, 5, 6, 7 -> Integer.class;
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int row, int column) {
        Resident resident = this.residents.get(row);
        return switch (column) {
            case 0 -> resident.getId();
            case 1 -> resident.getName();
            case 2 -> this.speciesOf(resident);
            case 3 -> resident.getSex().toString();
            case 4 -> resident.getAge();
            case 5 -> resident.getHunger();
            case 6 -> resident.getFatigue();
            case 7 -> resident.getChristmasMagic();
            case 8 -> resident.getActivity().toString();
            default -> throw new IndexOutOfBoundsException("Colonne inconnue : " + column);
        };
    }
}
