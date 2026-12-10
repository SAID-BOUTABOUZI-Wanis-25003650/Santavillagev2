package fr.univamu.iut.santavillage.simulation.event;

import java.util.ArrayList;
import java.util.List;

import fr.univamu.iut.santavillage.model.building.Building;
import fr.univamu.iut.santavillage.model.village.Village;
import fr.univamu.iut.santavillage.util.RandomPicker;

/**
 * Modifie aléatoirement l'état de propreté de certains bâtiments : plus un
 * bâtiment est fréquenté, plus il risque de se salir.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public class DirtinessEvent implements SimulationEvent {

    /**
     * Probabilité de base qu'un bâtiment se salisse.
     */
    public static final double BASE_PROBABILITY = 0.08;
    /**
     * Probabilité supplémentaire par personnage présent.
     */
    public static final double PER_RESIDENT_PROBABILITY = 0.03;

    @Override
    public List<String> apply(Village village, EventContext context) {
        List<String> log = new ArrayList<>();
        for (Building building : village.getBuildings()) {
            double probability = BASE_PROBABILITY + PER_RESIDENT_PROBABILITY * building.getResidentCount();
            if (building.requiresMaintenance() && RandomPicker.chance(probability, context.random())) {
                boolean wasDirty = building.getCleanliness().isDirty();
                building.getDirty();
                if (!wasDirty && building.getCleanliness().isDirty()) {
                    log.add(building.getName() + " est devenu sale.");
                }
            }
        }
        return log;
    }
}
