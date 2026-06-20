# JSQL

Petite application **Java Swing** qui ouvre un ou plusieurs fichiers `.sql`, repère les
`CREATE TABLE` et `INSERT INTO`, puis affiche les tables et leurs données. Aucune connexion
à une base : tout repose sur la lecture de texte.

## Fonctionnalités

- Ouverture multi-fichiers (`CREATE` et `INSERT` peuvent être dans des fichiers séparés)
- Détection des tables et de leurs colonnes
- Affichage des lignes insérées dans une `JTable`
- Parsing tolérant aux parenthèses imbriquées (`CHECK (age > 0)`) et aux virgules dans les chaînes (`'Bob, Jr'`)

## Structure (MVC)

```
jsql/
├── Controleur.java   # relie l'IHM au métier, contient main
├── metier/           # logique pure, zéro Swing
│   ├── Table.java
│   └── Analyseur.java
└── ihm/              # vue Swing, zéro logique métier
    └── Fenetre.java
```

## Compiler & lancer

```bash
javac Controleur.java metier/*.java ihm/*.java
java Controleur
```

Puis **Fichier ▸ Ouvrir…** (`Ctrl+O`) et sélectionnez vos fichiers `.sql`
(Ctrl+clic pour en choisir plusieurs).

## Format attendu

```sql
CREATE TABLE Personne (
    id INT,
    age INT CHECK (age > 0),
    nom VARCHAR(50)
);

INSERT INTO Personne VALUES (1, 25, 'Bob, Jr'), (2, 30, 'Alice');
```

Un fichier d'exemple est fourni : [`exemple.sql`](exemple.sql).

## Tester le parseur

```bash
java -ea metier.Analyseur
```

## Limites connues

- `INSERT` avec liste de colonnes dans un ordre différent du `CREATE` : les valeurs sont
  collées sur les colonnes du `CREATE` dans l'ordre du fichier.
- Pas de gestion des commentaires SQL (`--`, `/* */`).
