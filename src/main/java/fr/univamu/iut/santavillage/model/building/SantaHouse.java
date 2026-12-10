package fr.univamu.iut.santavillage.model.building;

/**
 * Maison du Père Noël : bâtiment unique ne pouvant accueillir aucun personnage.
 *
 * @author Tasnim Sebri
 */
public class SantaHouse extends NonHostingBuilding {

    /**
     * Construit la maison du Père Noël.
     *
     * @param area superficie en m²
     */
    public SantaHouse(double area) {
        super("Maison du Père Noël", area);
    }

    @Override
    public String getKindName() {
        return "maison du Père Noël";
    }
}
