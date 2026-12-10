package fr.univamu.iut.santavillage.model.village;

import java.util.Objects;

import fr.univamu.iut.santavillage.exception.EntryRefusedException;
import fr.univamu.iut.santavillage.exception.MaintenanceNotPossibleException;
import fr.univamu.iut.santavillage.exception.ResidentNotFoundException;
import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.model.building.Building;
import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.resident.Werewolf;

/**
 * Le Père Noël : il est unique (modèle de conception <em>Singleton</em>,
 * implémenté par une énumération) et ne possède aucune caractéristique.
 * Il peut examiner un bâtiment, en demander l'entretien et transférer un
 * personnage d'un bâtiment à un autre.
 *
 * @author DAMEZ Jean
 */
public enum Santa {

    /**
     * L'unique Père Noël.
     */
    INSTANCE;

    /**
     * Examine un bâtiment.
     *
     * @param building bâtiment examiné
     * @return les caractéristiques du bâtiment et de ses personnages
     */
    public String examine(Building building) {
        return Objects.requireNonNull(building).describe();
    }

    /**
     * Demande l'entretien d'un bâtiment.
     *
     * @param building bâtiment à entretenir
     * @throws MaintenanceNotPossibleException si le bâtiment n'est pas sale et vide
     */
    public void requestMaintenance(Building building) throws MaintenanceNotPossibleException {
        Objects.requireNonNull(building).maintain();
    }

    /**
     * Transfère un personnage d'un bâtiment à un autre. Un lycanthrope
     * membre d'une meute ne peut pas être déplacé individuellement.
     *
     * @param resident    personnage transféré
     * @param source      bâtiment de départ
     * @param destination bâtiment d'arrivée
     * @throws VillageException si le transfert est impossible
     */
    public void transfer(Resident resident, Building source, Building destination) throws VillageException {
        Objects.requireNonNull(resident);
        Objects.requireNonNull(source);
        Objects.requireNonNull(destination);
        if (!source.getResidents().contains(resident)) {
            throw new ResidentNotFoundException(resident + " n'est pas dans " + source.getName() + ".");
        }
        if (source == destination) {
            throw new EntryRefusedException(resident + " est déjà dans " + destination.getName() + ".");
        }
        if (resident instanceof Werewolf werewolf && !werewolf.isSolitary()) {
            throw new EntryRefusedException(werewolf.getName() + " appartient à la meute " + werewolf.getPack().getName()
                    + " : seuls les lycanthropes solitaires peuvent être déplacés individuellement.");
        }
        // L'accueil est tenté en premier : en cas de refus, le personnage reste où il est.
        destination.welcome(resident);
        source.remove(resident);
    }

    @Override
    public String toString() {
        return "Père Noël";
    }
}
