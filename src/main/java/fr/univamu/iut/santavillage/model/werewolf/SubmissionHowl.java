package fr.univamu.iut.santavillage.model.werewolf;

import java.util.Objects;

import fr.univamu.iut.santavillage.model.resident.Werewolf;

/**
 * Hurlement de soumission, en réponse à une domination.
 *
 * @param emitter   lycanthrope qui se soumet
 * @param dominator lycanthrope dominant
 * @author DAMEZ Jean
 */
public record SubmissionHowl(Werewolf emitter, Werewolf dominator) implements Howl {

    /**
     * Valide les composantes.
     *
     * @param emitter   lycanthrope qui se soumet
     * @param dominator lycanthrope dominant
     */
    public SubmissionHowl {
        Objects.requireNonNull(emitter);
        Objects.requireNonNull(dominator);
    }

    @Override
    public String kind() {
        return "soumission";
    }

    @Override
    public String describe() {
        return Howl.super.describe() + " envers " + this.dominator.getName();
    }
}
