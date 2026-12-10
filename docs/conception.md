# Étude de conception — Village du Père Noël

Spécification fonctionnelle et technique de l'application.

## 1. Contexte et objectifs

Le sujet demande une application Java mettant en œuvre les réalisations des TD3 (*Java, cas pratique* :
simulation d'un village du Père Noël) et TD4 (*Algorithmique « avancée »* : simulation d'une colonie de
lycanthropes), en exploitant au mieux l'abstraction et les particularités du langage. Les deux TD sont
réunis dans un seul projet : les lycanthropes du village vivent en meutes dans ses enclos.

Objectifs :

1. modéliser fidèlement les spécifications (personnages, bâtiments, Père Noël, village, meutes) ;
2. simuler l'aspect temporel (événements aléatoires, activités automatiques) ;
3. permettre à l'utilisateur de diriger le Père Noël par un menu (console) et une interface graphique ;
4. rendre la simulation **ludique et équilibrée** (victoire / défaite) ;
5. garantir la qualité : tests unitaires, couverture, intégration continue, documentation.

## 2. Spécification fonctionnelle

### 2.1 Acteur

Un seul acteur humain : le **joueur**, qui incarne le Père Noël.

### 2.2 Cas d'utilisation

| Cas d'utilisation | Coût | Description |
|---|---|---|
| Consulter le village | gratuit | Liste des bâtiments (type, occupation, propreté), superficie, population |
| Consulter les personnages | gratuit | Caractéristiques de tous les personnages, bâtiment par bâtiment |
| Consulter la colonie | gratuit | Meutes (couple α, membres par ordre hiérarchique) et solitaires |
| Consulter le classement | gratuit | Personnages triés par magie de Noël (tri fusion) |
| Examiner un bâtiment | 1 action | Caractéristiques du bâtiment et de ses personnages |
| Demander l'entretien | 1 action | Possible seulement si le bâtiment est sale **et** vide |
| Transférer un personnage | 1 action | Vers un bâtiment qui l'admet et a de la place ; un lycanthrope en meute ne peut pas être déplacé seul |
| Construire un bâtiment | 1 action | Dans la limite de la superficie du village (fonctionnalité supplémentaire) |
| Passer le temps | — | Simule une unité de temps et rend toutes ses actions au Père Noël |

### 2.3 Règles métier principales

**Personnages.** Nom, sexe, âge, faim, fatigue (au repos ou non), magie de Noël ; jauges bornées à
[0, 100]. Ils émettent un son, se déplacent, mangent (pas au repos), se reposent / se remettent en
activité, gagnent ou perdent de la magie. Activités propres : travailler (lutins, elfes postiers,
fées), se divertir (lutins, enfants), se comporter en être fantastique (lutins, fées, lycanthropes,
bonshommes de neige, esprits du Nord) ; chacune fait gagner de la magie (et coûte de la faim et de la
fatigue). La magie des enfants compte double. Un bonhomme de neige fond après plus de 3 unités de temps
consécutives en intérieur. Les lutins deviennent temporairement farceurs ; une farce fait gagner un peu
de magie aux humanoïdes qui ne travaillent pas et en fait perdre aux créatures ; ceux qui dorment ne la
voient pas. Un personnage affamé ou
épuisé (≥ 80) perd de la magie à chaque unité de temps.

