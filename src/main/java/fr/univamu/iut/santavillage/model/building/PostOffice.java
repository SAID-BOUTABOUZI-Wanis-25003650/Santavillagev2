package fr.univamu.iut.santavillage.model.building;

import java.util.List;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;
import fr.univamu.iut.santavillage.model.resident.PostalElf;

/**
 * Bureau de poste : lieu de travail des elfes postiers, interdit aux créatures.
 *
 * @author Tasnim Sebri
 */
public class PostOffice extends ResidentBuilding<PostalElf> {

    /**
     * Construit un bureau de poste.
     *
     * @param name     nom
     * @param area     superficie en m²
     * @param capacity capacité d'accueil
     */
    public PostOffice(String name, double area, int capacity) {
        super(name, area, capacity, false, PostalElf.class);
    }

    @Override
    public String getKindName() {
        return "bureau de poste";
    }

    @Override
    protected boolean isAllowed(PostalElf postalElf) {
        return true;
    }

    @Override
    protected void performActivity(PostalElf postalElf, List<String> log) throws ActionNotAllowedException {
        postalElf.work();
    }
}
