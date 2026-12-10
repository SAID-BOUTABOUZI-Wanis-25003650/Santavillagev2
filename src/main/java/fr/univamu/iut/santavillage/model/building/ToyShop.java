package fr.univamu.iut.santavillage.model.building;

import java.util.List;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;
import fr.univamu.iut.santavillage.model.resident.Entertainable;
import fr.univamu.iut.santavillage.model.resident.Resident;

/**
 * Boutique de jouets : lieu de divertissement interdit aux créatures.
 *
 * @author Tasnim Sebri
 */
public class ToyShop extends ResidentBuilding<Resident> {

    /**
     * Construit une boutique de jouets.
     *
     * @param name     nom
     * @param area     superficie en m²
     * @param capacity capacité d'accueil
     */
    public ToyShop(String name, double area, int capacity) {
        super(name, area, capacity, false, Resident.class);
    }

    @Override
    public String getKindName() {
        return "boutique de jouets";
    }

    @Override
    protected boolean isAllowed(Resident resident) {
        return resident.canPassAsHumanoid();
    }

    @Override
    protected void performActivity(Resident resident, List<String> log) throws ActionNotAllowedException {
        if (resident instanceof Entertainable entertainable) {
            entertainable.haveFun();
        }
    }
}