**Rencontres funèbres.** Dans un bâtiment où se côtoient humanoïdes et créatures éveillées, un humanoïde
peut être dévoré ; la probabilité est triplée s'il se repose, augmentée s'il est bruyant, et dépend de
l'espèce du prédateur (les lycanthropes sont de loin les plus dangereux). Les humanoïdes témoins
éveillés perdent 20 points de magie (ceux qui dorment n'assistent pas à la scène).

**Bâtiments.** Superficie, capacité, propreté (mauvais / correct / bon), personnages présents. Règles
d'admission : dortoirs non mixtes pour humanoïdes ; enclos d'un seul type de créature (ouverts ou non) ;
confiseries pour tous (elles puisent dans une réserve) ; ateliers pour lutins et fées ; bureaux de poste
pour elfes postiers ; écoles de magie pour les êtres fantastiques ; boutiques de jouets interdites aux
créatures ; aires de jeux ouvertes (divertissement et comportement fantastique, salissure deux fois
plus rapide). La maison du Père Noël, la tour de l'horloge (magie totale et heure) et les réserves
(stock limité par sorte de nourriture, sans entretien) n'accueillent personne. Un personnage présent
effectue automatiquement les activités du bâtiment. Un humanoïde dans un bâtiment sale perd de la magie.

**Lycanthropes (TD4).** Catégorie d'âge (jeune < 2 ans ≤ adulte < 8 ans ≤ vieux), force, facteur de
domination, rang grec (α … ω), niveau calculé, impétuosité, meute. Une seule meute par enclos,
éventuellement accompagnée de solitaires.

- *Domination* : on ne cherche à dominer qu'un congénère du même sexe (hiérarchies mâle et femelle
  distinctes), jamais la femelle α, et seulement si on le juge inférieur ou égal en force — l'impétuosité
  fait sous-estimer l'adversaire jusqu'à moitié. Si le niveau de l'agresseur est supérieur ou si la cible
  est ω, la domination réussit : l'agresseur gagne un point de domination, la cible en perd un et ils
  échangent leurs rangs (sauf avec un ω). Sinon la cible se montre agressive et l'agresseur perd un point.
- *Couple α* : à la création, mâle et femelle adultes les plus forts. Si le mâle α est dominé (seul un
  adulte peut le défier), un nouveau couple se forme avec la femelle adulte de plus haut niveau ; une
  femelle déchue prend le rang de son ancien conjoint.
- *Perte de rang naturelle* sous un facteur de domination de −2, sauf pour le dernier de son sexe à ce rang.
- *ω* : adultes dont la force est inférieure à 60 % de la moyenne de la meute.
- *Solitaires* : de temps en temps, les ω et les prétendants α vaincus quittent la meute ; un mâle et une
  femelle adultes solitaires réunis dans un enclos sans meute fondent une nouvelle meute.
- *Reproduction* : à la saison des amours (1 jour sur 6), une portée de 1 à 7 jeunes γ (β s'il n'y a pas
  de β), dans la limite de la place de l'enclos.
