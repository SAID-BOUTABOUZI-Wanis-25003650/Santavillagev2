package fr.univamu.iut.santavillage.model.werewolf;

import fr.univamu.iut.santavillage.model.resident.Werewolf;

/**
 * Hurlement émis par un lycanthrope. La hiérarchie est scellée : les types
 * de hurlements sont connus et traités exhaustivement par filtrage par motif.
 *
 * @author DAMEZ Jean
 */
public sealed interface Howl permits BelongingHowl, DominationHowl, SubmissionHowl, AggressionHowl {

    /**
     * @return le lycanthrope ayant émis le hurlement
     */
    Werewolf emitter();

    /**
     * @return le libellé du type de hurlement
     */
    String kind();

    /**
     * @return les caractéristiques du hurlement
     */
    default String describe() {
        return "Hurlement de " + this.kind() + " émis par " + this.emitter().getName();
    }
}
