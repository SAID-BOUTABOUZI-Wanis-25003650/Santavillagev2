package fr.univamu.iut.santavillage.simulation.event;

import java.util.List;

import fr.univamu.iut.santavillage.model.village.Village;

/**
 * Fait évoluer la colonie de lycanthropes (meutes, saison des amours,
 * hiérarchie, vieillissement, hurlements, transformations).
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public class ColonyEvent implements SimulationEvent {

    @Override
    public List<String> apply(Village village, EventContext context) {
        return village.getColony().evolve(context.day(), context.random());
    }
}
