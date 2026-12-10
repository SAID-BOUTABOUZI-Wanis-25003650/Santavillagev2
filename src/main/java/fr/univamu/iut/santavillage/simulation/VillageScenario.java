package fr.univamu.iut.santavillage.simulation;

import java.util.List;

import fr.univamu.iut.santavillage.exception.VillageException;
import fr.univamu.iut.santavillage.model.building.ClockTower;
import fr.univamu.iut.santavillage.model.building.Confectionery;
import fr.univamu.iut.santavillage.model.building.Dormitory;
import fr.univamu.iut.santavillage.model.building.Enclosure;
import fr.univamu.iut.santavillage.model.building.MagicSchool;
import fr.univamu.iut.santavillage.model.building.Playground;
import fr.univamu.iut.santavillage.model.building.PostOffice;
import fr.univamu.iut.santavillage.model.building.SantaHouse;
import fr.univamu.iut.santavillage.model.building.Storehouse;
import fr.univamu.iut.santavillage.model.building.ToyShop;
import fr.univamu.iut.santavillage.model.building.Workshop;
import fr.univamu.iut.santavillage.model.food.Food;
import fr.univamu.iut.santavillage.model.resident.ChristmasFairy;
import fr.univamu.iut.santavillage.model.resident.Elf;
import fr.univamu.iut.santavillage.model.resident.LivingSnowman;
import fr.univamu.iut.santavillage.model.resident.NorthernSpirit;
import fr.univamu.iut.santavillage.model.resident.PostalElf;
import fr.univamu.iut.santavillage.model.resident.Reindeer;
import fr.univamu.iut.santavillage.model.resident.Resident;
import fr.univamu.iut.santavillage.model.resident.Sex;
import fr.univamu.iut.santavillage.model.resident.VisitingChild;
import fr.univamu.iut.santavillage.model.resident.Werewolf;
import fr.univamu.iut.santavillage.model.village.Village;
import fr.univamu.iut.santavillage.model.village.VillageBuilder;

/**
 * Scénario de départ : un village du Père Noël complet, peuplé et
 * approvisionné, avec une meute de lycanthropes et deux solitaires.
 *
 * @author DAMEZ Jean
 * @author Wanis Said Boutabouzi
 * @author Tasnim Sebri
 */
public final class VillageScenario {

    private VillageScenario() {
        // Classe utilitaire : pas d'instanciation.
    }

