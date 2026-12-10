package fr.univamu.iut.santavillage.util.sort;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.ListIterator;

/**
 * Tri fusion : stable, complexité O(n log n) en temps dans tous les cas et
 * O(n) en mémoire. C'est l'algorithme utilisé par défaut pour classer les
 * personnages et les lycanthropes.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public final class MergeSort implements SortAlgorithm {

    @Override
    public <T> void sort(List<T> list, Comparator<? super T> comparator) {
        if (list.size() < 2) {
            return;
        }
        List<T> sorted = mergeSort(new ArrayList<>(list), comparator);
        ListIterator<T> iterator = list.listIterator();
        for (T element : sorted) {
            iterator.next();
            iterator.set(element);
        }
    }

    private static <T> List<T> mergeSort(List<T> list, Comparator<? super T> comparator) {
        if (list.size() < 2) {
            return list;
        }
        int middle = list.size() / 2;
        List<T> left = mergeSort(new ArrayList<>(list.subList(0, middle)), comparator);
        List<T> right = mergeSort(new ArrayList<>(list.subList(middle, list.size())), comparator);
        return merge(left, right, comparator);
    }

    private static <T> List<T> merge(List<T> left, List<T> right, Comparator<? super T> comparator) {
        List<T> merged = new ArrayList<>(left.size() + right.size());
        int leftIndex = 0;
        int rightIndex = 0;
        while (leftIndex < left.size() && rightIndex < right.size()) {
            // "<= 0" garantit la stabilité : à égalité, l'élément de gauche passe en premier.
            if (comparator.compare(left.get(leftIndex), right.get(rightIndex)) <= 0) {
                merged.add(left.get(leftIndex++));
            } else {
                merged.add(right.get(rightIndex++));
            }
        }
        merged.addAll(left.subList(leftIndex, left.size()));
        merged.addAll(right.subList(rightIndex, right.size()));
        return merged;
    }

    @Override
    public String getName() {
        return "tri fusion";
    }
}
