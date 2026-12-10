package fr.univamu.iut.santavillage.model.building;

import java.util.List;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;
import fr.univamu.iut.santavillage.model.resident.ChristmasFairy;
import fr.univamu.iut.santavillage.model.resident.Elf;
import fr.univamu.iut.santavillage.model.resident.Humanoid;
import fr.univamu.iut.santavillage.model.resident.Worker;

/**
 * Atelier de fabrication : lieu de travail des lutins et des fées de Noël,
 * interdit aux créatures.
 *
 * @author Tasnim Sebri
 */
public class Workshop extends ResidentBuilding<Humanoid> {

    private int toysMade;

    /**
     * Construit un atelier de fabrication.
     *
     * @param name     nom
     * @param area     superficie en m²
     * @param capacity capacité d'accueil
     */
    public Workshop(String name, double area, int capacity) {
        super(name, area, capacity, false, Humanoid.class);
    }

    @Override
    public String getKindName() {
        return "atelier de fabrication";
    }

    @Override
    protected boolean isAllowed(Humanoid humanoid) {
        return humanoid instanceof Elf || humanoid instanceof ChristmasFairy;
    }

    @Override
    protected void performActivity(Humanoid humanoid, List<String> log) throws ActionNotAllowedException {
        if (humanoid instanceof Worker worker) {
            worker.work();
            this.toysMade++;
        }
    }

    /**
     * @return le nombre de jouets fabriqués dans l'atelier
     */
    public int getToysMade() {
        return this.toysMade;
    }

    @Override
    public String describe() {
        return super.describe() + "  jouets fabriqués : " + this.toysMade + System.lineSeparator();
    }
}
