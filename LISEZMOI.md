# ParkFinder — projet remis en ordre (même structure que TuniPay2)

## Ce qui a été corrigé
Le projet reçu n'avait que `DatabaseHelper`, un thème et des couleurs. Il manquait :
`build.gradle.kts`, `settings.gradle.kts`, `app/build.gradle.kts`, `libs.versions.toml`,
`gradlew`, les icônes, les activités, les layouts et les textes. Tout a été ajouté :

- Racine Gradle identique à TuniPay2 (même version d'AGP, de Gradle et de Java 25).
- Un seul package `com.example.parkfinder` (le sous-package `database` a été supprimé :
  `DatabaseHelper` est maintenant à côté des autres classes).
- `AndroidManifest.xml` complet (10 activités déclarées, `MainActivity` = page de départ).
- Textes en français (`values/strings.xml`) et en anglais (`values-en/strings.xml`).
- Thème bleu de la maquette Figma conservé (couleurs de `colors.xml` inchangées).
- `local.properties` et le dossier `.idea` ne sont pas inclus : Android Studio les recrée.
- Même arborescence que TuniPay2, tout en **Java** : packages `main`, `test` et `androidTest`
  (avec `ExampleUnitTest` et `ExampleInstrumentedTest`), `res/xml` (règles de sauvegarde),
  `keepRules`, et le manifest avec les mêmes attributs.
- Base SQLite : le travail de `DatabaseHelper` est gardé (users, parkings, reservations +
  les 3 parkings de Tunis). Version 2 : tables `vehicles` et `payments` + colonne `vehicle_id`.
  Version 3 : 6 parkings en plus (Sfax, Sousse, Bizerte, Nabeul). `onUpgrade` ne supprime
  plus les données. Pour ajouter d'autres parkings : copier une ligne `ajouterParking(...)`
  dans `seedNouveauxParkings`, puis augmenter la version et ajouter un `if (oldVersion < N)`.

## Les 6 fonctionnalités (une par membre du groupe)
| # | Fonctionnalité | Pages | Opérations |
|---|----------------|-------|-----------|
| 1 | Connexion / Inscription | `MainActivity`, `InscriptionActivity`, `UserDB`, `User` | Create + Read |
| 2 | Parkings (liste, recherche, détails) | `ParkingsActivity`, `ParkingDetailsActivity`, `ParkingDB`, `Parking` | Read |
| 3 | Mes véhicules | `VehiculesActivity`, `VehiculeDB`, `Vehicule` | **CRUD complet** |
| 4 | Réservations | `ReservationActivity`, `MesReservationsActivity`, `ReservationDB`, `Reservation` | **CRUD** (Create, Read, Update du statut, Delete) |
| 5 | Paiement | `PaiementActivity`, `PaiementDB`, `Paiement` | Create |
| 6 | Historique et tickets | `HistoriqueActivity` (utilise `PaiementDB`, `ReservationDB`) | Read |

`AccueilActivity` est le menu qui relie le tout. `Ecran.java` contient les petites fonctions
communes (affichage plein écran, erreurs rouges des champs, formats).

## Parcours de test
1. Créer un compte (mot de passe de 6 caractères minimum), on arrive sur l'accueil.
2. **Mes véhicules** : ajouter, modifier, supprimer une voiture.
3. **Parkings** : chercher « Lac », ouvrir un parking, **Réserver une place**.
4. Choisir date, heure, durée et véhicule → la réservation apparaît « En attente »
   et le parking perd une place.
5. **Payer** (carte : 16 chiffres) → statut « Payée ». Ou **Annuler** (la place est rendue),
   puis **Supprimer**.
6. **Historique et tickets** : total dépensé et ticket de chaque paiement.

## Règles de gestion
- Mot de passe enregistré haché (SHA-256), jamais en clair.
- On ne peut pas réserver dans le passé, ni dans un parking complet, ni sans véhicule.
- Seule une réservation « En attente » peut être payée ou annulée ;
  seule une réservation « Annulée » peut être supprimée.
- Le numéro de carte est vérifié (16 chiffres) mais jamais enregistré.

## Ouvrir le projet
Android Studio → Open → dossier `parkfinder2` → attendre la synchronisation Gradle → Run.
Si une ancienne version de l'application est installée sur l'émulateur et pose problème,
la désinstaller (ou « Wipe Data » de l'émulateur).
