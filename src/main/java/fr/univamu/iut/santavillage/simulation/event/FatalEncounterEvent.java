package fr.univamu.iut.santavillage.simulation.event;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import fr.univamu.iut.santavillage.model.building.Building;
import fr.univamu.iut.santavillage.model.resident.Creature;
import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.resident.ResidentType;
import fr.univamu.iut.santavillage.model.village.Village;
import fr.univamu.iut.santavillage.util.RandomPicker;

/**
 * Génère aléatoirement des rencontres funèbres : dans un bâtiment où se
 * côtoient humanoïdes et créatures éveillées, un humanoïde peut être dévoré,
 * surtout s'il se repose ou, dans une moindre mesure, s'il est bruyant, et
 * en particulier par un lycanthrope. La magie de Noël des humanoïdes témoins
 * baisse alors drastiquement.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim
 */
public class FatalEncounterEvent implements SimulationEvent {

    /**
     * Probabilité de base, par humanoïde et par créature, pondérée par la dangerosité de l'espèce.
     */
    public static final double BASE_PROBABILITY = 0.02;
    /**
     * Multiplicateur si l'humanoïde se repose.
     */
    public static final double RESTING_FACTOR = 3.0;
    /**
     * Multiplicateur si l'humanoïde est bruyant.
     */
    public static final double NOISY_FACTOR = 1.5;

    /**
     * Dangerosité de chaque espèce de créature (les lycanthropes sont de loin les plus dangereux).
     */
    private static final Map<ResidentType, Double> DANGER = new EnumMap<>(Map.of(
            ResidentType.WEREWOLF, 1.0,
            ResidentType.NORTHERN_SPIRIT, 0.2,
            ResidentType.REINDEER, 0.05,
            ResidentType.LIVING_SNOWMAN, 0.05));
    /**
     * Magie de Noël perdue par chaque témoin.
     */
    public static final int WITNESS_MAGIC_LOSS = 20;

    @Override
    public List<String> apply(Village village, EventContext context) {
        List<String> log = new ArrayList<>();
        for (Building building : village.getHostingBuildings()) {
            List<Resident> present = List.copyOf(building.getResidents());
            for (Resident prey : present) {
                if (!prey.isHumanoid() || !prey.isAlive()) {
                    continue;
                }
                for (Resident predator : present) {
                    if (predator instanceof Creature creature && creature.isAlive() && !creature.isResting()
                            && RandomPicker.chance(probability(prey, creature), context.random())) {
                        devour(building, prey, creature, log);
                        break;
                    }
                }
            }
        }
        return log;
    }

    /**
     * Probabilité qu'une créature dévore un humanoïde.
     *
     * @param prey     humanoïde
     * @param predator créature
     * @return la probabilité
     */
    public static double probability(Resident prey, Creature predator) {
        double probability = BASE_PROBABILITY;
        if (prey.isResting()) {
            probability *= RESTING_FACTOR;
        } else if (prey.isNoisy()) {
            probability *= NOISY_FACTOR;
        }
        return probability * DANGER.getOrDefault(ResidentType.of(predator), 0.0);
    }

    private static void devour(Building building, Resident prey, Creature predator, List<String> log) {
        prey.die();
        building.remove(prey);
        log.add("Rencontre funèbre dans " + building.getName() + " : " + prey + " a été dévoré par " + predator + " !");
        for (Resident witness : building.getResidents()) {
            // Seuls ceux qui sont réveillés assistent à la scène.
            if (witness.isHumanoid() && !witness.isResting()) {
                witness.decreaseMagic(WITNESS_MAGIC_LOSS);
            }
        }
    }
}
