package fr.univamu.iut.santavillage.util.sort;

import java.util.Comparator;
import java.util.List;

/**
 * Algorithme de tri interchangeable (modèle de conception <em>Stratégie</em>).
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim
 */
public interface SortAlgorithm {

    /**
     * Trie une liste en place selon un comparateur.
     *
     * @param <T>        type des éléments
     * @param list       liste à trier (modifiable)
     * @param comparator ordre à respecter
     */
    <T> void sort(List<T> list, Comparator<? super T> comparator);

    /**
     * @return le nom de l'algorithme
     */
    String getName();
}
