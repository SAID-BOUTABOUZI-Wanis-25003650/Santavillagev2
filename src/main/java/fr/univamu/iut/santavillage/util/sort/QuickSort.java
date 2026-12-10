package fr.univamu.iut.santavillage.util.sort;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Tri rapide en place (partition de Lomuto avec pivot médian) : complexité
 * moyenne O(n log n), O(n²) dans le pire cas, mémoire O(log n). Non stable.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public final class QuickSort implements SortAlgorithm {

    @Override
    public <T> void sort(List<T> list, Comparator<? super T> comparator) {
        quickSort(list, 0, list.size() - 1, comparator);
    }

    private static <T> void quickSort(List<T> list, int low, int high, Comparator<? super T> comparator) {
        int from = low;
        int to = high;
        // Récursion sur la plus petite partie et boucle sur la plus grande : pile en O(log n).
        while (from < to) {
            int pivotIndex = partition(list, from, to, comparator);
            if (pivotIndex - from < to - pivotIndex) {
                quickSort(list, from, pivotIndex - 1, comparator);
                from = pivotIndex + 1;
            } else {
                quickSort(list, pivotIndex + 1, to, comparator);
                to = pivotIndex - 1;
            }
        }
    }

    private static <T> int partition(List<T> list, int low, int high, Comparator<? super T> comparator) {
        Collections.swap(list, low + (high - low) / 2, high);
        T pivot = list.get(high);
        int store = low;
        for (int index = low; index < high; index++) {
            if (comparator.compare(list.get(index), pivot) < 0) {
                Collections.swap(list, index, store++);
            }
        }
        Collections.swap(list, store, high);
        return store;
    }

    @Override
    public String getName() {
        return "tri rapide";
    }
}
