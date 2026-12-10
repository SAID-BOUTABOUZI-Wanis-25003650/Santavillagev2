package fr.univamu.iut.santavillage.model.resident;

/**
 * Types de personnages pouvant être créés par la {@link ResidentFactory}.
 *
 * @author Wanis Said Boutabouzi
 */
public enum ResidentType {

    /**
     * Lutin.
     */
    ELF("lutin", true),
    /**
     * Elfe postier.
     */
    POSTAL_ELF("elfe postier", true),
    /**
     * Fée de Noël.
     */
    CHRISTMAS_FAIRY("fée de Noël", true),
    /**
     * Enfant visiteur.
     */
    VISITING_CHILD("enfant visiteur", true),
    /**
     * Renne.
     */
    REINDEER("renne", false),
    /**
     * Lycanthrope.
     */
    WEREWOLF("lycanthrope", false),
    /**
     * Bonhomme de neige vivant.
     */
    LIVING_SNOWMAN("bonhomme de neige vivant", false),
    /**
     * Esprit du Nord.
     */
    NORTHERN_SPIRIT("esprit du Nord", false);

    private final String label;
    private final boolean humanoid;

    ResidentType(String label, boolean humanoid) {
        this.label = label;
        this.humanoid = humanoid;
    }

    /**
     * @return {@code true} si ce type est un humanoïde
     */
    public boolean isHumanoid() {
        return this.humanoid;
    }

    /**
     * Détermine le type d'un personnage existant.
     *
     * @param resident personnage
     * @return son type
     */
    public static ResidentType of(Resident resident) {
        // Filtrage par motif exhaustif : le compilateur vérifie que tous les sous-types scellés sont traités.
        return switch (resident) {
            case Elf elf -> ELF;
            case PostalElf postalElf -> POSTAL_ELF;
            case ChristmasFairy fairy -> CHRISTMAS_FAIRY;
            case VisitingChild child -> VISITING_CHILD;
            case Reindeer reindeer -> REINDEER;
            case Werewolf werewolf -> WEREWOLF;
            case LivingSnowman snowman -> LIVING_SNOWMAN;
            case NorthernSpirit spirit -> NORTHERN_SPIRIT;
        };
    }

    @Override
    public String toString() {
        return this.label;
    }
}
