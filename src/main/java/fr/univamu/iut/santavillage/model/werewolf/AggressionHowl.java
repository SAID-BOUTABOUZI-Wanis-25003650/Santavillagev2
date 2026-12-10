package fr.univamu.iut.santavillage.model.werewolf;

import java.util.Objects;

import fr.univamu.iut.santavillage.model.resident.Werewolf;

/**
 * Hurlement d'agressivité, en réponse à une domination ou envers un oméga.
 *
 * @param emitter lycanthrope agressif
 * @param target  lycanthrope visé
 * @author DAMEZ Jean
 */
public record AggressionHowl(Werewolf emitter, Werewolf target) implements Howl {

    /**
     * Valide les composantes.
     *
     * @param emitter lycanthrope agressif
     * @param target  lycanthrope visé
     */
    public AggressionHowl {
        Objects.requireNonNull(emitter);
        Objects.requireNonNull(target);
    }

    @Override
    public String kind() {
        return "agressivité";
    }

    @Override
    public String describe() {
        return Howl.super.describe() + " envers " + this.target.getName();
    }
}
