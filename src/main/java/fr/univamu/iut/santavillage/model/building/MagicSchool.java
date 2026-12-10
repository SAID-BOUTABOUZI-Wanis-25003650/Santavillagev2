package fr.univamu.iut.santavillage.model.building;

import java.util.List;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;
import fr.univamu.iut.santavillage.model.resident.FantasticBeing;
import fr.univamu.iut.santavillage.model.resident.Resident;

/**
 * École de magie : lieu où les êtres fantastiques peuvent se comporter
 * librement comme tels.
 *
 * @author Tasnim Sebri
 */
public class MagicSchool extends ResidentBuilding<Resident> {

    /**
     * Construit une école de magie.
     *
     * @param name     nom
     * @param area     superficie en m²
     * @param capacity capacité d'accueil
     */
    public MagicSchool(String name, double area, int capacity) {
        super(name, area, capacity, false, Resident.class);
    }

    @Override
    public String getKindName() {
        return "école de magie";
    }

    @Override
    protected boolean isAllowed(Resident resident) {
        return resident instanceof FantasticBeing;
    }

    @Override
    protected void performActivity(Resident resident, List<String> log) throws ActionNotAllowedException {
        if (resident instanceof FantasticBeing being) {
            being.behaveFantastically();
        }
    }
}
