package fr.univamu.iut.santavillage.model.werewolf;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

import fr.univamu.iut.santavillage.model.resident.Sex;
import fr.univamu.iut.santavillage.model.resident.Werewolf;

/**
 * Couple α d'une meute : seul couple légitime, ayant le droit de se reproduire.
 *
 * @param male   mâle α
 * @param female femelle α
 * @author DAMEZ Jean
 */
public record AlphaCouple(Werewolf male, Werewolf female) {

    /**
     * Taille minimale d'une portée.
     */
    public static final int MIN_LITTER = 1;
    /**
     * Taille maximale d'une portée.
     */
    public static final int MAX_LITTER = 7;

    /**
     * Valide la composition du couple.
     *
     * @param male   mâle α
     * @param female femelle α
     */
    public AlphaCouple {
        Objects.requireNonNull(male, "Le mâle α est obligatoire.");
        Objects.requireNonNull(female, "La femelle α est obligatoire.");
        if (male.getSex() != Sex.MALE || female.getSex() != Sex.FEMALE) {
            throw new IllegalArgumentException("Un couple α est composé d'un mâle et d'une femelle.");
        }
    }

    /**
     * Réalise une reproduction : une portée de 1 à 7 jeunes lycanthropes.
     * Leur force dépend de celle des parents.
     *
     * @param random générateur aléatoire
     * @return les nouveau-nés (sans meute ni rang)
     */
    public List<Werewolf> reproduce(RandomGenerator random) {
        int litterSize = MIN_LITTER + random.nextInt(MAX_LITTER - MIN_LITTER + 1);
        int parentsStrength = (this.male.getStrength() + this.female.getStrength()) / 2;
        List<Werewolf> litter = new ArrayList<>(litterSize);
        for (int index = 1; index <= litterSize; index++) {
            Sex sex = random.nextBoolean() ? Sex.MALE : Sex.FEMALE;
            int strength = Math.max(1, Math.min(Werewolf.MAX_STRENGTH,
                    parentsStrength / 2 + random.nextInt(parentsStrength / 2 + 1)));
            int impetuosity = random.nextInt(Werewolf.MAX_IMPETUOSITY + 1);
            String name = "Louveteau " + index + " de " + this.male.getName() + " et " + this.female.getName();
            litter.add(new Werewolf(name, sex, 0, strength, impetuosity));
        }
        return litter;
    }

    /**
     * @return les caractéristiques du couple
     */
    public String describe() {
        return "Couple α : " + this.male.getName() + " (force " + this.male.getStrength() + ", niveau " + this.male.getLevel()
                + ") et " + this.female.getName() + " (force " + this.female.getStrength() + ", niveau " + this.female.getLevel() + ")";
    }
}
