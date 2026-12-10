package fr.univamu.iut.santavillage.model.building;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;
import fr.univamu.iut.santavillage.exception.BuildingFullException;
import fr.univamu.iut.santavillage.exception.EntryRefusedException;
import fr.univamu.iut.santavillage.model.resident.Activity;
import fr.univamu.iut.santavillage.model.resident.LivingSnowman;
import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.resident.VisitingChild;

/**
 * Bâtiment générique pouvant accueillir des personnages d'un type donné.
 *
 * <p>Le paramètre de type {@code T} restreint, à la compilation, le type des
 * personnages stockés ; le règlement propre à chaque bâtiment est défini par
 * {@link #admits(Resident)}. Les activités automatiques suivent le modèle
 * de conception <em>Patron de méthode</em> : {@link #runActivities} gère le
 * parcours et les cas communs, puis délègue à {@link #performActivity}.</p>
 *
 * @param <T> type des personnages accueillis
 * @author Tasnim
 */
public abstract class ResidentBuilding<T extends Resident> extends Building {

    /**
     * Magie de Noël perdue par unité de temps par chaque humanoïde d'un bâtiment sale (les créatures n'en ont cure).
     */
    public static final int DIRTY_MAGIC_LOSS = 1;

    private final Class<T> residentType;
    private final List<T> residents;

    /**
     * Construit un bâtiment d'accueil.
     *
     * @param name         nom
     * @param area         superficie en m²
     * @param capacity     capacité d'accueil (strictement positive)
     * @param open         {@code true} si le bâtiment est ouvert
     * @param residentType classe des personnages accueillis
     */
    protected ResidentBuilding(String name, double area, int capacity, boolean open, Class<T> residentType) {
        super(name, area, capacity, open);
        if (capacity == 0) {
            throw new IllegalArgumentException("Un bâtiment d'accueil doit avoir une capacité strictement positive.");
        }
        this.residentType = Objects.requireNonNull(residentType);
        this.residents = new ArrayList<>(capacity);
    }

    /**
     * Règlement spécifique du bâtiment, appliqué à un personnage déjà du bon type.
     *
     * @param resident personnage
     * @return {@code true} s'il est admis
     */
    protected abstract boolean isAllowed(T resident);

    /**
     * Activité effectuée automatiquement par un personnage présent.
     *
     * @param resident personnage
     * @param log      journal dans lequel consigner les événements notables
     * @throws ActionNotAllowedException si le personnage ne peut pas faire l'activité
     */
    protected abstract void performActivity(T resident, List<String> log) throws ActionNotAllowedException;

    @Override
    public final boolean admits(Resident resident) {
        return resident != null && this.residentType.isInstance(resident) && this.isAllowed(this.residentType.cast(resident));
    }

    @Override
    public void welcome(Resident resident) throws EntryRefusedException, BuildingFullException {
        Objects.requireNonNull(resident, "Le personnage est obligatoire.");
        if (this.residents.contains(resident)) {
            throw new EntryRefusedException(resident + " est déjà dans " + getName() + ".");
        }
        if (!this.admits(resident)) {
            throw new EntryRefusedException(resident + " n'est pas admis dans " + getName()
                    + " (" + getKindName() + ").");
        }
        if (this.isFull()) {
            throw new BuildingFullException(getName() + " est complet (" + getCapacity() + " places).");
        }
        try {
            resident.move(this.getName());
        } catch (ActionNotAllowedException e) {
            throw new EntryRefusedException(e.getMessage());
        }
        this.residents.add(this.residentType.cast(resident));
    }

    @Override
    public boolean remove(Resident resident) {
        return this.residents.remove(resident);
    }

    @Override
    public List<T> getResidents() {
        return Collections.unmodifiableList(this.residents);
    }

    @Override
    public final List<String> runActivities(RandomGenerator random) {
        List<String> log = new ArrayList<>();
        Iterator<T> iterator = this.residents.iterator();
        while (iterator.hasNext()) {
            T resident = iterator.next();
            if (!resident.isAlive()) {
                iterator.remove();
                continue;
            }
            if (resident instanceof LivingSnowman snowman && snowman.spendTurn(!this.isOpen())) {
                log.add(snowman + " a fondu en restant trop longtemps dans " + this.getName() + " !");
                iterator.remove();
                continue;
            }
            if (this.getCleanliness().isDirty() && resident.isHumanoid()) {
                resident.decreaseMagic(DIRTY_MAGIC_LOSS);
            }
            try {
                this.performActivity(resident, log);
                // Les enfants visiteurs se divertissent partout où ils se rendent.
                if (resident instanceof VisitingChild child && child.getActivity() != Activity.HAVING_FUN
                        && !child.isResting()) {
                    child.haveFun();
                }
            } catch (ActionNotAllowedException e) {
                // Le personnage se repose : il ne participe pas à l'activité.
            }
        }
        return log;
    }

    /**
     * @return la classe des personnages accueillis
     */
    public Class<T> getResidentType() {
        return this.residentType;
    }
}
