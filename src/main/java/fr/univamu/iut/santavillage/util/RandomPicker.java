package fr.univamu.iut.santavillage.util;

import java.util.List;
import java.util.Optional;
import java.util.random.RandomGenerator;

/**
 * Outils de tirage aléatoire génériques.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim
 */
public final class RandomPicker {

    private RandomPicker() {
        // Classe utilitaire : pas d'instanciation.
    }

    /**
     * Tire un élément au hasard dans une liste.
     *
     * @param <T>    type des éléments
     * @param list   liste dans laquelle tirer
     * @param random générateur aléatoire
     * @return un élément, ou rien si la liste est vide
     */
    public static <T> Optional<T> pick(List<? extends T> list, RandomGenerator random) {
        if (list.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(list.get(random.nextInt(list.size())));
    }

    /**
     * Effectue un tirage de Bernoulli.
     *
     * @param probability probabilité de succès entre 0 et 1
     * @param random      générateur aléatoire
     * @return {@code true} avec la probabilité donnée
     */
    public static boolean chance(double probability, RandomGenerator random) {
        return random.nextDouble() < probability;
    }
}
