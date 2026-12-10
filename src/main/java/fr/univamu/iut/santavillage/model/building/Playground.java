package fr.univamu.iut.santavillage.model.building;

import java.util.List;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;
import fr.univamu.iut.santavillage.model.resident.Entertainable;
import fr.univamu.iut.santavillage.model.resident.FantasticBeing;
import fr.univamu.iut.santavillage.model.resident.Resident;

/**
 * Aire de jeux : lieu de divertissement ouvert, où les êtres fantastiques
 * peuvent se comporter librement. Elle se salit deux fois plus vite.
 *
 * @author Tasnim Sebri
 */
public class Playground extends ResidentBuilding<Resident> {

    /**
     * Construit une aire de jeux.
     *
     * @param name     nom
     * @param area     superficie en m²
     * @param capacity capacité d'accueil
     */
    public Playground(String name, double area, int capacity) {
        super(name, area, capacity, true, Resident.class);
    }

    @Override
    public String getKindName() {
        return "aire de jeux";
    }

    @Override
    public int getDirtinessRate() {
        return 2;
    }

    @Override
    protected boolean isAllowed(Resident resident) {
        return resident instanceof Entertainable || resident instanceof FantasticBeing;
    }

    @Override
    protected void performActivity(Resident resident, List<String> log) throws ActionNotAllowedException {
        if (resident instanceof Entertainable entertainable) {
            entertainable.haveFun();
        } else if (resident instanceof FantasticBeing being) {
            being.behaveFantastically();
        }
    }
}
