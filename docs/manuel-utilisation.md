# Manuel d'utilisation — Village du Père Noël

## 1. Installation et lancement

Prérequis : Java 21 et Maven (voir le [lisez-moi](../README.md)).

```bash
mvn package -DskipTests
java -jar target/pere-noel-1.0.0.jar          # menu en ligne de commande
java -jar target/pere-noel-1.0.0.jar --gui    # interface graphique
```

Au lancement, choisissez la difficulté (ou passez `--difficulty=easy|normal|hard`). L'option
`--seed=2026` permet de rejouer exactement la même partie (les scénarios ci-dessous l'utilisent).

## 2. But du jeu

Vous êtes le Père Noël. La **magie de Noël totale** du village (somme des magies de tous les
personnages, celle des enfants comptant double) doit atteindre le **seuil de la tournée** pour que
celle-ci parte ; elle ne peut partir qu'après 20 unités de temps de préparation. Si la magie tombe sous
le **seuil de défaite**, ou s'il ne reste plus aucun humanoïde, Noël est annulé.

La ligne d'état rappelle tout cela à chaque tour :

```
--- jour 1, 08:00 | magie de Noël 1450 (défaite ≤ 870, victoire ≥ 1740) | actions restantes : 4/4 ---
```

Ce qui fait **gagner** de la magie : travailler (atelier, bureau de poste), se divertir (boutique de
jouets, aire de jeux), se comporter en être fantastique (école de magie, aire de jeux), les farces
(pour les humanoïdes).
Ce qui en fait **perdre** : être affamé ou épuisé (faim ou fatigue ≥ 80), rester dans un bâtiment sale
(humanoïdes), assister à une rencontre funèbre, subir une farce (créatures).

## 3. Le menu (mode console)

```
 1. Afficher le village et ses bâtiments
 2. Afficher tous les personnages
 3. Afficher la colonie de lycanthropes
 4. Classement des personnages par magie de Noël
 5. Examiner un bâtiment [1 action]
 6. Demander l'entretien d'un bâtiment [1 action]
 7. Transférer un personnage [1 action]
 8. Construire un bâtiment [1 action]
 9. Passer à l'unité de temps suivante
10. Comment jouer ?
 0. Quitter
```

Les choix 1 à 4 et 10 sont gratuits. Le choix 10 ouvre le tutoriel, page par page (l'essentiel, les actions, les personnages, les bâtiments, la propreté, les constructions, les lycanthropes) ; la page « L'essentiel » s'affiche automatiquement au lancement. Les choix 5 à 8 consomment une action du Père Noël (6, 4 ou 3 par unité
de temps selon la difficulté) ; une action refusée ne consomme rien. Dans les sous-menus, tapez le
numéro voulu, ou `0` pour annuler. Une saisie invalide est simplement redemandée.

## 4. Scénarios pas à pas

### Scénario 1 — Découvrir le village

1. Lancez `java -jar target/pere-noel-1.0.0.jar --difficulty=normal --seed=2026`.
2. Tapez `1` : la liste numérotée des 17 bâtiments s'affiche avec leur type, leur occupation
   (`3/8`) et leur propreté.
3. Tapez `2` : tous les personnages, bâtiment par bâtiment, avec leur faim, leur fatigue, leur magie et
   leur activité. Repérez ceux dont la faim ou la fatigue est élevée.
4. Tapez `4` : le classement des dix personnages les plus magiques (tri fusion).

### Scénario 2 — Nourrir un lutin affamé

1. Tapez `7` (Transférer un personnage).
2. Choisissez le bâtiment de départ, par exemple **Chalet des Sapins**.
3. Choisissez **Bushy**.
4. Seules les destinations qui l'admettent sont proposées : choisissez **Confiserie Sucre d'Orge**.
   Le message `Bushy (lutin) a été transféré vers Confiserie Sucre d'Orge.` confirme l'action.
5. Tapez `9` pour passer le temps : dans la confiserie, Bushy mange automatiquement la nourriture la plus
   nourrissante de la *Grande réserve* et sa faim baisse.
6. Quand sa faim est basse, renvoyez-le travailler : `7` → *Confiserie Sucre d'Orge* → *Bushy* →
   **Atelier des Jouets**.

> Astuce : de la même façon, envoyez les humanoïdes fatigués dans le **chalet dortoir** de leur sexe
> (*Chalet des Sapins* pour les garçons, *Chalet des Flocons* pour les filles).

### Scénario 3 — Entretenir un bâtiment sale

1. Après quelques unités de temps, le compte rendu signale par exemple `Salon de thé du Nord est devenu sale.`
2. Un bâtiment ne peut être entretenu que s'il est **sale et vide** : transférez d'abord ses occupants
   ailleurs (`7`).
3. Tapez `6` puis choisissez le bâtiment : `Salon de thé du Nord est maintenant propre.`
4. Si le bâtiment est encore occupé ou propre, le message `Impossible : …` explique pourquoi, et
   aucune action n'est consommée.

### Scénario 4 — Fonder une seconde meute de lycanthropes

1. Tapez `3` : la *meute de la Lune d'Argent* vit dans l'*Enclos des loups*, avec son couple α
   (Fenrir et Raksha). Plus bas, la liste des **solitaires** montre **Nyx** (louve, dans l'enclos des
   loups) et **Sauvage** (loup, dans l'*Enclos de la forêt*).
2. Un lycanthrope membre d'une meute ne peut pas être déplacé seul, mais un solitaire oui :
   tapez `7` → *Enclos des loups* → **Nyx** → **Enclos de la forêt**.
3. Tapez `9` : le compte rendu annonce `Une nouvelle meute est fondée : Meute des Crocs Gelés …`.
4. Tapez `3` : la nouvelle meute a son propre couple α (Sauvage et Nyx). À la prochaine saison des
   amours (un jour sur six), elle aura des louveteaux.

### Scénario 5 — Construire un bâtiment

1. Tapez `8` : la liste des types de bâtiments s'affiche avec leur superficie ; le titre rappelle la
   superficie encore libre (850 m² au départ).
2. Choisissez **atelier de fabrication** puis tapez un nom, par exemple `Atelier des lutins`.
3. Le nouvel atelier apparaît dans le village ; transférez-y des lutins ou des fées pour les faire
   travailler.

### Scénario 6 — Gagner la partie

1. À chaque unité de temps : faites entretenir les bâtiments sales et vides, envoyez les affamés à la
   confiserie et les épuisés au dortoir, puis renvoyez les personnages reposés et rassasiés à leur
   activité (lutins et fées à l'atelier, elfes postiers à la poste, enfants à la boutique de jouets ou à
   l'aire de jeux, esprits du Nord et bonshommes de neige à l'école de magie ou à l'aire de jeux).
2. Ne laissez pas un bonhomme de neige plus de trois unités de temps dans un bâtiment fermé : il fond.
3. Évitez de mélanger humanoïdes et lycanthropes : les rencontres funèbres coûtent cher en magie.
4. Lorsque la magie dépasse le seuil après la préparation, le message
   `*** Bravo ! … la tournée du Père Noël est lancée ! ***` termine la partie.

## 5. Interface graphique

Lancez `java -jar target/pere-noel-1.0.0.jar --gui` et choisissez la difficulté.

- **En haut** : l'horloge (elle avance en temps réel), la jauge de magie entre le seuil de défaite et
  celui de la tournée, et le résumé (superficie, population, actions restantes, unité de temps).
- **À gauche** : les bâtiments ; ceux qui sont sales apparaissent en rouge.
- **À droite** : les personnages du bâtiment sélectionné (cliquez sur un en-tête de colonne pour trier,
  par exemple par faim) et le journal des événements.
- **En bas** : les boutons d'action.

Reproduire le scénario 2 : sélectionnez *Chalet des Sapins* à gauche, cliquez sur la ligne *Bushy*,
cliquez sur **Transférer**, choisissez *Confiserie Sucre d'Orge* dans la liste puis **OK**, et enfin
**Temps suivant ▶**. Les autres scénarios se font de la même manière avec les boutons **Faire
entretenir**, **Construire**, **Colonie** et **Classement**. Le bouton **Comment jouer ?** ouvre le même tutoriel, avec des boutons Précédent / Suivant et une page de plus sur les couleurs de l'écran (il s'ouvre aussi tout seul au lancement). Une boîte de dialogue annonce la fin de
la partie.
