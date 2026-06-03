#  Le Laboratoire Temporel

> Jeu de puzzle Java avec clones

---


## Concept

Vous êtes bloqué dans un laboratoire. Pour en sortir, vous devez résoudre des énigmes en coopérant avec vos propres clones issus de vies précédentes.

Chaque fois que vous mourez (ou que vous appuyez sur `T`), votre parcours est enregistré et rejoué automatiquement par un clone à la vie suivante. Les clones s'accumulent et vous permettent de maintenir des boutons ouverts, de détruire des piques, et de frayer le chemin jusqu'à la sortie.

---

## 🏗️ Architecture MVC

```
com.temporallab/
├── Main.java                         ← Point d'entrée
├── config/
│   └── AppConfig.java                ← Constantes globales
│
├── model/                            ← MODÈLE (logique pure)
│   ├── GameState.java                ← État complet d'une partie
│   ├── entity/
│   │   ├── Entity.java               ← Classe abstraite (joueur/clone)
│   │   ├── Player.java               ← Joueur (enregistre les actions)
│   │   ├── Clone.java                ← Clone (rejoue les actions)
│   │   ├── PlayerAction.java         ← Action enregistrée (move/interact/wait)
│   │   ├── Position.java             ← Coordonnée 2D immuable
│   │   ├── Direction.java            ← Enum des 4 directions
│   │   └── TileType.java             ← Types de cases
│   └── level/
│       ├── Level.java                ← Métadonnées d'un niveau
│       ├── GameGrid.java             ← Grille 2D avec toute la logique
│       └── LevelLoader.java          ← Construction des niveaux
│
├── view/                             ← VUE (Swing, aucune logique métier)
│   ├── MainWindow.java               ← JFrame + CardLayout
│   ├── GamePanel.java                ← Panneau de jeu principal
│   ├── panel/
│   │   ├── MenuPanel.java            ← Menu + sélection de niveau
│   │   └── HUDPanel.java             ← Affichage vies/timer/clones
│   └── component/
│       └── GameRenderer.java         ← Rendu graphique de la grille
│
├── controller/
│   └── GameController.java           ← Boucle de jeu, clavier, transitions
│
└── database/
    ├── DatabaseManager.java          ← Singleton connexion SQLite
    └── dao/
        ├── LevelDAO.java             ← Chargement des niveaux
        └── ScoreDAO.java             ← Sauvegarde/lecture des scores
```

---

## 📋 Schéma de la base de données

```sql
-- Niveaux
CREATE TABLE levels (
    id          INTEGER PRIMARY KEY,
    name        TEXT,
    description TEXT,
    order_index INTEGER,
    max_lives   INTEGER,
    par_time    INTEGER,
    grid_data   TEXT,         
    grid_cols   INTEGER,
    grid_rows   INTEGER,
    player_start_x INTEGER,
    player_start_y INTEGER
);

-- Scores
CREATE TABLE scores (
    id           INTEGER PRIMARY KEY,
    level_id     INTEGER,
    lives_used   INTEGER,
    time_seconds INTEGER,
    stars        INTEGER,    
    completed_at TEXT
);

-- Liaisons bouton → porte
CREATE TABLE button_door_links (
    id        INTEGER PRIMARY KEY,
    level_id  INTEGER,
    button_x  INTEGER,
    button_y  INTEGER,
    door_x    INTEGER,
    door_y    INTEGER
);

-- Paramètres
CREATE TABLE settings (
    key   TEXT PRIMARY KEY,
    value TEXT
);
```

---

## Mécaniques

- **Plaques de pression** : une porte reste ouverte tant qu'une entité (joueur ou clone) se tient sur le bouton associé
- **Clones destructeurs** : un clone qui marche sur une pique la détruit — il survit, la pique disparaît
- **Touche T** : permet de se transformer volontairement en clone sans mourir, pour stationner sur un bouton
- **Système de vies** : chaque vie génère un nouveau clone ; le nombre de vies est limité par niveau

---

## Contrôles

| Touche | Action |
|--------|--------|
| ↑ / Z | Haut |
| ↓ / S | Bas |
| ← / Q | Gauche |
| → / D | Droite |
| T | Se transformer en clone |
| P | Pause |
| R | Recommencer le niveau |
| ESC | Retour au menu |

---

## Niveaux

| # | Nom | Difficulté | Mécanique principale |
|---|-----|------------|----------------------|
| 1 | Le Premier Pas | Facile | 1 bouton, 1 porte, 1 pique |
| 2 | Double Jeu | Moyen | 2 boutons simultanés |
| 3 | Couloir des Ombres | Difficile | Coordination boutons + destruction de pique |

---

##  Compilation et lancement

### Prérequis
- Java 17+
- Maven 3.8+

### Depuis IntelliJ
-Ouvrir le projet, clic droit sur `pom.xml` → **Add as Maven Project**, puis lancer `Main.java`.


### Compilation
```bash
mvn clean package
```

### Lancement
```bash
java -jar target/temporal-lab-all.jar
```
