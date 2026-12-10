package fr.univamu.iut.santavillage.simulation.event;

import java.util.ArrayList;
import java.util.List;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;
import fr.univamu.iut.santavillage.model.building.Building;
import fr.univamu.iut.santavillage.model.resident.Elf;
import fr.univamu.iut.santavillage.model.resident.Prank;
import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.village.Village;
import fr.univamu.iut.santavillage.util.RandomPicker;

/**
 * Transforme aléatoirement des lutins en lutins farceurs ; chaque lutin
 * farceur fait une farce dans son bâtiment. Les farces font légèrement
 * augmenter la magie des humanoïdes qui ne travaillent pas et légèrement
 * baisser celle des créatures.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public class PrankEvent implements SimulationEvent {

    /**
     * Probabilité qu'un lutin devienne farceur.
     */
    public static final double PRANKSTER_PROBABILITY = 0.06;
    /**
     * Durée de l'humeur farceuse.
     */
    public static final int PRANKSTER_DURATION = 3;
    /**
     * Effet d'une farce sur la magie de Noël.
     */
    public static final int PRANK_EFFECT = 2;

    @Override
    public List<String> apply(Village village, EventContext context) {
        List<String> log = new ArrayList<>();
        for (Building building : village.getHostingBuildings()) {
            for (Resident resident : List.copyOf(building.getResidents())) {
                if (!(resident instanceof Elf elf)) {
                    continue;
                }
                if (!elf.isPrankster() && RandomPicker.chance(PRANKSTER_PROBABILITY, context.random())) {
                    elf.becomePrankster(PRANKSTER_DURATION);
                    log.add(elf.getName() + " se transforme en lutin farceur !");
                }
                if (elf.isPrankster()) {
                    try {
                        Prank prank = elf.playPrank(context.random());
                        applyPrank(building, elf);
                        log.add(elf.getName() + " fait une farce dans " + building.getName() + " : " + prank + ".");
                    } catch (ActionNotAllowedException e) {
                        // Le lutin se repose : pas de farce.
                    }
                }
            }
        }
        return log;
    }

    private static void applyPrank(Building building, Elf prankster) {
        for (Resident witness : building.getResidents()) {
            // Un personnage qui dort ne voit pas la farce.
            if (witness == prankster || witness.isResting()) {
                continue;
            }
            if (witness.isHumanoid()) {
                if (!witness.isWorking()) {
                    witness.increaseMagic(PRANK_EFFECT);
                }
            } else {
                witness.decreaseMagic(PRANK_EFFECT);
            }
        }
    }
}
