package fr.univamu.iut.santavillage.model.resident;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;
import fr.univamu.iut.santavillage.model.food.Food;

/**
 * Personnage du village du Père Noël.
 *
 * <p>La hiérarchie est scellée : un personnage est soit un {@link Humanoid},
 * soit une {@link Creature}. Les jauges (faim, fatigue, magie de Noël) sont
 * bornées entre {@link #MIN_GAUGE} et {@link #MAX_GAUGE}. Une faim ou une
 * fatigue élevée est mauvaise ; une magie de Noël élevée est bonne.</p>
 *
 * @author Wanis Said Boutabouzi
 */
public abstract sealed class Resident implements Comparable<Resident> permits Humanoid, Creature {

    /** Valeur minimale d'une jauge. */
    public static final int MIN_GAUGE = 0;
    /** Valeur maximale d'une jauge. */
    public static final int MAX_GAUGE = 100;
    /** Magie de Noël initiale d'un personnage. */
    public static final int INITIAL_MAGIC = 50;

    /** Fatigue gagnée à chaque activité propre. */
    static final int ACTIVITY_FATIGUE = 6;
    /** Faim gagnée à chaque activité propre. */
    static final int ACTIVITY_HUNGER = 4;
    /** Fatigue récupérée par unité de temps de repos. */
    static final int REST_RECOVERY = 15;
    /** Fatigue gagnée par unité de temps hors repos. */
    static final int TIME_FATIGUE = 2;
    /** Faim gagnée par unité de temps. */
    static final int TIME_HUNGER = 2;
    /** Magie perdue par unité de temps lorsque le personnage est affamé ou épuisé. */
    static final int DISTRESS_MAGIC_LOSS = 4;
    /** Seuil à partir duquel la faim ou la fatigue est considérée critique. */
    static final int DISTRESS_THRESHOLD = 80;

    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);

    private final int id;
    private final String name;
    private final Sex sex;
    private int age;
    private int hunger;
    private int fatigue;
    private int christmasMagic;
    private Activity activity;
    private boolean noisy;
    private boolean alive;

    /**
     * Construit un personnage en bonne santé.
     *
     * @param name nom du personnage (non vide)
     * @param sex  sexe du personnage
     * @param age  âge du personnage (positif ou nul)
     * @throws IllegalArgumentException si un paramètre est invalide
     */
    protected Resident(String name, Sex sex, int age) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Le nom d'un personnage ne peut pas être vide.");
        }
        if (age < 0) {
            throw new IllegalArgumentException("L'âge d'un personnage ne peut pas être négatif.");
        }
        this.id = NEXT_ID.getAndIncrement();
        this.name = name.strip();
        this.sex = Objects.requireNonNull(sex, "Le sexe est obligatoire.");
        this.age = age;
        this.christmasMagic = INITIAL_MAGIC;
        this.activity = Activity.IDLE;
        this.alive = true;
    }

    // ------------------------------------------------------------------
    // Méthodes abstraites (spécificités des espèces)
    // ------------------------------------------------------------------

    /**
     * @return le nom de l'espèce du personnage (par exemple « lutin »)
     */
    public abstract String getSpeciesName();

    /**
     * @return le son propre à l'espèce
     */
    protected abstract String sound();

    // ------------------------------------------------------------------
    // Actions communes
    // ------------------------------------------------------------------

    /**
     * Fait émettre un son au personnage, qui devient bruyant jusqu'à la
     * prochaine unité de temps.
     *
     * @return la description du son émis
     */
    public String makeSound() {
        noisy = true;
        return name + " (" + getSpeciesName() + ") : « " + sound() + " »";
    }

    /**
     * Fait se déplacer le personnage vers une destination.
     *
     * @param destination nom de la destination
     * @return la description du déplacement
     * @throws ActionNotAllowedException si le personnage n'est plus actif
     */
    public String move(String destination) throws ActionNotAllowedException {
        ensureAlive();
        if (activity == Activity.RESTING) {
            wakeUp();
        }
        activity = Activity.IDLE;
        return name + " se déplace vers " + destination + ".";
    }

    /**
     * Fait manger le personnage, ce qui diminue sa faim de la valeur
     * nutritive de la nourriture.
     *
     * @param food nourriture mangée
     * @throws ActionNotAllowedException si le personnage se repose ou n'est plus actif
     */
    public void eat(Food food) throws ActionNotAllowedException {
        Objects.requireNonNull(food, "La nourriture est obligatoire.");
        ensureAwake();
        hunger = clamp(hunger - food.getNutritionalValue());
        activity = Activity.EATING;
    }

    /**
     * Nourrit le personnage sans passer par une nourriture du village (chasse, cueillette…).
     *
     * @param amount points de faim apaisés (positifs ou nuls)
     */
    public void feed(int amount) {
        requirePositive(amount);
        hunger = clamp(hunger - amount);
    }

    /**
     * Met le personnage au repos.
     */
    public void rest() {
        if (alive) {
            activity = Activity.RESTING;
        }
    }

    /**
     * Remet le personnage en activité s'il se reposait.
     */
    public void wakeUp() {
        if (activity == Activity.RESTING) {
            activity = Activity.IDLE;
        }
    }

    /**
     * Augmente la magie de Noël du personnage.
     *
     * @param amount quantité ajoutée (positive ou nulle)
     */
    public void increaseMagic(int amount) {
        requirePositive(amount);
        christmasMagic = clamp(christmasMagic + amount);
    }

    /**
     * Diminue la magie de Noël du personnage.
     *
     * @param amount quantité retirée (positive ou nulle)
     */
    public void decreaseMagic(int amount) {
        requirePositive(amount);
        christmasMagic = clamp(christmasMagic - amount);
    }

    /**
     * Augmente la faim du personnage (événement aléatoire de la simulation).
     *
     * @param amount quantité ajoutée (positive ou nulle)
     */
    public void starve(int amount) {
        requirePositive(amount);
        hunger = clamp(hunger + amount);
    }

    /**
     * Augmente la fatigue du personnage (événement aléatoire de la simulation).
     *
     * @param amount quantité ajoutée (positive ou nulle)
     */
    public void tire(int amount) {
        requirePositive(amount);
        fatigue = clamp(fatigue + amount);
    }

    /**
     * Fait vieillir le personnage d'un an.
     */
    public void growOlder() {
        age++;
    }

    /**
     * Fait évoluer naturellement le personnage pendant une unité de temps :
     * la faim augmente, la fatigue augmente (ou diminue s'il se repose) et
     * la magie baisse si le personnage est affamé ou épuisé.
     */
    public void passTime() {
        if (!alive) {
            return;
        }
        noisy = false;
        if (activity == Activity.RESTING) {
            fatigue = clamp(fatigue - REST_RECOVERY);
            if (fatigue == MIN_GAUGE) {
                wakeUp();
            }
        } else {
            fatigue = clamp(fatigue + TIME_FATIGUE);
            activity = Activity.IDLE;
        }
        hunger = clamp(hunger + TIME_HUNGER);
        if (hunger >= DISTRESS_THRESHOLD || fatigue >= DISTRESS_THRESHOLD) {
            decreaseMagic(DISTRESS_MAGIC_LOSS);
        }
    }

    /**
     * Retire définitivement le personnage de la simulation (dévoré, fondu,
     * parti, etc.).
     */
    public void die() {
        alive = false;
        activity = Activity.IDLE;
    }

    /**
     * Méthode patron utilisée par les activités propres aux espèces
     * (travailler, se divertir, se comporter en être fantastique) : chaque
     * activité augmente la magie de Noël, la fatigue et la faim.
     *
     * @param newActivity activité effectuée
     * @param magicGain   magie de Noël gagnée
     * @throws ActionNotAllowedException si le personnage se repose ou n'est plus actif
     */
    protected final void performOwnActivity(Activity newActivity, int magicGain)
            throws ActionNotAllowedException {
        ensureAwake();
        activity = newActivity;
        increaseMagic(magicGain);
        fatigue = clamp(fatigue + ACTIVITY_FATIGUE);
        hunger = clamp(hunger + ACTIVITY_HUNGER);
    }

    // ------------------------------------------------------------------
    // Accesseurs
    // ------------------------------------------------------------------

    /**
     * @return l'identifiant unique du personnage
     */
    public int getId() {
        return id;
    }

    /**
     * @return le nom du personnage
     */
    public String getName() {
        return name;
    }

    /**
     * @return le sexe du personnage
     */
    public Sex getSex() {
        return sex;
    }

    /**
     * @return l'âge du personnage
     */
    public int getAge() {
        return age;
    }

    /**
     * @return l'indicateur de faim (0 = rassasié, 100 = affamé)
     */
    public int getHunger() {
        return hunger;
    }

    /**
     * @return l'indicateur de fatigue (0 = en forme, 100 = épuisé)
     */
    public int getFatigue() {
        return fatigue;
    }

    /**
     * @return l'indicateur de magie de Noël
     */
    public int getChristmasMagic() {
        return christmasMagic;
    }

    /**
     * Contribution du personnage à la magie de Noël totale du village. Par
     * défaut, elle est égale à sa magie de Noël.
     *
     * @return la contribution à la magie totale
     */
    public int getMagicContribution() {
        return alive ? christmasMagic : 0;
    }

    /**
     * @return l'activité courante
     */
    public Activity getActivity() {
        return activity;
    }

    /**
     * @return {@code true} si le personnage se repose
     */
    public boolean isResting() {
        return activity == Activity.RESTING;
    }

    /**
     * @return {@code true} si le personnage est en train de travailler
     */
    public boolean isWorking() {
        return activity == Activity.WORKING;
    }

    /**
     * @return {@code true} si le personnage a émis un son pendant l'unité de temps courante
     */
    public boolean isNoisy() {
        return noisy;
    }

    /**
     * @return {@code true} si le personnage fait toujours partie de la simulation
     */
    public boolean isAlive() {
        return alive;
    }

    /**
     * @return {@code true} si le personnage est un humanoïde
     */
    public final boolean isHumanoid() {
        // Filtrage par motif exhaustif sur une hiérarchie scellée : aucun cas par défaut.
        return switch (this) {
            case Humanoid humanoid -> true;
            case Creature creature -> false;
        };
    }

    /**
     * Indique si le personnage peut se rendre dans les lieux réservés aux
     * humanoïdes. Par défaut, seuls les humanoïdes le peuvent ; un
     * lycanthrope transformé en humain le peut aussi.
     *
     * @return {@code true} si le personnage est admis dans les lieux interdits aux créatures
     */
    public boolean canPassAsHumanoid() {
        return isHumanoid();
    }

    /**
     * @return une description lisible de toutes les caractéristiques du personnage
     */
    public String describe() {
        return String.format("#%-3d %-20s %-24s %-9s %3d ans | faim %3d | fatigue %3d | magie %3d | %s",
                id, name, getSpeciesName(), sex, age, hunger, fatigue, christmasMagic,
                alive ? activity : "hors simulation");
    }

    /**
     * Ordre naturel : magie de Noël décroissante, puis nom.
     *
     * @param other autre personnage
     * @return résultat de la comparaison
     */
    @Override
    public int compareTo(Resident other) {
        int byMagic = Integer.compare(other.christmasMagic, christmasMagic);
        return byMagic != 0 ? byMagic : name.compareTo(other.name);
    }

    @Override
    public boolean equals(Object obj) {
        return this == obj || (obj instanceof Resident other && id == other.id);
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return name + " (" + getSpeciesName() + ")";
    }

    // ------------------------------------------------------------------
    // Outils internes
    // ------------------------------------------------------------------

    /**
     * Vérifie que le personnage fait toujours partie de la simulation.
     *
     * @throws ActionNotAllowedException sinon
     */
    protected final void ensureAlive() throws ActionNotAllowedException {
        if (!alive) {
            throw new ActionNotAllowedException(name + " ne fait plus partie du village.");
        }
    }

    /**
     * Vérifie que le personnage est actif et ne se repose pas.
     *
     * @throws ActionNotAllowedException sinon
     */
    protected final void ensureAwake() throws ActionNotAllowedException {
        ensureAlive();
        if (activity == Activity.RESTING) {
            throw new ActionNotAllowedException(name + " se repose et ne peut pas faire cela.");
        }
    }

    private static int clamp(int value) {
        return Math.max(MIN_GAUGE, Math.min(MAX_GAUGE, value));
    }

    private static void requirePositive(int amount) {
        if (amount < 0) {
            throw new IllegalArgumentException("La quantité doit être positive ou nulle.");
        }
    }
}
