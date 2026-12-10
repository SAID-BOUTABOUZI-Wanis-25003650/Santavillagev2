package fr.univamu.iut.santavillage.simulation.event;

import java.util.ArrayList;
import java.util.List;

import fr.univamu.iut.santavillage.model.building.Storehouse;
import fr.univamu.iut.santavillage.model.food.Food;
import fr.univamu.iut.santavillage.model.village.Village;
import fr.univamu.iut.santavillage.util.RandomPicker;

/**
 * Augmente aléatoirement les quantités de certaines nourritures dans
 * certaines réserves.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public class RestockEvent implements SimulationEvent {

    /**
     * Probabilité qu'une réserve soit réapprovisionnée.
     */
    public static final double PROBABILITY = 0.8;
    /**
     * Quantité maximale livrée par sorte de nourriture.
     */
    public static final int MAX_DELIVERY = 8;

    @Override
    public List<String> apply(Village village, EventContext context) {
        List<String> log = new ArrayList<>();
        Food[] foods = Food.values();
        for (Storehouse storehouse : village.getStorehouses()) {
            if (!RandomPicker.chance(PROBABILITY, context.random())) {
                continue;
            }
            int deliveries = 1 + context.random().nextInt(3);
            for (int index = 0; index < deliveries; index++) {
                Food food = foods[context.random().nextInt(foods.length)];
                int stored = storehouse.store(food, 1 + context.random().nextInt(MAX_DELIVERY));
                if (stored > 0) {
                    log.add("Livraison de " + stored + " " + food + " à " + storehouse.getName() + ".");
                }
            }
        }
        return log;
    }
}
