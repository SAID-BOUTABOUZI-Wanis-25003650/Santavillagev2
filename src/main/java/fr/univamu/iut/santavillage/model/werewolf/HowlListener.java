package fr.univamu.iut.santavillage.model.werewolf;

import java.util.Optional;

/**
 * Observateur des hurlements (modèle de conception <em>Observateur</em>) :
 * la colonie diffuse chaque hurlement à tous ses lycanthropes, qui peuvent
 * y répondre.
 *
 * @author DAMEZ Jean
 */
@FunctionalInterface
public interface HowlListener {

    /**
     * Réagit à un hurlement entendu.
     *
     * @param howl hurlement entendu
     * @return le hurlement émis en réponse, s'il y en a un
     */
    Optional<Howl> hear(Howl howl);
}
