package fr.univamu.iut.santavillage.model.resident;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;

/**
 * Personnage capable de travailler (lutins, elfes postiers, fées de Noël).
 *
 * @author Wanis Said Boutabouzi
 */
public interface Worker {

    /**
     * Fait travailler le personnage, ce qui augmente sa magie de Noël.
     *
     * @throws ActionNotAllowedException si le personnage se repose ou n'est plus actif
     */
    void work() throws ActionNotAllowedException;
}