    /**
     * Crée le village de départ.
     *
     * @return le village
     * @throws VillageException si la configuration du scénario est incohérente
     */
    public static Village createDefault() throws VillageException {
        Storehouse mainStore = new Storehouse("Grande réserve", 200, 40);
        Storehouse northStore = new Storehouse("Réserve du nord", 120, 25);
        for (Food food : Food.values()) {
            mainStore.store(food, 12);
            northStore.store(food, 6);
        }
        Dormitory maleDorm = new Dormitory("Chalet des Sapins", 160, 10, Sex.MALE);
        Dormitory femaleDorm = new Dormitory("Chalet des Flocons", 160, 10, Sex.FEMALE);
        Enclosure wolfEnclosure = new Enclosure("Enclos des loups", 900, 25, false);
        Enclosure forestEnclosure = new Enclosure("Enclos de la forêt", 700, 15, true);
        Enclosure reindeerEnclosure = new Enclosure("Enclos des rennes", 600, 8, true);
        Enclosure snowField = new Enclosure("Pré enneigé", 400, 6, true);
        Confectionery candyShop = new Confectionery("Confiserie Sucre d'Orge", 150, 10, mainStore);
        Confectionery tearoom = new Confectionery("Salon de thé du Nord", 100, 6, northStore);
        Workshop workshop = new Workshop("Atelier des Jouets", 300, 8);
        PostOffice postOffice = new PostOffice("Bureau de poste polaire", 120, 4);
        MagicSchool school = new MagicSchool("École de magie Aurora", 250, 8);
        ToyShop toyShop = new ToyShop("Boutique Mille Jouets", 140, 8);
        Playground playground = new Playground("Aire de jeux des Neiges", 500, 10);

        return new VillageBuilder()
                .named("Village du Père Noël")
                .withMaxArea(6_000)
                .withMaxCapacity(60)
                .withBuilding(new SantaHouse(300))
                .withBuilding(new ClockTower(50))
                .withBuilding(mainStore)
                .withBuilding(northStore)
                .withBuilding(maleDorm)
                .withBuilding(femaleDorm)
                .withBuilding(wolfEnclosure)
                .withBuilding(forestEnclosure)
                .withBuilding(reindeerEnclosure)
                .withBuilding(snowField)
                .withBuilding(candyShop)
                .withBuilding(tearoom)
                .withBuilding(workshop)
                .withBuilding(postOffice)
                .withBuilding(school)
                .withBuilding(toyShop)
                .withBuilding(playground)
                // Humanoïdes
                .withResident(new Elf("Alabaster", Sex.MALE, 312), workshop)
                .withResident(new Elf("Holly", Sex.FEMALE, 154), workshop)
                .withResident(new Elf("Bushy", Sex.MALE, 205), maleDorm)
                .withResident(new Elf("Pepper", Sex.FEMALE, 98), toyShop)
                .withResident(new PostalElf("Wunorse", Sex.MALE, 260), postOffice)
                .withResident(new PostalElf("Ivy", Sex.FEMALE, 120), postOffice)
                .withResident(new ChristmasFairy("Clochette", Sex.FEMALE, 180), workshop)
                .withResident(new ChristmasFairy("Étoile", Sex.FEMALE, 77), school)
                .withResident(new VisitingChild("Léo", Sex.MALE, 7), toyShop)
                .withResident(new VisitingChild("Inès", Sex.FEMALE, 9), playground)
                .withResident(new VisitingChild("Noé", Sex.MALE, 5), candyShop)
                // Créatures
                .withResident(new Reindeer("Comète", Sex.MALE, 6), reindeerEnclosure)
                .withResident(new Reindeer("Tonnerre", Sex.MALE, 8), reindeerEnclosure)
                .withResident(new Reindeer("Danseuse", Sex.FEMALE, 5), reindeerEnclosure)
                .withResident(new Reindeer("Furie", Sex.FEMALE, 4), reindeerEnclosure)
                .withResident(new LivingSnowman("Givre", Sex.MALE, 1), snowField)
                .withResident(new LivingSnowman("Neige", Sex.FEMALE, 0), snowField)
                .withResident(new NorthernSpirit("Aurore", Sex.FEMALE, 999), school)
                .withResident(new Werewolf("Fenrir", Sex.MALE, 5, 88, 40), wolfEnclosure)
                .withResident(new Werewolf("Akela", Sex.MALE, 4, 72, 55), wolfEnclosure)
                .withResident(new Werewolf("Bleiz", Sex.MALE, 3, 61, 70), wolfEnclosure)
                .withResident(new Werewolf("Chétif", Sex.MALE, 6, 25, 10), wolfEnclosure)
                .withResident(new Werewolf("Raksha", Sex.FEMALE, 5, 80, 30), wolfEnclosure)
                .withResident(new Werewolf("Luna", Sex.FEMALE, 3, 66, 60), wolfEnclosure)
                .withResident(new Werewolf("Sauvage", Sex.MALE, 4, 70, 85), forestEnclosure)
                .build();
    }

    /**
     * Crée le village de départ et fonde sa première meute. Une louve
     * solitaire est ensuite ajoutée à l'enclos des loups : le joueur peut la
     * transférer vers l'enclos de la forêt pour fonder une seconde meute.
     *
     * @return le village prêt à jouer
     * @throws VillageException si la configuration du scénario est incohérente
     */
    public static Village createDefaultWithPacks() throws VillageException {
        Village village = createDefault();
        // Besoins initiaux variés (mais déterministes) : le Père Noël doit agir dès le début.
        List<Resident> residents = village.getAllResidents();
        for (int index = 0; index < residents.size(); index++) {
            residents.get(index).starve(10 + index * 17 % 55);
            residents.get(index).tire(10 + index * 29 % 55);
        }
        village.getColony().foundNewPacks();
        Werewolf wanderer = new Werewolf("Nyx", Sex.FEMALE, 4, 64, 45);
        village.addResident(wanderer, village.findBuilding("Enclos des loups").orElseThrow());
        return village;
    }
}
