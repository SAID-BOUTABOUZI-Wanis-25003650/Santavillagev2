package fr.univamu.iut.santavillage.model.building;

import java.util.Objects;

import fr.univamu.iut.santavillage.model.resident.Sex;

/**
 * Types de bâtiments que le Père Noël peut faire construire, avec leurs
 * dimensions standard (modèle de conception <em>Fabrique</em>).
 *
 * @author Tasnim
 */
public enum BuildingType {

    /**
     * Chalet dortoir masculin.
     */
    MALE_DORMITORY("chalet dortoir masculin", 160, 10),
    /**
     * Chalet dortoir féminin.
     */
    FEMALE_DORMITORY("chalet dortoir féminin", 160, 10),
    /**
     * Enclos fermé.
     */
    ENCLOSURE("enclos", 500, 10),
    /**
     * Enclos ouvert.
     */
    OPEN_ENCLOSURE("enclos ouvert", 500, 10),
    /**
     * Confiserie.
     */
    CONFECTIONERY("confiserie", 120, 8),
    /**
     * Atelier de fabrication.
     */
    WORKSHOP("atelier de fabrication", 250, 8),
    /**
     * Bureau de poste.
     */
    POST_OFFICE("bureau de poste", 100, 4),
    /**
     * École de magie.
     */
    MAGIC_SCHOOL("école de magie", 200, 6),
    /**
     * Boutique de jouets.
     */
    TOY_SHOP("boutique de jouets", 120, 6),
    /**
     * Aire de jeux.
     */
    PLAYGROUND("aire de jeux", 400, 10),
    /**
     * Réserve.
     */
    STOREHOUSE("réserve", 100, 20);

    private final String label;
    private final double area;
    private final int size;

    BuildingType(String label, double area, int size) {
        this.label = label;
        this.area = area;
        this.size = size;
    }

    /**
     * Crée un bâtiment de ce type.
     *
     * @param name     nom du bâtiment
     * @param supplier réserve approvisionnant une confiserie (ignorée pour les autres types)
     * @return le bâtiment
     */
    public Building create(String name, Storehouse supplier) {
        return switch (this) {
            case MALE_DORMITORY -> new Dormitory(name, area, size, Sex.MALE);
            case FEMALE_DORMITORY -> new Dormitory(name, area, size, Sex.FEMALE);
            case ENCLOSURE -> new Enclosure(name, area, size, false);
            case OPEN_ENCLOSURE -> new Enclosure(name, area, size, true);
            case CONFECTIONERY -> new Confectionery(name, area, size,
                    Objects.requireNonNull(supplier, "Une confiserie doit être approvisionnée par une réserve."));
            case WORKSHOP -> new Workshop(name, area, size);
            case POST_OFFICE -> new PostOffice(name, area, size);
            case MAGIC_SCHOOL -> new MagicSchool(name, area, size);
            case TOY_SHOP -> new ToyShop(name, area, size);
            case PLAYGROUND -> new Playground(name, area, size);
            case STOREHOUSE -> new Storehouse(name, area, size);
        };
    }

    /**
     * @return la superficie standard en m²
     */
    public double getArea() {
        return this.area;
    }

    @Override
    public String toString() {
        return this.label;
    }
}
