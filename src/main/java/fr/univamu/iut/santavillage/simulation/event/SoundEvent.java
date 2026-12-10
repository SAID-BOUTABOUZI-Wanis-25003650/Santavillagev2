package fr.univamu.iut.santavillage.simulation.event;

import java.util.ArrayList;
import java.util.List;

import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.village.Village;
import fr.univamu.iut.santavillage.util.RandomPicker;

/**
 * Génère aléatoirement l'émission de sons par certains personnages (qui
 * deviennent bruyants et donc plus exposés aux rencontres funèbres).
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public class SoundEvent implements SimulationEvent {

    /**
     * Probabilité qu'un personnage émette un son.
     */
    public static final double PROBABILITY = 0.1;
    /**
     * Nombre maximal de sons consignés dans le journal.
     */
    public static final int MAX_LOGGED = 3;

    @Override
    public List<String> apply(Village village, EventContext context) {
        List<String> log = new ArrayList<>();
        for (Resident resident : village.getAllResidents()) {
            if (!resident.isResting() && RandomPicker.chance(PROBABILITY, context.random())) {
                String sound = resident.makeSound();
                if (log.size() < MAX_LOGGED) {
                    log.add(sound);
                }
            }
        }
        return log;
    }
}
