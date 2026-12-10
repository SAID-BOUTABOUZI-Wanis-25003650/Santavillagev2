package fr.univamu.iut.santavillage.simulation;

import java.util.List;

/**
 * Compte rendu d'une unité de temps de la simulation.
 *
 * @param turn       numéro de l'unité de temps
 * @param time       heure affichée par la tour de l'horloge
 * @param events     faits marquants survenus
 * @param totalMagic magie de Noël totale du village à la fin de l'unité de temps
 * @param status     état de la partie
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public record TurnReport(int turn, String time, List<String> events, int totalMagic, GameStatus status) {

    /**
     * Copie défensive de la liste d'événements.
     *
     * @param turn       numéro de l'unité de temps
     * @param time       heure
     * @param events     faits marquants
     * @param totalMagic magie totale
     * @param status     état de la partie
     */
    public TurnReport {
        events = List.copyOf(events);
    }
}
