package fr.univamu.iut.santavillage.model.building;

import java.util.List;

import fr.univamu.iut.santavillage.model.resident.Creature;
import fr.univamu.iut.santavillage.model.resident.ResidentType;

/**
 * Enclos : il n'accueille qu'un type de créature à la fois et leur permet
 * de se reposer. Certains enclos sont ouverts.
 *
 * @author Tasnim
 */
public class Enclosure extends ResidentBuilding<Creature> {

    /**
     * Seuil de fatigue à partir duquel une créature se repose dans l'enclos.
     */
    public static final int REST_THRESHOLD = 30;

    /**
     * Construit un enclos.
     *
     * @param name     nom
     * @param area     superficie en m²
     * @param capacity capacité d'accueil
     * @param open     {@code true} si l'enclos est ouvert
     */
    public Enclosure(String name, double area, int capacity, boolean open) {
        super(name, area, capacity, open, Creature.class);
    }

    @Override
    public String getKindName() {
        return "enclos" + (this.isOpen() ? " ouvert" : "");
    }

    @Override
    protected boolean isAllowed(Creature creature) {
        List<Creature> residents = this.getResidents();
        return residents.isEmpty() || ResidentType.of(residents.get(0)) == ResidentType.of(creature);
    }

    @Override
    protected void performActivity(Creature creature, List<String> log) {
        if (creature.getFatigue() >= REST_THRESHOLD) {
            creature.rest();
        }
    }

    /**
     * @return le type de créature actuellement accueilli, ou {@code null} si l'enclos est vide
     */
    public ResidentType getHostedType() {
        List<Creature> residents = this.getResidents();
        return residents.isEmpty() ? null : ResidentType.of(residents.get(0));
    }
}
