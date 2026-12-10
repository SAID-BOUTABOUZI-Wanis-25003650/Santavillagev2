package fr.univamu.iut.santavillage.ui.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

import fr.univamu.iut.santavillage.model.resident.Elf;
import fr.univamu.iut.santavillage.model.resident.Reindeer;
import fr.univamu.iut.santavillage.model.resident.Sex;
import fr.univamu.iut.santavillage.model.resident.Werewolf;

class ResidentTableModelTest {

    @Test
    void exposesResidentsAsRows() {
        ResidentTableModel model = new ResidentTableModel();
        Elf elf = new Elf("Bushy", Sex.MALE, 200);
        Reindeer reindeer = new Reindeer("Comète", Sex.MALE, 4);
        model.setResidents(List.of(elf, reindeer));
        assertEquals(2, model.getRowCount());
        assertEquals(9, model.getColumnCount());
        assertEquals("Nom", model.getColumnName(1));
        assertEquals(Integer.class, model.getColumnClass(7));
        assertEquals(String.class, model.getColumnClass(1));
        assertEquals(elf.getId(), model.getValueAt(0, 0));
        assertEquals("Bushy", model.getValueAt(0, 1));
        assertEquals("lutin", model.getValueAt(0, 2));
        assertEquals("masculin", model.getValueAt(0, 3));
        assertEquals(200, model.getValueAt(0, 4));
        assertEquals(0, model.getValueAt(0, 5));
        assertEquals(0, model.getValueAt(0, 6));
        assertEquals(50, model.getValueAt(0, 7));
        assertEquals("inactif", model.getValueAt(0, 8));
        assertSame(reindeer, model.getResidentAt(1));
        assertThrows(IndexOutOfBoundsException.class, () -> model.getValueAt(0, 9));
        model.setResidents(List.of(new Werewolf("Nyx", Sex.FEMALE, 4)));
        assertEquals("loup solitaire", model.getValueAt(0, 2));
        model.setResidents(List.of());
        assertEquals(0, model.getRowCount());
    }
}
