package fr.univamu.iut.santavillage.model.building;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import fr.univamu.iut.santavillage.exception.OutOfStockException;
import fr.univamu.iut.santavillage.model.food.Food;

/**
 * Réserve : bâtiment ne pouvant accueillir aucun personnage, stockant
 * différentes sortes de nourriture en quantités limitées et ne nécessitant
 * pas d'entretien. Les méthodes sont synchronisées car plusieurs confiseries
 * peuvent y puiser en parallèle.
 *
 * @author Tasnim
 */
public class Storehouse extends NonHostingBuilding {

    private final int maxQuantityPerFood;
    private final EnumMap<Food, Integer> stock;

    /**
     * Construit une réserve vide.
     *
     * @param name               nom
     * @param area               superficie en m²
     * @param maxQuantityPerFood quantité maximale stockable pour chaque sorte de nourriture
     */
    public Storehouse(String name, double area, int maxQuantityPerFood) {
        super(name, area);
        if (maxQuantityPerFood <= 0) {
            throw new IllegalArgumentException("La quantité maximale doit être strictement positive.");
        }
        this.maxQuantityPerFood = maxQuantityPerFood;
        this.stock = new EnumMap<>(Food.class);
        for (Food food : Food.values()) {
            stock.put(food, 0);
        }
    }

    @Override
    public String getKindName() {
        return "réserve";
    }

    @Override
    public boolean requiresMaintenance() {
        return false;
    }

    /**
     * Stocke une quantité de nourriture, dans la limite de la quantité maximale.
     *
     * @param food     nourriture
     * @param quantity quantité proposée (positive ou nulle)
     * @return la quantité réellement stockée
     */
    public synchronized int store(Food food, int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("La quantité doit être positive ou nulle.");
        }
        int current = stock.get(food);
        int stored = Math.min(quantity, maxQuantityPerFood - current);
        stock.put(food, current + stored);
        return stored;
    }

    /**
     * Retire une unité de nourriture de la réserve.
     *
     * @param food nourriture demandée
     * @throws OutOfStockException si la nourriture est épuisée
     */
    public synchronized void take(Food food) throws OutOfStockException {
        int current = stock.get(food);
        if (current == 0) {
            throw new OutOfStockException("Plus de " + food + " dans " + getName() + ".");
        }
        stock.put(food, current - 1);
    }

    /**
     * Retire l'unité de nourriture disponible la plus nutritive.
     *
     * @return la nourriture retirée
     * @throws OutOfStockException si la réserve est vide
     */
    public synchronized Food takeMostNourishing() throws OutOfStockException {
        Optional<Food> best = stock.entrySet().stream()
                .filter(entry -> entry.getValue() > 0)
                .map(Map.Entry::getKey)
                .max(Comparator.comparingInt(Food::getNutritionalValue));
        Food food = best.orElseThrow(() -> new OutOfStockException(getName() + " est vide."));
        take(food);
        return food;
    }

    /**
     * @param food nourriture
     * @return la quantité disponible
     */
    public synchronized int getQuantity(Food food) {
        return stock.get(food);
    }

    /**
     * @return la quantité totale de nourriture stockée
     */
    public synchronized int getTotalQuantity() {
        return stock.values().stream().mapToInt(Integer::intValue).sum();
    }

    /**
     * @return la quantité maximale stockable pour chaque sorte de nourriture
     */
    public int getMaxQuantityPerFood() {
        return maxQuantityPerFood;
    }

    /**
     * @return une copie de l'état du stock
     */
    public synchronized Map<Food, Integer> getStock() {
        return new EnumMap<>(stock);
    }

    @Override
    public synchronized String describe() {
        StringBuilder text = new StringBuilder(super.describe());
        text.append("  stock :");
        stock.forEach((food, quantity) -> text.append(' ').append(food).append('=').append(quantity));
        return text.append(System.lineSeparator()).toString();
    }
}
