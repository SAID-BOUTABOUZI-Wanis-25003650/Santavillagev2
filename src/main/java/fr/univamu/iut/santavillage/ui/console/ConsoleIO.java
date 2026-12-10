package fr.univamu.iut.santavillage.ui.console;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/**
 * Entrées / sorties de la console, avec des saisies robustes : une saisie
 * invalide est redemandée, et la fin de l'entrée standard est signalée par
 * un résultat vide.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public class ConsoleIO {

    private final BufferedReader in;
    private final PrintStream out;

    /**
     * Construit les entrées / sorties.
     *
     * @param in  flux d'entrée
     * @param out flux de sortie
     */
    public ConsoleIO(BufferedReader in, PrintStream out) {
        this.in = Objects.requireNonNull(in);
        this.out = Objects.requireNonNull(out);
    }

    /**
     * Affiche une ligne.
     *
     * @param text texte à afficher
     */
    public void println(String text) {
        this.out.println(text);
    }

    /**
     * Affiche un texte sans retour à la ligne.
     *
     * @param text texte à afficher
     */
    public void print(String text) {
        this.out.print(text);
        this.out.flush();
    }

    /**
     * Lit une ligne.
     *
     * @param prompt invite affichée
     * @return la ligne saisie (sans espaces superflus), ou rien en fin d'entrée
     */
    public Optional<String> readLine(String prompt) {
        this.print(prompt);
        try {
            String line = this.in.readLine();
            return line == null ? Optional.empty() : Optional.of(line.strip());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Lit un entier compris entre deux bornes, en redemandant tant que la
     * saisie est invalide.
     *
     * @param prompt invite affichée
     * @param min    valeur minimale
     * @param max    valeur maximale
     * @return l'entier saisi, ou rien en fin d'entrée
     */
    public Optional<Integer> readInt(String prompt, int min, int max) {
        while (true) {
            Optional<String> line = this.readLine(prompt);
            if (line.isEmpty()) {
                return Optional.empty();
            }
            try {
                int value = Integer.parseInt(line.get());
                if (value >= min && value <= max) {
                    return Optional.of(value);
                }
            } catch (NumberFormatException e) {
                // Saisie non numérique : on redemande.
            }
            this.println("  Saisie invalide : entrez un nombre entre " + min + " et " + max + ".");
        }
    }

    /**
     * Fait choisir un élément dans une liste numérotée à partir de 1 (0 pour annuler).
     *
     * @param <T>     type des éléments
     * @param title   titre de la liste
     * @param items   éléments proposés
     * @param display représentation d'un élément
     * @return l'élément choisi, ou rien si l'utilisateur annule
     */
    public <T> Optional<T> choose(String title, List<T> items, Function<? super T, String> display) {
        if (items.isEmpty()) {
            this.println("  (aucun choix possible)");
            return Optional.empty();
        }
        this.println(title);
        for (int index = 0; index < items.size(); index++) {
            this.println(String.format("  %2d. %s", index + 1, display.apply(items.get(index))));
        }
        this.println("   0. Annuler");
        return this.readInt("Votre choix : ", 0, items.size())
                .filter(choice -> choice > 0)
                .map(choice -> items.get(choice - 1));
    }
}
