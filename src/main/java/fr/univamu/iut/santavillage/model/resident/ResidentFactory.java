package fr.univamu.iut.santavillage.model.resident;

import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

/**
 * Fabrique de personnages (modèle de conception <em>Fabrique</em>) :
 * centralise l'instanciation des différentes espèces et la génération de
 * personnages aléatoires.
 *
 * @author Wanis Said Boutabouzi
 */
public final class ResidentFactory {

    private static final List<String> MALE_NAMES = List.of(
            "Alabaster", "Bushy", "Pepper", "Shinny", "Sugarplum", "Wunorse", "Jingle", "Tinsel",
            "Comète", "Tonnerre", "Éclair", "Fripon", "Givre", "Blizzard", "Nordin", "Flocon");
    private static final List<String> FEMALE_NAMES = List.of(
            "Holly", "Ivy", "Noëlle", "Étoile", "Clochette", "Perle", "Aurore", "Neige",
            "Danseuse", "Furie", "Tornade", "Cannelle", "Muscade", "Bise", "Gaïa", "Luna");

    private final RandomGenerator random;

    /**
     * Construit une fabrique.
     *
     * @param random générateur aléatoire utilisé pour les personnages aléatoires
     */
    public ResidentFactory(RandomGenerator random) {
        this.random = Objects.requireNonNull(random);
    }

    /**
     * Crée un personnage d'un type donné.
     *
     * @param type type de personnage
     * @param name nom
     * @param sex  sexe
     * @param age  âge
     * @return le personnage créé
     */
    public static Resident create(ResidentType type, String name, Sex sex, int age) {
        Objects.requireNonNull(type, "Le type est obligatoire.");
        return switch (type) {
            case ELF -> new Elf(name, sex, age);
            case POSTAL_ELF -> new PostalElf(name, sex, age);
            case CHRISTMAS_FAIRY -> new ChristmasFairy(name, sex, age);
            case VISITING_CHILD -> new VisitingChild(name, sex, age);
            case REINDEER -> new Reindeer(name, sex, age);
            case WEREWOLF -> new Werewolf(name, sex, age);
            case LIVING_SNOWMAN -> new LivingSnowman(name, sex, age);
            case NORTHERN_SPIRIT -> new NorthernSpirit(name, sex, age);
        };
    }

    /**
     * Crée un personnage aléatoire (nom, sexe et âge tirés au hasard) d'un type donné.
     *
     * @param type type de personnage
     * @return le personnage créé
     */
    public Resident createRandom(ResidentType type) {
        Sex sex = this.random.nextBoolean() ? Sex.MALE : Sex.FEMALE;
        return this.createRandom(type, sex);
    }

    /**
     * Crée un personnage aléatoire d'un type et d'un sexe donnés.
     *
     * @param type type de personnage
     * @param sex  sexe
     * @return le personnage créé
     */
    public Resident createRandom(ResidentType type, Sex sex) {
        List<String> names = sex == Sex.MALE ? MALE_NAMES : FEMALE_NAMES;
        String name = names.get(this.random.nextInt(names.size()));
        int age = switch (type) {
            case VISITING_CHILD -> 4 + this.random.nextInt(8);
            case WEREWOLF -> 2 + this.random.nextInt(6);
            case REINDEER -> 1 + this.random.nextInt(15);
            case LIVING_SNOWMAN -> this.random.nextInt(3);
            default -> 20 + this.random.nextInt(300);
        };
        if (type == ResidentType.WEREWOLF) {
            int strength = 20 + this.random.nextInt(Werewolf.MAX_STRENGTH - 19);
            int impetuosity = this.random.nextInt(Werewolf.MAX_IMPETUOSITY + 1);
            return new Werewolf(name, sex, age, strength, impetuosity);
        }
        return create(type, name, sex, age);
    }
}
