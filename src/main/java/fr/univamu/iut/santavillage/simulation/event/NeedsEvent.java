package fr.univamu.iut.santavillage.simulation.event;

import java.util.List;

import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.village.Village;
import fr.univamu.iut.santavillage.util.RandomPicker;

/**
 * Modifie aléatoirement l'état de certains personnages : les affame ou les fatigue.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public class NeedsEvent implements SimulationEvent {

    /**
     * Probabilité qu'un personnage soit affecté.
     */
    public static final double PROBABILITY = 0.25;
    /**
     * Intensité maximale d'un effet.
     */
    public static final int MAX_AMOUNT = 12;

    @Override
    public List<String> apply(Village village, EventContext context) {
        for (Resident resident : village.getAllResidents()) {
            if (!RandomPicker.chance(PROBABILITY, context.random())) {
                continue;
            }
            int amount = 1 + context.random().nextInt(MAX_AMOUNT);
            if (context.random().nextBoolean()) {
                resident.starve(amount);
            } else {
                resident.tire(amount);
            }
        }
        return List.of();
    }
}
