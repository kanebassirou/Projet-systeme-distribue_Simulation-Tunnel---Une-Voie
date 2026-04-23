# Simulation Tunnel à Une Voie

Application JavaFX de simulation d'un tunnel à voie unique avec gestion concurrente des voitures par threads et sémaphores.

Le projet visualise en temps réel l'accès au tunnel, l'état courant de circulation et les files d'attente côté Nord et Sud.

## Fonctionnalités

- Interface graphique JavaFX moderne et claire.
- Fenêtre principale intitulée `Simulation Tunnel`.
- Affichage dynamique de :
  - la direction actuelle du tunnel,
  - le nombre de voitures dans le tunnel,
  - le nombre de voitures en attente côté Nord,
  - le nombre de voitures en attente côté Sud.
- Animation des voitures avec déplacement horizontal.
- Couleurs distinctes :
  - bleu pour les voitures venant du Nord,
  - rouge pour les voitures venant du Sud.
- Synchronisation concurrente avec sémaphores.
- Lancement et arrêt de la simulation depuis l'interface.
- File d'attente visuelle bonus.
- Vitesse variable des voitures.

## Principe de fonctionnement

Chaque voiture est représentée par un thread indépendant. Le tunnel est partagé par toutes les voitures et n'autorise qu'une seule direction à la fois.

La classe [Tunnel.java](tunnel/Tunnel.java) contrôle l'accès grâce à des sémaphores et évite qu'un flux bloque indéfiniment l'autre sens. La classe [Voiture.java](tunnel/Voiture.java) représente un thread qui attend son tour, entre dans le tunnel, le traverse puis en ressort.

L'interface JavaFX, dans [MainGUI.java](tunnel/MainGUI.java), utilise `AnimationTimer` pour mettre à jour l'animation sans bloquer l'interface. Les mises à jour visuelles et les informations de synchronisation sont réalisées sans figer la fenêtre.

## Structure du projet

```text
.
├── pom.xml
├── README.md
└── tunnel/
    ├── Main.java
    ├── MainGUI.java
    ├── Tunnel.java
    └── Voiture.java
```

### Rôle des classes

- [Main.java](tunnel/Main.java) : point d'entrée de l'application.
- [MainGUI.java](tunnel/MainGUI.java) : interface JavaFX, rendu graphique et animation.
- [Tunnel.java](tunnel/Tunnel.java) : logique de synchronisation du tunnel.
- [Voiture.java](tunnel/Voiture.java) : thread représentant une voiture.

## Prérequis

- Java 22 ou compatible.
- Maven 3.9 ou supérieur.
- JavaFX fourni via Maven, donc aucun SDK JavaFX manuel n'est nécessaire si Maven peut télécharger les dépendances.

## Lancer l'application

Depuis le dossier racine du projet, exécuter :

```powershell
mvn clean javafx:run
```

Si c'est la première exécution, Maven télécharge les dépendances JavaFX puis démarre l'interface.

## Exécution dans VS Code

Si l'application ne se lance pas via le bouton Run classique de Java, utiliser Maven à la place :

```powershell
mvn clean javafx:run
```

Le lancement direct en `java -cp` ne suffit pas pour JavaFX, car les modules graphiques doivent être fournis au runtime.

## Explication de l'interface

L'écran est composé de trois zones principales :

- une zone de contrôle en haut avec les boutons `Démarrer simulation` et `Arrêter`,
- une zone d'information avec les compteurs en temps réel,
- une zone centrale de visualisation avec le tunnel, la route et les voitures animées.

Quand la simulation démarre, un thread génère périodiquement de nouvelles voitures. L'animation déplace leurs positions à chaque frame. Le tunnel change automatiquement de direction selon l'état des sémaphores et des files d'attente.

## Synchronisation entre threads et JavaFX

La partie graphique ne doit jamais bloquer. Pour cela :

- les voitures restent gérées par des threads distincts,
- l'interface est rafraîchie par `AnimationTimer`,
- les états partagés sont consultés en lecture pendant le rendu,
- l'arrêt de la simulation interrompt proprement les threads actifs.

Cette séparation évite le gel de la fenêtre et permet d'afficher une simulation fluide.

## Paramètres visuels

- Les voitures du Nord sont dessinées en bleu.
- Les voitures du Sud sont dessinées en rouge.
- Le tunnel est représenté au centre par un rectangle sombre.
- La file d'attente visuelle est affichée pour illustrer le bonus demandé.
![1776959453892](image/README/1776959453892.png)
[1776959529465](image/README/1776959529465.png)![1776959590487](image/README/1776959590487.png)

Voici les log dans le console 
![1776959646697](image/README/1776959646697.png)

## Dépannage

### Erreur `NoClassDefFoundError: Stage`

Cette erreur signifie que JavaFX n'a pas été ajouté correctement au lancement. Utiliser :

```powershell
mvn clean javafx:run
```

et non `java -cp ... tunnel.MainGUI`.

### L'application ne démarre pas

Vérifier :

- que Maven est installé,
- que la commande est exécutée à la racine du projet,
- que l'accès Internet est disponible lors du premier lancement pour télécharger les dépendances JavaFX.

## Améliorations possibles

- Ajouter un sélecteur du nombre de voitures à générer.
- Ajouter un compteur de voitures total par sens.
- Ajouter des effets sonores.
- Permettre le réglage manuel de la vitesse des voitures.
- Ajouter un historique ou un journal d'événements dans l'interface.

## Auteur

Projet de simulation de tunnel à une voie transformé en application JavaFX avec visualisation concurrente.
