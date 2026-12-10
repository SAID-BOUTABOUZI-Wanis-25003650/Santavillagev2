package fr.univamu.iut.santavillage.model.werewolf;

import java.util.Objects;

import fr.univamu.iut.santavillage.model.resident.Werewolf;

/**
 * Hurlement d'appartenance à une meute. Une réponse n'appelle pas d'autre réponse.
 *
 * @param emitter lycanthrope émetteur
 * @param pack    meute revendiquée
 * @param reply   {@code true} s'il s'agit d'une réponse à un autre hurlement
 * @author DAMEZ Jean
 */
public record BelongingHowl(Werewolf emitter, Pack pack, boolean reply) implements Howl {

    /**
     * Valide les composantes.
     *
     * @param emitter lycanthrope émetteur
     * @param pack    meute revendiquée
     * @param reply   indicateur de réponse
     */
    public BelongingHowl {
        Objects.requireNonNull(emitter);
        Objects.requireNonNull(pack);
    }

    @Override
    public String kind() {
        return "meute";
    }

    @Override
    public String describe() {
        return Howl.super.describe() + " (" + this.pack.getName() + (this.reply ? ", en réponse" : "") + ")";
    }
}
