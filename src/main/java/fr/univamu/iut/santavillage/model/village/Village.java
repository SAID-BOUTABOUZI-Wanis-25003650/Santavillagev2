package fr.univamu.iut.santavillage.model.village;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import fr.univamu.iut.santavillage.exception.ResidentNotFoundException;
import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.model.building.Building;
import fr.univamu.iut.santavillage.model.building.ClockTower;
import fr.univamu.iut.santavillage.model.building.Enclosure;
import fr.univamu.iut.santavillage.model.building.SantaHouse;
import fr.univamu.iut.santavillage.model.building.Storehouse;
import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.werewolf.Colony;
import fr.univamu.iut.santavillage.util.sort.SortAlgorithm;

/**
 * Village du Père Noël : il possède le Père Noël, une superficie maximale,
 * une capacité d'accueil maximale, ses bâtiments actuels et la colonie de
 * lycanthropes qui vit dans ses enclos.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim
 */
public class Village {

    private final String name;
    private final Santa santa;
    private final double maxArea;
    private final int maxCapacity;
    private final List<Building> buildings;
    private final Colony colony;

    /**
     * Construit un village vide.
     *
     * @param name        nom du village
     * @param maxArea     superficie maximale en m²
     * @param maxCapacity nombre maximal de personnages
     */
    public Village(String name, double maxArea, int maxCapacity) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Le nom du village ne peut pas être vide.");
        }
        if (maxArea <= 0 || maxCapacity <= 0) {
            throw new IllegalArgumentException("La superficie et la capacité maximales doivent être strictement positives.");
        }
        this.name = name.strip();
        this.santa = Santa.INSTANCE;
        this.maxArea = maxArea;
        this.maxCapacity = maxCapacity;
        this.buildings = new ArrayList<>();
        this.colony = new Colony(this::getEnclosures);
    }

    // ------------------------------------------------------------------
    // Bâtiments
    // ------------------------------------------------------------------

    /**
     * Construit un bâtiment dans le village.
     *
     * @param building bâtiment à ajouter
     * @throws VillageException si la superficie maximale serait dépassée, si
     *                          le nom est déjà pris ou si le bâtiment est unique et existe déjà
     */
    public void addBuilding(Building building) throws VillageException {
        Objects.requireNonNull(building);
        if (this.getUsedArea() + building.getArea() > this.maxArea) {
            throw new VillageException("Pas assez de place pour construire " + building.getName()
                    + String.format(" (%.0f m² disponibles).", maxArea - getUsedArea()));
        }
        if (this.findBuilding(building.getName()).isPresent()) {
            throw new VillageException("Un bâtiment s'appelle déjà « " + building.getName() + " ».");
        }
        if ((building instanceof SantaHouse && this.getSantaHouse().isPresent())
                || (building instanceof ClockTower && this.getClockTower().isPresent())) {
            throw new VillageException(building.getKindName() + " est un bâtiment unique.");
        }
        this.buildings.add(building);
    }

    /**
     * @return les bâtiments (vue non modifiable)
     */
    public List<Building> getBuildings() {
        return Collections.unmodifiableList(this.buildings);
    }

    /**
     * @return les bâtiments pouvant accueillir des personnages
     */
    public List<Building> getHostingBuildings() {
        return this.buildings.stream().filter(Building::canHostResidents).toList();
    }

    /**
     * @return les enclos du village
     */
    public List<Enclosure> getEnclosures() {
        return this.getBuildingsOfType(Enclosure.class);
    }

    /**
     * @return les réserves du village
     */
    public List<Storehouse> getStorehouses() {
        return this.getBuildingsOfType(Storehouse.class);
    }

    /**
     * Sélectionne les bâtiments d'un type donné.
     *
     * @param <B>  type de bâtiment
     * @param type classe du type de bâtiment
     * @return les bâtiments de ce type
     */
    public <B extends Building> List<B> getBuildingsOfType(Class<B> type) {
        List<B> selected = new ArrayList<>();
        for (Building building : this.buildings) {
            if (type.isInstance(building)) {
                selected.add(type.cast(building));
            }
        }
        return selected;
    }

    /**
     * @param buildingName nom du bâtiment (insensible à la casse)
     * @return le bâtiment, s'il existe
     */
    public Optional<Building> findBuilding(String buildingName) {
        return this.buildings.stream().filter(building -> building.getName().equalsIgnoreCase(buildingName)).findFirst();
    }

    /**
     * @return la tour de l'horloge, si elle est construite
     */
    public Optional<ClockTower> getClockTower() {
        return this.getBuildingsOfType(ClockTower.class).stream().findFirst();
    }

    /**
     * @return la maison du Père Noël, si elle est construite
     */
    public Optional<SantaHouse> getSantaHouse() {
        return this.getBuildingsOfType(SantaHouse.class).stream().findFirst();
    }

    /**
     * @return la superficie occupée par les bâtiments
     */
    public double getUsedArea() {
        return this.buildings.stream().mapToDouble(Building::getArea).sum();
    }

    // ------------------------------------------------------------------
    // Personnages
    // ------------------------------------------------------------------

    /**
     * Installe un nouveau personnage dans un bâtiment du village.
     *
     * @param resident personnage
     * @param building bâtiment d'accueil (appartenant au village)
     * @throws VillageException si la capacité maximale du village est atteinte
     *                          ou si le bâtiment refuse le personnage
     */
    public void addResident(Resident resident, Building building) throws VillageException {
        if (!this.buildings.contains(building)) {
            throw new VillageException(building.getName() + " n'appartient pas au village.");
        }
        if (this.getResidentCount() >= this.maxCapacity) {
            throw new VillageException("Le village a atteint sa capacité maximale (" + maxCapacity + ").");
        }
        building.welcome(resident);
    }

    /**
     * @return tous les personnages présents dans les bâtiments du village
     */
    public List<Resident> getAllResidents() {
        List<Resident> residents = new ArrayList<>();
        for (Building building : this.buildings) {
            for (Resident resident : building.getResidents()) {
                if (resident.isAlive()) {
                    residents.add(resident);
                }
            }
        }
        return residents;
    }

    /**
     * @return le nombre de personnages présents dans le village
     */
    public int getResidentCount() {
        return this.getAllResidents().size();
    }

    /**
     * @param resident personnage
     * @return le bâtiment dans lequel se trouve le personnage, s'il y est
     */
    public Optional<Building> findBuildingOf(Resident resident) {
        return this.buildings.stream().filter(building -> building.getResidents().contains(resident)).findFirst();
    }

    /**
     * @param id identifiant du personnage
     * @return le personnage
     * @throws ResidentNotFoundException si aucun personnage n'a cet identifiant
     */
    public Resident findResident(int id) throws ResidentNotFoundException {
        return this.getAllResidents().stream().filter(resident -> resident.getId() == id).findFirst()
                .orElseThrow(() -> new ResidentNotFoundException("Aucun personnage n'a l'identifiant " + id + "."));
    }

    /**
     * @return la magie de Noël totale du village (la magie des enfants compte double)
     */
    public int getTotalMagic() {
        return this.getAllResidents().stream().mapToInt(Resident::getMagicContribution).sum();
    }

    /**
     * Classe les personnages par magie de Noël décroissante.
     *
     * @param algorithm algorithme de tri à utiliser
     * @return les personnages classés
     */
    public List<Resident> getRanking(SortAlgorithm algorithm) {
        List<Resident> ranking = this.getAllResidents();
        algorithm.sort(ranking, Comparator.naturalOrder());
        return ranking;
    }

    /**
     * @return l'affichage du nombre de personnages et des personnages de tous les bâtiments
     */
    public String describeAllResidents() {
        StringBuilder text = new StringBuilder();
        text.append(String.format("%s : %d personnage(s) sur %d places, magie de Noël totale %d%n",
                this.name, this.getResidentCount(), this.maxCapacity, this.getTotalMagic()));
        for (Building building : this.getHostingBuildings()) {
            text.append(building.describe());
        }
        return text.toString();
    }

    /**
     * @return une présentation synthétique du village
     */
    public String describe() {
        return String.format("%s — superficie %.0f / %.0f m², %d bâtiment(s), %d / %d personnage(s)",
                this.name, this.getUsedArea(), this.maxArea, this.buildings.size(), this.getResidentCount(), this.maxCapacity);
    }

    // ------------------------------------------------------------------
    // Accesseurs
    // ------------------------------------------------------------------

    /**
     * @return le nom du village
     */
    public String getName() {
        return this.name;
    }

    /**
     * @return le Père Noël
     */
    public Santa getSanta() {
        return this.santa;
    }

    /**
     * @return la superficie maximale
     */
    public double getMaxArea() {
        return this.maxArea;
    }

    /**
     * @return la capacité d'accueil maximale
     */
    public int getMaxCapacity() {
        return this.maxCapacity;
    }

    /**
     * @return la colonie de lycanthropes
     */
    public Colony getColony() {
        return this.colony;
    }
}
