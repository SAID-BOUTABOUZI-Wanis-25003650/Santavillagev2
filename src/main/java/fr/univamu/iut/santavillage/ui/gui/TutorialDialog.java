package fr.univamu.iut.santavillage.ui.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import fr.univamu.iut.santavillage.simulation.TutorialPage;

/**
 * Fenêtre du tutoriel, une page à la fois avec Précédent / Suivant.
 *
 * @author DAMEZ Jean
 * @author Tasnim Sebri
 * @author Wanis Said Boutabouzi
 */
public class TutorialDialog extends JDialog {

    private static final long serialVersionUID = 1L;

    private final transient List<TutorialPage> pages;
    private final JLabel titleLabel = new JLabel();
    private final JLabel pageLabel = new JLabel();
    private final JTextArea textArea = new JTextArea(24, 86);
    private final JButton previousButton = new JButton("◀ Précédent");
    private final JButton nextButton = new JButton("Suivant ▶");
    private int current;

    /**
     * Crée la fenêtre du tutoriel.
     *
     * @param owner la fenêtre principale
     * @param pages les pages du jeu (une page sur les couleurs de l'écran est ajoutée à la fin)
     */
    public TutorialDialog(JFrame owner, List<TutorialPage> pages) {
        super(owner, "Comment jouer ?", true);
        this.pages = new ArrayList<>(pages);
        this.pages.add(colorsPage());

        this.titleLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 22));
        this.titleLabel.setForeground(new Color(178, 34, 34));
        this.pageLabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(10, 14, 6, 14));
        header.add(this.titleLabel, BorderLayout.WEST);
        header.add(this.pageLabel, BorderLayout.EAST);

        this.textArea.setEditable(false);
        this.textArea.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        this.textArea.setMargin(new Insets(10, 14, 10, 14));

        JButton closeButton = new JButton("Fermer");
        this.previousButton.addActionListener(event -> this.show(this.current - 1));
        this.nextButton.addActionListener(event -> this.show(this.current + 1));
        closeButton.addActionListener(event -> this.dispose());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        buttons.add(this.previousButton);
        buttons.add(this.nextButton);
        buttons.add(closeButton);

        this.setLayout(new BorderLayout());
        this.add(header, BorderLayout.NORTH);
        this.add(new JScrollPane(this.textArea), BorderLayout.CENTER);
        this.add(buttons, BorderLayout.SOUTH);
        this.show(0);
        this.pack();
        this.setLocationRelativeTo(owner);
    }

    /**
     * Affiche une page.
     *
     * @param index numéro de la page (à partir de 0)
     */
    private void show(int index) {
        this.current = Math.max(0, Math.min(index, this.pages.size() - 1));
        TutorialPage page = this.pages.get(this.current);
        this.titleLabel.setText(page.title());
        this.pageLabel.setText("Page " + (this.current + 1) + " / " + this.pages.size());
        this.textArea.setText(page.text());
        this.textArea.setCaretPosition(0);
        this.previousButton.setEnabled(this.current > 0);
        this.nextButton.setEnabled(this.current < this.pages.size() - 1);
    }

    /**
     * @return le numéro de la page affichée (à partir de 0)
     */
    public int getCurrentPage() {
        return this.current;
    }

    /**
     * @return le nombre de pages
     */
    public int getPageCount() {
        return this.pages.size();
    }

    /**
     * Page propre à l'interface graphique : la signification des couleurs.
     *
     * @return la page des couleurs
     */
    private static TutorialPage colorsPage() {
        return new TutorialPage("Les couleurs de l'écran", """
                Magie de Noël (en haut) : verte = ça va, orange = attention,
                                          rouge = proche de la défaite.
                Actions restantes       : bleu, rouge quand il n'en reste plus.

                Bâtiments (à gauche)    : ● vert = propre, ● orange = correct,
                                          ● rouge = sale (à vider puis entretenir).

                Tableau des personnages :
                  Espèce        : bleu = humanoïde, marron = créature,
                                  rouge = loup (avec son rang α, β... ou « solitaire »)
                  Faim, fatigue : case orange à 50, rouge à 80 (perte de magie)
                  Magie         : vert = 50 ou plus, orange = moyen, rouge = faible
                  Activité      : gris = inactif, bleu = se repose, vert = travaille / s'amuse

                Journal du village (en bas) :
                  rouge = drame (dévoré, fondu...), orange = saleté, violet = farce,
                  marron = loups, vert = tes actions et les livraisons.

                Passe la souris sur un bouton pour savoir à quoi il sert.""");
    }
}
