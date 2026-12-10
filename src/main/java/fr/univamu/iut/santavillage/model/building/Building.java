package fr.univamu.iut.santavillage.model.building;

import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

import fr.univamu.iut.santavillage.exception.MaintenanceNotPossibleException;
import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.model.resident.Resident;

/**
 * Bâtiment du village du Père Noël.
 *
 * <p>Un bâtiment possède une superficie, une capacité d'accueil, un degré de
 * propreté et éventuellement des personnages présents. Certains bâtiments
 * (maison du Père Noël, tour de l'horloge, réserves) ne peuvent accueillir
 * aucun personnage.</p>
 *
 * @author Tasnim
 */
public abstract class Building {

    private final String name;
    private final double area;
    private final int capacity;
    private final boolean open;
    private Cleanliness cleanliness;

    /**
     * Construit un bâtiment propre.
     *
     * @param name     nom du bâtiment
     * @param area     superficie en m² (strictement positive)
     * @param capacity capacité d'accueil (positive ou nulle)
     * @param open     {@code true} si le bâtiment est ouvert (en plein air)
     */
    protected Building(String name, double area, int capacity, boolean open) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Le nom d'un bâtiment ne peut pas être vide.");
        }
        if (area <= 0) {
            throw new IllegalArgumentException("La superficie doit être strictement positive.");
        }
        if (capacity < 0) {
            throw new IllegalArgumentException("La capacité ne peut pas être négative.");
        }
        this.name = name.strip();
        this.area = area;
        this.capacity = capacity;
        this.open = open;
        this.cleanliness = Cleanliness.GOOD;
    }

    /**
     * @return le libellé du type de bâtiment (par exemple « atelier de fabrication »)
     */
    public abstract String getKindName();

    /**
     * @return les personnages présents (vue non modifiable)
     */
    public abstract List<? extends Resident> getResidents();

    /**
     * Accueille un personnage dans le bâtiment.
     *
     * @param resident personnage à accueillir
     * @throws VillageException si le personnage ne peut pas être accueilli
     */
    public abstract void welcome(Resident resident) throws VillageException;

    /**
     * Fait sortir un personnage du bâtiment.
     *
     * @param resident personnage à faire sortir
     * @return {@code true} si le personnage était présent
     */
    public abstract boolean remove(Resident resident);

    /**
     * Indique si un personnage serait admis par le règlement du bâtiment
     * (indépendamment de la place disponible).
     *
     * @param resident personnage
     * @return {@code true} s'il est admis
     */
    public abstract boolean admits(Resident resident);

    /**
     * Effectue automatiquement, pendant une unité de temps, les activités
     * propres au bâtiment pour tous les personnages présents.
     *
     * @param random générateur aléatoire
     * @return le journal des événements survenus
     */
    public abstract List<String> runActivities(RandomGenerator random);

    /**
     * @return {@code true} si le bâtiment peut accueillir des personnages
     */
    public boolean canHostResidents() {
        return this.capacity > 0;
    }

    /**
     * @return {@code true} si le bâtiment nécessite un entretien régulier
     */
    public boolean requiresMaintenance() {
        return true;
    }

    /**
     * @return le nombre de niveaux de propreté perdus lors d'une salissure aléatoire
     */
    public int getDirtinessRate() {
        return 1;
    }

    /**
     * Salit le bâtiment selon son taux de salissure.
     */
    public void getDirty() {
        if (this.requiresMaintenance()) {
            this.cleanliness = this.cleanliness.degrade(this.getDirtinessRate());
        }
    }

    /**
     * Entretient le bâtiment : possible uniquement s'il est sale et vide.
     *
     * @throws MaintenanceNotPossibleException si l'entretien est impossible
     */
    public void maintain() throws MaintenanceNotPossibleException {
        if (!this.requiresMaintenance()) {
            throw new MaintenanceNotPossibleException(name + " ne nécessite pas d'entretien.");
        }
        if (!this.cleanliness.isDirty()) {
            throw new MaintenanceNotPossibleException(name + " n'est pas sale (propreté " + cleanliness + ").");
        }
        if (this.getResidentCount() > 0) {
            throw new MaintenanceNotPossibleException(name + " doit être vide pour être entretenu.");
        }
        this.cleanliness = Cleanliness.GOOD;
    }

    /**
     * @return {@code true} si le bâtiment est sale et vide, donc entretenable
     */
    public boolean canBeMaintained() {
        return this.requiresMaintenance() && this.cleanliness.isDirty() && this.getResidentCount() == 0;
    }

    /**
     * @return le nombre de personnages présents
     */
    public int getResidentCount() {
        return this.getResidents().size();
    }

    /**
     * @return {@code true} si la capacité d'accueil est atteinte
     */
    public boolean isFull() {
        return this.getResidentCount() >= this.capacity;
    }

    /**
     * @return la contribution totale à la magie de Noël des personnages présents
     */
    public int getTotalMagic() {
        int total = 0;
        for (Resident resident : this.getResidents()) {
            total += resident.getMagicContribution();
        }
        return total;
    }

    /**
     * @return le nom du bâtiment
     */
    public String getName() {
        return this.name;
    }

    /**
     * @return la superficie en m²
     */
    public double getArea() {
        return this.area;
    }

    /**
     * @return la capacité d'accueil
     */
    public int getCapacity() {
        return this.capacity;
    }

    /**
     * @return {@code true} si le bâtiment est ouvert (en plein air)
     */
    public boolean isOpen() {
        return this.open;
    }

    /**
     * @return le degré de propreté
     */
    public Cleanliness getCleanliness() {
        return this.cleanliness;
    }

    /**
     * Modifie directement le degré de propreté.
     *
     * @param cleanliness nouveau degré de propreté
     */
    protected void setCleanliness(Cleanliness cleanliness) {
        this.cleanliness = Objects.requireNonNull(cleanliness);
    }

    /**
     * @return les caractéristiques du bâtiment et celles des personnages qu'il contient
     */
    public String describe() {
        StringBuilder text = new StringBuilder();
        text.append(String.format("%s [%s]%n", this.name, this.getKindName()));
        text.append(String.format("  superficie : %.0f m² | %s | propreté : %s%n",
                this.area, this.open ? "ouvert" : "fermé", this.requiresMaintenance() ? this.cleanliness : "sans entretien"));
        if (this.canHostResidents()) {
            text.append(String.format("  occupation : %d / %d%n", this.getResidentCount(), this.capacity));
            for (Resident resident : this.getResidents()) {
                text.append("    ").append(resident.describe()).append(System.lineSeparator());
            }
        }
        return text.toString();
    }

    @Override
    public String toString() {
        return this.name;
    }
}
