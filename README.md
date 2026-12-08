# Village du Père Noël

Projet de *Qualité de développement* — BUT Informatique, semestre 3, IUT d'Aix-Marseille.

Simulation en Java du **village du Père Noël** (TD3 : Java, cas pratique) intégrant une
**colonie de lycanthropes** (TD4 : Algorithmique « avancée »). Le joueur dirige le Père Noël :
il doit faire monter la magie de Noël du village pour lancer la tournée, en nourrissant,
en faisant reposer et en occupant lutins, elfes postiers, fées, enfants, rennes, lycanthropes,
bonshommes de neige et esprits du Nord. S'il ne fait rien, la magie s'éteint et Noël est annulé.

## Équipe

| Nom | Prénom | Rôle |
|-----|--------|------|
| DAMEZ | Jean | Père Noël, colonie de lycanthropes (TD4) |
| SAID BOUTABOUZI | Wanis | Personnages et nourriture |
| *à compléter* | Tasnim | Bâtiments |

Le village, la simulation, les interfaces (console et Swing), les tests et la documentation ont été
réalisés ensemble.

## Prérequis

- Java **21** ou plus récent (types scellés, `switch` par motifs, *records*)
- Maven 3.9 ou plus récent (ou Eclipse avec m2e)

## Compiler, tester, lancer

```bash
mvn verify                      # compilation + 171 tests JUnit 5 + rapport JaCoCo
mvn javadoc:javadoc             # Javadoc dans target/reports/apidocs
mvn package -DskipTests         # jar exécutable dans target/
java -jar target/pere-noel-1.0.0.jar             # mode console
java -jar target/pere-noel-1.0.0.jar --gui       # interface graphique Swing
```

Options : `--difficulty=easy|normal|hard` (sinon demandée au lancement), `--seed=N` pour rejouer
exactement la même partie.

- Rapport de couverture : `target/site/jacoco/index.html` (environ 94 % des instructions)
- Intégration continue : GitHub Actions (`.github/workflows/ci.yml`) à chaque *push* et *pull request*,
  avec publication du rapport JaCoCo et de la Javadoc en artefacts.

## Importer dans Eclipse

*File → Import… → Existing Projects into Workspace*, puis sélectionner le dossier du projet
(les fichiers `.project`, `.classpath` et `.settings/` sont fournis, nature Maven).
Lancer `fr.univamu.iut.santavillage.App` (arguments facultatifs : `--gui`).

## Règles du jeu en bref

- Chaque **unité de temps** (1 h simulée) : événements aléatoires (faim, fatigue, saleté, livraisons de
  nourriture, sons, farces, rencontres funèbres, vie de la colonie), puis activités automatiques de
  chaque bâtiment exécutées **en parallèle**, puis évolution naturelle des personnages.
- Le Père Noël dispose d'un **nombre limité d'actions** par unité de temps (6 / 4 / 3 selon la
  difficulté) : examiner un bâtiment, faire entretenir un bâtiment sale et vide, transférer un
  personnage, construire un bâtiment. Les affichages sont gratuits.
- **Victoire** : la magie de Noël totale atteint le seuil de la tournée (après 20 unités de préparation).
  **Défaite** : elle tombe sous le seuil de défaite ou il ne reste plus aucun humanoïde.

Voir le [manuel d'utilisation](docs/manuel-utilisation.md) pour des scénarios pas à pas.

## Organisation du dépôt

```
src/main/java/fr/univamu/iut/santavillage/
├── App.java                 point d'entrée (console / --gui)
├── exception/               exceptions métier (VillageException et sous-classes)
├── model/
│   ├── food/                nourriture
│   ├── resident/            personnages (hiérarchie scellée), fabrique
│   ├── building/            bâtiments, réserves, tour de l'horloge
│   ├── werewolf/            meutes, rangs, couple α, hurlements, colonie (TD4)
│   └── village/             village, Père Noël, monteur
├── simulation/              moteur, horloge (thread), difficulté, façade de partie
│   └── event/               événements aléatoires (stratégies)
├── ui/console/              menu en ligne de commande
├── ui/gui/                  interface Swing
└── util/                    tirages aléatoires, algorithmes de tri
src/test/java/…              tests JUnit 5 (même arborescence)
docs/                        conception, manuel, clôture, sources
```

## Concepts Java demandés par le sujet

| Exigence | Où la trouver |
|----------|---------------|
| Héritage | `Resident` → `Humanoid` / `Creature` → espèces ; `Building` → `ResidentBuilding` → bâtiments |
| Classes abstraites | `Resident`, `Humanoid`, `Creature`, `Building`, `ResidentBuilding`, `NonHostingBuilding` |
| Interfaces | `Worker`, `Entertainable`, `FantasticBeing`, `HowlListener`, `SortAlgorithm`, `SimulationEvent`, `SimulationListener` |
| Généricité | `ResidentBuilding<T extends Resident>`, `SortAlgorithm.sort<T>`, `Village.getBuildingsOfType<B>`, `RandomPicker.pick<T>` |
| Types scellés | `sealed class Resident / Humanoid / Creature`, `sealed interface Howl` (+ `switch` exhaustifs) |
| Collections et itérateurs | `ArrayList` (partout), `EnumMap` (réserves, dangerosité), `HashMap` (meutes par enclos), `LinkedHashMap` (menu), `ArrayDeque` (historique), `CopyOnWriteArrayList` (observateurs) ; `Iterator.remove()` dans `ResidentBuilding.runActivities`, `ListIterator.set()` dans `MergeSort`, `Pack implements Iterable` |
| Exceptions | `VillageException` et 7 sous-classes métier, toutes vérifiées |
| Modèles de conception | Singleton (`Santa`), Fabrique (`ResidentFactory`, `BuildingType`), Monteur (`VillageBuilder`), Patron de méthode (`ResidentBuilding`, `Resident.performOwnActivity`), Stratégie (`SortAlgorithm`, `SimulationEvent`), Observateur (`HowlListener`, `SimulationListener`), Façade (`SantaVillageGame`), Commande (menu console), Adaptateur (`ResidentTableModel`) |
| Threads | `ExecutorService` (activités des bâtiments en parallèle), `ScheduledExecutorService` (horloge temps réel), méthodes `synchronized` (réserves, horloge), `javax.swing.Timer` |
| Algorithme de tri | `MergeSort` (tri fusion, stable, O(n log n)) et `QuickSort` (tri rapide en place) |

## Documentation

- [Étude de conception](docs/conception.md) — spécification fonctionnelle et technique
- [Manuel d'utilisation](docs/manuel-utilisation.md) — scénarios pas à pas
- [Clôture du projet](docs/cloture.md) — synthèse, bilan, problèmes, écarts, améliorations
- [Sources](docs/sources.md)
- Javadoc : `mvn javadoc:javadoc` puis ouvrir `target/reports/apidocs/index.html`

## Gestion de projet

Suivi dans les *GitHub Issues* du dépôt (une issue par fonctionnalité, jalon « Rendu du 10 décembre »).
Chaque fonctionnalité est développée sur une branche `feature/…` et intégrée par *pull request*
relue, validée par l'intégration continue puis fusionnée.

## Livraison

`scripts/livraison.sh "Nom1 Prénom1" "Nom2 Prénom2" "Nom3 Prénom3"` génère l'archive ZIP à déposer
sur AMeTICE (sources, tests, projet Eclipse, documentation et Javadoc).
