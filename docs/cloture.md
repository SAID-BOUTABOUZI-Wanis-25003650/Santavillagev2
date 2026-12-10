# Clôture du projet — Village du Père Noël

## 1. Synthèse

L'application livrée couvre l'intégralité des spécifications des TD3 et TD4, réunies dans un même
modèle : les lycanthropes du village vivent en meutes dans ses enclos. Elle se joue en ligne de
commande (menu exigé par le sujet) ou avec une interface graphique Swing. La simulation est équilibrée :
sans intervention, la partie est perdue ; une gestion attentive permet de lancer la tournée du Père Noël.

| Indicateur | Valeur |
|---|---|
| Lignes de code Java (sources + tests) | environ 10 200 |
| Tests unitaires JUnit 5 | 175, tous au vert |
| Couverture JaCoCo (instructions) | environ 93 % |
| Pull requests | 8 (une par fonctionnalité, intégration continue verte) |
| Issues GitHub | 8 (une par fonctionnalité) |

## 2. Bilan technique

- **Modèle** : hiérarchie scellée des personnages, bâtiments génériques à règles d'admission, réserves
  synchronisées, meutes avec domination, couple α, ω, solitaires, reproduction et hurlements.
- **Langage** : types scellés et `switch` exhaustifs (le compilateur vérifie que toutes les espèces et
  tous les hurlements sont traités), *records* (hurlements, couple α, comptes rendus), généricité,
  interfaces fonctionnelles, *streams*, `Optional`.
- **Modèles de conception** : patron de méthode, stratégie, observateur, singleton, fabrique, monteur,
  façade, commande, adaptateur.
- **Concurrence** : activités des bâtiments en parallèle (pool de threads, générateurs aléatoires
  indépendants), horloge temps réel dans un thread dédié, interface Swing alimentée par `invokeLater`.
- **Qualité** : convention de nommage en anglais, Javadoc complète (sans avertissement), intégration
  continue GitHub Actions, tests déterministes (graines fixes), test d'invariants sur 300 unités de temps.

## 3. Problèmes rencontrés et solutions

| Problème | Solution |
|---|---|
| Les sous-classes permises d'une classe scellée doivent être dans le même paquetage hors module nommé : `Werewolf` ne pouvait pas vivre dans `model.werewolf`. | `Werewolf` reste dans `model.resident` ; tout ce qui concerne la meute (rangs, couple, hurlements, colonie) est dans `model.werewolf`. |
| Le test de simulation longue de la colonie a révélé un mâle α devenu vieux qui empêchait de reconstituer le couple (exception). | La reconstitution ne retient plus qu'un mâle α **adulte**, et tout autre mâle α est rétrogradé en β. |
| Premières mesures d'équilibrage : la magie s'effondrait même avec une bonne gestion. Une analyse personnage par personnage a montré que les enclos des meutes, jamais vides, ne pouvaient jamais être nettoyés, et que la saleté vidait la magie des loups. | La saleté n'affecte plus que les humanoïdes ; les meutes chassent pour se nourrir ; les livraisons de nourriture ont été augmentées. |
| Sans rien faire, la magie montait en début de partie aussi vite qu'avec une bonne gestion (personnages placés au travail dès le départ). | Besoins initiaux variés, et 20 unités de temps de préparation avant que la tournée puisse partir. |
| L'invitation d'enfants (dont la magie compte double) permettait de gagner en quelques tours. | Fonctionnalité retirée. |
| Après modification de constantes, des tests échouaient sans raison apparente : les constantes `static final` étaient recopiées dans les classes de test déjà compilées. | Recompilation complète (`mvn clean verify`), systématique en intégration continue. |

## 4. Écarts avec les prévisions

- **Prévu puis retiré** : l'invitation de nouveaux enfants visiteurs (voir ci-dessus).
- **Ajouté** : construction de bâtiments, niveaux de difficulté, graine de partie rejouable, horloge
  temps réel, interface graphique, chasse des meutes.
- **Interprétations du sujet** (documentées dans l'étude de conception) : hiérarchies mâle et femelle
  distinctes ; dominer un ω réussit toujours sans échange de rang ; un lycanthrope sous forme humaine
  n'accède aux lieux des humanoïdes que s'il est solitaire ; examiner un bâtiment coûte une action, les
  autres affichages sont gratuits.

## 5. Mesures d'amélioration

- Sauvegarde et chargement d'une partie (sérialisation JSON).
- Scénarios de village configurables (fichier de description) et éditeur de village dans l'interface.
- Tests de l'interface graphique automatisés (AssertJ Swing) et analyse statique (Checkstyle, SpotBugs)
  dans l'intégration continue.
- Statistiques de fin de partie (courbe de magie, personnages perdus) et tableau des scores.
- Saison des amours et durée des transformations paramétrables par difficulté.
