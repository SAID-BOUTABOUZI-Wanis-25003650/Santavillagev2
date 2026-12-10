package fr.univamu.iut.santavillage.model.building;

import java.util.List;
import java.util.Objects;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;
import fr.univamu.iut.santavillage.exception.OutOfStockException;
import fr.univamu.iut.santavillage.model.food.Food;
import fr.univamu.iut.santavillage.model.resident.Resident;

/**
 * Confiserie : elle permet à tous les personnages de se restaurer, en
 * puisant dans la réserve qui l'approvisionne.
 *
 * @author Tasnim Sebri
 */
public class Confectionery extends ResidentBuilding<Resident> {

    /**
     * Faim à partir de laquelle un personnage se restaure.
     */
    public static final int EATING_THRESHOLD = 20;

    private final Storehouse supplier;

    /**
     * Construit une confiserie.
     *
     * @param name     nom
     * @param area     superficie en m²
     * @param capacity capacité d'accueil
     * @param supplier réserve qui approvisionne la confiserie
     */
    public Confectionery(String name, double area, int capacity, Storehouse supplier) {
        super(name, area, capacity, false, Resident.class);
        this.supplier = Objects.requireNonNull(supplier);
    }

    @Override
    public String getKindName() {
        return "confiserie";
    }

    @Override
    protected boolean isAllowed(Resident resident) {
        return true;
    }

    @Override
    protected void performActivity(Resident resident, List<String> log) throws ActionNotAllowedException {
        if (resident.isResting() || resident.getHunger() < EATING_THRESHOLD) {
            return;
        }
        try {
            Food food = this.supplier.takeMostNourishing();
            resident.eat(food);
        } catch (OutOfStockException e) {
            log.add(this.getName() + " : " + resident.getName() + " n'a rien à manger (" + e.getMessage() + ")");
        }
    }

    /**
     * @return la réserve qui approvisionne la confiserie
     */
    public Storehouse getSupplier() {
        return this.supplier;
    }
}
