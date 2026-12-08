package fr.univamu.iut.santavillage.model.resident;

import fr.univamu.iut.santavillage.exception.ActionNotAllowedException;

/**
 * Être fantastique (lutins, fées de Noël, lycanthropes, bonshommes de neige
 * vivants, esprits du Nord) capable de se comporter comme tel.
 *
 * @author Wanis Said Boutabouzi
 */
public interface FantasticBeing {

    /**
     * Fait se comporter le personnage en être fantastique, ce qui augmente
     * sa magie de Noël.
     *
     * @return description du comportement fantastique adopté
     * @throws ActionNotAllowedException si le personnage se repose ou n'est plus actif
     */
    String behaveFantastically() throws ActionNotAllowedException;
}