- *Hurlements* : appartenance (les membres de la meute répondent, les membres impétueux des autres meutes
  aussi ; une réponse n'appelle pas de réponse), domination, soumission, agressivité.
- *Transformation en humain* : pendant 2 unités de temps ; possibilité, d'autant plus grande que le niveau
  est faible (5 % à 40 %), de quitter définitivement le village. Sous forme humaine, un solitaire peut se
  rendre dans les lieux réservés aux humanoïdes.
- Les meutes **chassent** pour se nourrir (plus efficacement qu'un solitaire).

**Simulation et fin de partie.** Une unité de temps = 1 h simulée ; en parallèle, une horloge temps réel
fait avancer la tour d'une minute par seconde. Seuils relatifs à la magie initiale :

| Difficulté | Actions / unité | Défaite si magie ≤ | Tournée si magie ≥ (après 20 unités) |
|---|---|---|---|
| facile | 6 | 50 % | 112 % |
| normal | 4 | 60 % | 120 % |
| difficile | 3 | 70 % | 127 % |

## 3. Spécification technique

### 3.1 Choix techniques

- **Java 21** : types scellés, `switch` par motifs avec gardes, *records*, `RandomGenerator` / `SplittableRandom`.
- **Maven** (build, dépendances), **JUnit 5** (tests, tests paramétrés), **JaCoCo** (couverture),
  **GitHub Actions** (intégration continue), **Swing** (interface graphique), projet **Eclipse** (m2e).
- Aucune dépendance d'exécution externe.

### 3.2 Architecture en paquetages

```mermaid
flowchart LR
    ui_console[ui.console] --> simulation
    ui_gui[ui.gui] --> simulation
    simulation --> event[simulation.event]
    simulation --> village[model.village]
    event --> village
    village --> building[model.building]
    village --> werewolf[model.werewolf]
    werewolf --> resident[model.resident]
    building --> resident
    resident --> food[model.food]
    werewolf --> sort[util.sort]
    model --> exception
```

Le modèle ne dépend jamais de la simulation ni des interfaces : les interfaces utilisateur passent
uniquement par la façade `SantaVillageGame` et observent la simulation (`SimulationListener`).

### 3.3 Diagramme de classes (simplifié)

```mermaid
classDiagram
    direction TB
    class Resident {
        <<sealed, abstract>>
        -name, sex, age
        -hunger, fatigue, christmasMagic
        +makeSound() String
        +eat(Food)
        +rest() / wakeUp()
        +passTime()
        #performOwnActivity(Activity, int)
    }
    class Humanoid { <<sealed, abstract>> }
    class Creature { <<sealed, abstract>> }
    Resident <|-- Humanoid
    Resident <|-- Creature
    Humanoid <|-- Elf
    Humanoid <|-- PostalElf
    Humanoid <|-- ChristmasFairy
    Humanoid <|-- VisitingChild
    Creature <|-- Reindeer
    Creature <|-- Werewolf
    Creature <|-- LivingSnowman
    Creature <|-- NorthernSpirit
    class Worker { <<interface>> +work() }
    class Entertainable { <<interface>> +haveFun() }
    class FantasticBeing { <<interface>> +behaveFantastically() }
    Worker <|.. Elf
    Worker <|.. PostalElf
    Worker <|.. ChristmasFairy
    Entertainable <|.. Elf
    Entertainable <|.. VisitingChild
    FantasticBeing <|.. Elf
    FantasticBeing <|.. ChristmasFairy
    FantasticBeing <|.. Werewolf
    FantasticBeing <|.. LivingSnowman
    FantasticBeing <|.. NorthernSpirit

    class Building {
        <<abstract>>
        -area, capacity, cleanliness, open
        +welcome(Resident)
        +maintain()
        +runActivities(RandomGenerator) List~String~
    }
    class ResidentBuilding~T extends Resident~ {
        <<abstract>>
        -List~T~ residents
        #isAllowed(T) boolean
        #performActivity(T, List~String~)
    }
    Building <|-- ResidentBuilding
    Building <|-- NonHostingBuilding
    NonHostingBuilding <|-- SantaHouse
    NonHostingBuilding <|-- ClockTower
    NonHostingBuilding <|-- Storehouse
    ResidentBuilding <|-- Dormitory
    ResidentBuilding <|-- Enclosure
    ResidentBuilding <|-- Confectionery
    ResidentBuilding <|-- Workshop
    ResidentBuilding <|-- PostOffice
    ResidentBuilding <|-- MagicSchool
    ResidentBuilding <|-- ToyShop
    ResidentBuilding <|-- Playground
    Confectionery --> Storehouse : puise dans

    class Pack {
        -List~Werewolf~ members
        -AlphaCouple alphaCouple
        +createHierarchy(Collection)
        +attemptDomination(Werewolf, Werewolf, List~Howl~)
        +reproduce(RandomGenerator)
    }
    class AlphaCouple { <<record>> male, female }
    class Howl { <<sealed interface>> }
    class Colony { -Map~Enclosure, Pack~ +evolve(int, RandomGenerator) +broadcast(Howl) }
    Pack o-- Werewolf
    Pack --> AlphaCouple
    Pack --> Enclosure : territoire
    Colony o-- Pack
    Werewolf ..|> HowlListener

    class Village { -List~Building~ buildings +getTotalMagic() }
    class Santa { <<enum singleton>> +examine() +requestMaintenance() +transfer() }
    Village o-- Building
    Village --> Santa
    Village --> Colony

    class SimulationEngine { +step() TurnReport }
    class SantaVillageGame { <<façade>> }
    SantaVillageGame --> SimulationEngine
    SantaVillageGame --> ActionBudget
    SimulationEngine --> SimulationEvent
    SimulationEngine --> SimulationListener
```

### 3.4 Modèles de conception

| Modèle | Classes | Justification |
|---|---|---|
| Patron de méthode | `ResidentBuilding.runActivities` / `performActivity`, `Resident.performOwnActivity` | Parcours commun (retrait des disparus, fonte, saleté, enfants) et activité propre à chaque bâtiment |
| Stratégie | `SortAlgorithm` (`MergeSort`, `QuickSort`), `SimulationEvent` | Algorithmes / événements interchangeables et testables isolément |
| Observateur | `HowlListener`, `SimulationListener` | Diffusion des hurlements à toute la colonie ; mise à jour des interfaces sans couplage |
| Singleton | `Santa` (énumération) | Il n'y a qu'un seul Père Noël ; l'énumération garantit l'unicité même en sérialisation |
| Fabrique | `ResidentFactory`, `BuildingType.create` | Centralise l'instanciation des espèces et des bâtiments |
| Monteur | `VillageBuilder` | Construction lisible et validée d'un village complet |
| Façade | `SantaVillageGame` | Point d'entrée unique des interfaces, contrôle du budget d'actions |
| Commande | `ConsoleUI.MenuCommand` | Chaque entrée de menu associe libellé, coût et action |
| Adaptateur | `ResidentTableModel` | Expose les personnages au composant `JTable` |

### 3.5 Algorithmes et complexité

- **Tri fusion** (`MergeSort`) : stable, O(n log n) en temps dans tous les cas, O(n) en mémoire. Utilisé
  pour la hiérarchie des meutes (niveau décroissant) et le classement des personnages.
- **Tri rapide** (`QuickSort`) : en place, O(n log n) en moyenne ; récursion sur la plus petite partition
  pour borner la pile à O(log n).
- **Création de hiérarchie** : O(n log n) (tri par sexe), puis attribution des rangs par paires.
- **Diffusion d'un hurlement** : O(L) où L est le nombre de lycanthropes (une seule vague de réponses).
- **Unité de temps** : O(P + B) où P est le nombre de personnages et B le nombre de bâtiments ; les
  activités des bâtiments sont réparties sur un pool de threads.

### 3.6 Concurrence

- Les activités de chaque bâtiment sont des tâches `Callable` exécutées par un `ExecutorService` ; chaque
  tâche reçoit son propre `SplittableRandom` (issu de `split()`), ce qui évite la contention et garde la
  simulation reproductible à graine égale. Un personnage n'est que dans un bâtiment à la fois ; la seule
  ressource partagée, la réserve, a des méthodes `synchronized`.
- L'horloge temps réel est un `ScheduledExecutorService` à fil démon ; la tour de l'horloge est synchronisée.
- L'interface Swing reçoit les comptes rendus via `SwingUtilities.invokeLater`.

### 3.7 Gestion des erreurs

Toutes les erreurs métier sont des exceptions **vérifiées** dérivant de `VillageException`
(`ActionNotAllowedException`, `EntryRefusedException`, `BuildingFullException`,
`MaintenanceNotPossibleException`, `OutOfStockException`, `ActionLimitReachedException`,
`ResidentNotFoundException`). Les erreurs de programmation (arguments invalides) lèvent
`IllegalArgumentException` / `NullPointerException`. Une action refusée ne consomme pas d'action du
Père Noël, et un transfert refusé laisse le personnage à sa place.

### 3.8 Stratégie de tests

- 175 tests JUnit 5 (dont tests paramétrés) couvrant chaque paquetage ; couverture JaCoCo ≈ 93 %.
- Générateurs aléatoires injectés (graines fixes) pour des tests déterministes.
- Test de simulation longue de la colonie (300 unités) vérifiant les invariants (un seul α par sexe,
  membres vivants et présents dans l'enclos de la meute).
- Tests d'acceptation (`UserScenariosTest`) reprenant les scénarios du manuel d'utilisation.
- Interface console testée par saisie scriptée ; la fenêtre Swing est testée quand un écran est disponible.

### 3.9 Équilibrage

L'équilibrage a été mesuré par des parties automatiques (40 graines par configuration) : sans
intervention du Père Noël, la partie est toujours perdue ; avec une stratégie simple (nourrir, faire
reposer, renvoyer au travail, entretenir), elle est gagnée 40/40 en facile, 37/40 en normal et 26/40 en
difficile.
