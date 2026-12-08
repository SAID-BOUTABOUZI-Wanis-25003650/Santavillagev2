package fr.univamu.iut.santavillage.model.resident;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;

/**
 * Personnage capable de se divertir (lutins, enfants visiteurs).
 *
 * @author Wanis Said Boutabouzi
 */
public interface Entertainable {

    /**
     * Fait se divertir le personnage, ce qui augmente sa magie de Noël.
     *
     * @throws ActionNotAllowedException si le personnage se repose ou n'est plus actif
     */
    void haveFun() throws ActionNotAllowedException;
}
