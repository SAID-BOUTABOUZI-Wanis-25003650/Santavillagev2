package fr.univamu.iut.santavillage.model.village;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.model.building.Building;
import fr.univamu.iut.santavillage.model.resident.Resident;

/**
 * Monteur de village (modèle de conception <em>Monteur</em>) : permet de
 * décrire un village de façon fluide puis de le construire en une fois, en
 * validant toutes les règles.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim
 */
public final class VillageBuilder {

    private String name = "Village du Père Noël";
    private double maxArea = 10_000;
    private int maxCapacity = 100;
    private final List<Building> buildings = new ArrayList<>();
    private final List<Placement> placements = new ArrayList<>();

    /**
     * Personnage à installer dans un bâtiment.
     *
     * @param resident personnage
     * @param building bâtiment d'accueil
     */
    private record Placement(Resident resident, Building building) {
    }

    /**
     * @param villageName nom du village
     * @return ce monteur
     */
    public VillageBuilder named(String villageName) {
        this.name = villageName;
        return this;
    }

    /**
     * @param area superficie maximale en m²
     * @return ce monteur
     */
    public VillageBuilder withMaxArea(double area) {
        this.maxArea = area;
        return this;
    }

    /**
     * @param capacity capacité d'accueil maximale
     * @return ce monteur
     */
    public VillageBuilder withMaxCapacity(int capacity) {
        this.maxCapacity = capacity;
        return this;
    }

    /**
     * @param building bâtiment à construire
     * @return ce monteur
     */
    public VillageBuilder withBuilding(Building building) {
        this.buildings.add(Objects.requireNonNull(building));
        return this;
    }

    /**
     * @param resident personnage à installer
     * @param building bâtiment d'accueil (déclaré avec {@link #withBuilding})
     * @return ce monteur
     */
    public VillageBuilder withResident(Resident resident, Building building) {
        this.placements.add(new Placement(Objects.requireNonNull(resident), Objects.requireNonNull(building)));
        return this;
    }

    /**
     * Construit le village.
     *
     * @return le village
     * @throws VillageException si une règle du village est violée
     */
    public Village build() throws VillageException {
        Village village = new Village(name, maxArea, maxCapacity);
        for (Building building : this.buildings) {
            village.addBuilding(building);
        }
        for (Placement placement : this.placements) {
            village.addResident(placement.resident(), placement.building());
        }
        return village;
    }
}
