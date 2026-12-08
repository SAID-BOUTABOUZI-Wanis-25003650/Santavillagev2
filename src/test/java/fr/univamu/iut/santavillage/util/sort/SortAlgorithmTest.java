package fr.univamu.iut.santavillage.util.sort;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

class SortAlgorithmTest {

    static Stream<SortAlgorithm> algorithms() {
        return Stream.of(new MergeSort(), new QuickSort());
    }

    @ParameterizedTest
    @MethodSource("algorithms")
    void sortsRandomLists(SortAlgorithm algorithm) {
        Random random = new Random(3);
        for (int size = 0; size < 60; size++) {
            List<Integer> list = new ArrayList<>();
            for (int index = 0; index < size; index++) {
                list.add(random.nextInt(20));
            }
            List<Integer> expected = new ArrayList<>(list);
            expected.sort(Comparator.naturalOrder());
            algorithm.sort(list, Comparator.naturalOrder());
            assertEquals(expected, list, algorithm.getName());
        }
    }

    @ParameterizedTest
    @MethodSource("algorithms")
    void sortsLinkedListsInReverseOrder(SortAlgorithm algorithm) {
        List<String> list = new LinkedList<>(List.of("b", "d", "a", "c"));
        algorithm.sort(list, Comparator.reverseOrder());
        assertEquals(List.of("d", "c", "b", "a"), list);
    }

    @Test
    void mergeSortIsStable() {
        List<String> words = new ArrayList<>(List.of("bb", "a", "cc", "d", "ee", "f"));
        new MergeSort().sort(words, Comparator.comparingInt(String::length));
        assertEquals(List.of("a", "d", "f", "bb", "cc", "ee"), words);
    }

    @Test
    void namesAreDefined() {
        assertEquals("tri fusion", new MergeSort().getName());
        assertEquals("tri rapide", new QuickSort().getName());
    }
}
