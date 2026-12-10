package fr.univamu.iut.santavillage.model.building;

import java.util.List;
import java.util.random.RandomGenerator;

import fr.univamu.iut.santavillage.exception.EntryRefusedException;
import fr.univamu.iut.santavillage.model.resident.Resident;

/**
 * Bâtiment ne pouvant accueillir aucun personnage (maison du Père Noël,
 * tour de l'horloge, réserves).
 *
 * @author Tasnim Sebri
 */
public abstract class NonHostingBuilding extends Building {

    /**
     * Construit un bâtiment sans accueil.
     *
     * @param name nom
     * @param area superficie en m²
     */
    protected NonHostingBuilding(String name, double area) {
        super(name, area, 0, false);
    }

    @Override
    public List<Resident> getResidents() {
        return List.of();
    }

    @Override
    public boolean admits(Resident resident) {
        return false;
    }

    @Override
    public void welcome(Resident resident) throws EntryRefusedException {
        throw new EntryRefusedException(getName() + " ne peut accueillir aucun personnage.");
    }

    @Override
    public boolean remove(Resident resident) {
        return false;
    }

    @Override
    public List<String> runActivities(RandomGenerator random) {
        return List.of();
    }
}
