package fr.univamu.iut.santavillage.model.werewolf;

import java.util.Objects;

import fr.univamu.iut.santavillage.model.resident.Werewolf;

/**
 * Hurlement de domination adressé à un autre lycanthrope.
 *
 * @param emitter lycanthrope dominant
 * @param target  lycanthrope visé
 * @author DAMEZ Jean
 */
public record DominationHowl(Werewolf emitter, Werewolf target) implements Howl {

    /**
     * Valide les composantes.
     *
     * @param emitter lycanthrope dominant
     * @param target  lycanthrope visé
     */
    public DominationHowl {
        Objects.requireNonNull(emitter);
        Objects.requireNonNull(target);
    }

    @Override
    public String kind() {
        return "domination";
    }

    @Override
    public String describe() {
        return Howl.super.describe() + " envers " + this.target.getName();
    }
}
