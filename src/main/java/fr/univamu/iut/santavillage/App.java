package fr.univamu.iut.santavillage;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;

import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.simulation.Difficulty;
import fr.univamu.iut.santavillage.simulation.SantaVillageGame;
import fr.univamu.iut.santavillage.ui.console.ConsoleIO;
import fr.univamu.iut.santavillage.ui.console.ConsoleUI;
import fr.univamu.iut.santavillage.ui.gui.GuiLauncher;

/**
 * Point d'entrée de l'application « Village du Père Noël ».
 *
 * <p>Options de la ligne de commande :</p>
 * <ul>
 *   <li>{@code --gui} : interface graphique Swing (console par défaut) ;</li>
 *   <li>{@code --difficulty=easy|normal|hard} : difficulté (demandée sinon) ;</li>
 *   <li>{@code --seed=N} : graine aléatoire, pour rejouer une partie à l'identique.</li>
 * </ul>
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim
 * @version 1.0.0
 */
public final class App {

    /**
     * Nom affiché de l'application.
     */
    public static final String APPLICATION_NAME = "Village du Père Noël";

    private App() {
        // Classe utilitaire : pas d'instanciation.
    }

    /**
     * Options de lancement.
     *
     * @param gui        {@code true} pour l'interface graphique
     * @param difficulty difficulté choisie, si elle est fournie
     * @param seed       graine aléatoire
     */
    record Options(boolean gui, Optional<Difficulty> difficulty, long seed) {

        /**
         * Analyse les arguments de la ligne de commande.
         *
         * @param args arguments
         * @return les options
         * @throws IllegalArgumentException si un argument est invalide
         */
        static Options parse(String[] args) {
            boolean gui = false;
            Optional<Difficulty> difficulty = Optional.empty();
            long seed = System.nanoTime();
            for (String arg : args) {
                if (arg.equals("--gui")) {
                    gui = true;
                } else if (arg.startsWith("--difficulty=")) {
                    String value = arg.substring("--difficulty=".length()).toUpperCase();
                    difficulty = Optional.of(Arrays.stream(Difficulty.values())
                            .filter(level -> level.name().equals(value)).findFirst()
                            .orElseThrow(() -> new IllegalArgumentException("Difficulté inconnue : " + value)));
                } else if (arg.startsWith("--seed=")) {
                    seed = Long.parseLong(arg.substring("--seed=".length()));
                } else {
                    throw new IllegalArgumentException("Option inconnue : " + arg);
                }
            }
            return new Options(gui, difficulty, seed);
        }
    }

    /**
     * Lance l'application (console ou interface graphique).
     *
     * @param args arguments de la ligne de commande
     */
    public static void main(String[] args) {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        Options options;
        try {
            options = Options.parse(args);
        } catch (IllegalArgumentException e) {
            out.println(e.getMessage());
            out.println("Usage : java -jar pere-noel.jar [--gui] [--difficulty=easy|normal|hard] [--seed=N]");
            return;
        }
        if (options.gui()) {
            GuiLauncher.launch(options.difficulty(), options.seed());
            return;
        }
        ConsoleIO io = new ConsoleIO(new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)), out);
        Optional<Difficulty> difficulty = options.difficulty()
                .or(() -> io.choose("Choisissez la difficulté :", Arrays.asList(Difficulty.values()), Difficulty::toString));
        if (difficulty.isEmpty()) {
            return;
        }
        try (SantaVillageGame game = SantaVillageGame.newDefaultGame(difficulty.get(), options.seed())) {
            game.startClock();
            new ConsoleUI(game, io).run();
        } catch (VillageException e) {
            out.println("Impossible de créer le village : " + e.getMessage());
        }
    }
}
