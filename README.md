# TP3 — Gestion des Réservations avec JPA/Hibernate

## Objectifs
- Relations OneToMany / ManyToOne entre Utilisateur, Salle et Réservation
- Relation ManyToMany entre Salle et Équipement
- Cascade (CascadeType.ALL, PERSIST, MERGE)
- Suppression orpheline (orphanRemoval = true)

## Structure du projet

```
gestion-reservations/
├── pom.xml
└── src/
    └── main/
        ├── java/com/example/
        │   ├── App.java                  ← classe principale (3 tests)
        │   └── model/
        │       ├── Utilisateur.java      ← @OneToMany → Reservation
        │       ├── Salle.java            ← @OneToMany → Reservation, @ManyToMany → Equipement
        │       ├── Reservation.java      ← @ManyToOne → Utilisateur & Salle
        │       └── Equipement.java       ← @ManyToMany (inverse) → Salle
        └── resources/META-INF/
            └── persistence.xml           ← H2 en mémoire, create-drop
```

## Prérequis
- JDK 8+
- Maven 3.6+

## Compilation et exécution

```bash
# Compiler
mvn clean compile

# Exécuter
mvn exec:java -Dexec.mainClass="com.example.App"

# Ou en une seule commande
mvn clean compile exec:java -Dexec.mainClass="com.example.App"
```

## Ce que vous observerez
1. **Test 1** — création en cascade d'un utilisateur + salle + réservation
2. **Test 2** — suppression orpheline : retirer une réservation de la liste la supprime en base
3. **Test 3** — relation ManyToMany : partage d'équipements entre salles, retrait sans suppression de l'équipement

## Schéma des tables générées

| Table           | Colonnes principales                          |
|-----------------|-----------------------------------------------|
| utilisateurs    | id, nom, prenom, email                        |
| salles          | id, nom, capacite, description                |
| reservations    | id, date_debut, date_fin, motif, utilisateur_id, salle_id |
| equipements     | id, nom, description                          |
| salle_equipement| salle_id, equipement_id (table de jointure)   |
