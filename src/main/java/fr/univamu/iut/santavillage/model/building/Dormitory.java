package fr.univamu.iut.santavillage.model.building;

import java.util.List;
import java.util.Objects;

import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.resident.Sex;

/**
 * Chalet dortoir : non mixte, il permet aux humanoïdes (et aux lycanthropes
 * sous forme humaine) de se reposer.
 *
 * @author Tasnim Sebri
 */
public class Dormitory extends ResidentBuilding<Resident> {

    private final Sex sex;

    /**
     * Construit un chalet dortoir.
     *
     * @param name     nom
     * @param area     superficie en m²
     * @param capacity capacité d'accueil
     * @param sex      sexe des personnages accueillis
     */
    public Dormitory(String name, double area, int capacity, Sex sex) {
        super(name, area, capacity, false, Resident.class);
        this.sex = Objects.requireNonNull(sex);
    }

    @Override
    public String getKindName() {
        return "chalet dortoir " + (this.sex == Sex.MALE ? "masculin" : "féminin");
    }

    @Override
    protected boolean isAllowed(Resident resident) {
        return resident.canPassAsHumanoid() && resident.getSex() == this.sex;
    }

    @Override
    protected void performActivity(Resident resident, List<String> log) {
        if (resident.getFatigue() > 0) {
            resident.rest();
        }
    }

    /**
     * @return le sexe des personnages accueillis
     */
    public Sex getSex() {
        return this.sex;
    }
}
