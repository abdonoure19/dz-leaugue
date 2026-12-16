# DzLeague

Application Android native (**Java + XML**) de gestion des ligues et championnats de
football locaux en Algérie : ligues, championnats, équipes, joueurs, calendriers, matchs en
direct, classements automatiques, statistiques, discipline, favoris et notifications.
Quatre rôles : Administrateur, Organisateur, Responsable d'équipe, Supporter.

> **Mode actuel : local et hors ligne.** Les données sont stockées sur l'appareil (Room /
> SQLite). Aucun serveur n'est connecté : l'authentification est une authentification
> **locale de démonstration** et les notifications sont **locales**. Au premier lancement,
> un jeu de **données fictives** est chargé et signalé comme tel dans l'application.
> La conception du backend (Django REST Framework) est décrite dans
> [Documentation/BACKEND_DESIGN.md](Documentation/BACKEND_DESIGN.md).

## Prérequis

- JDK 17, Android SDK plateforme 35 (compileSdk / targetSdk 35, minSdk 26).
- Gradle 8.9 via le wrapper (`gradlew`), Android Gradle Plugin 8.7.3.

## Lancer le projet

**Android Studio** : `File > Open…` → dossier `DzLeague` → accepter les licences SDK
proposées → attendre le *Gradle Sync* → choisir un émulateur → **Run ▶**.

**Ligne de commande (Windows)** :

```powershell
.\scripts\setup-android-sdk.ps1
```

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

APK de debug : `app\build\outputs\apk\debug\app-debug.apk`.

Les comptes de démonstration sont affichés dans la boîte de connexion (onglet Profil).

## Architecture

```
app/src/main/java/com/dzleague/app/
├── MainActivity.java          activité unique : en-tête, onglets, pile de fragments
├── DzLeagueApp.java           initialisation (canaux, données de démo, session, rappels)
├── AppContainer.java          dépendances partagées (base, repositories, réglages)
├── model/                     entités Room + énumérations (League, Championship, Team, Player, Match…)
├── domain/                    règles métier en Java pur, testées (classement, calendriers,
│                              score, discipline, statistiques, mots de passe, rôles)
├── data/local/                AppDatabase, DAO, convertisseurs
├── data/repository/           opérations métier avec contrôle des droits (session, compétitions,
│                              matchs, équipes, favoris, notifications)
├── data/demo/                 jeu de démonstration et maintenance (admin)
├── notifications/             notifications locales, rappels de match (AlarmManager)
├── ui/common/                 FeedFragment, FeedAdapter, FeedItem, FormDialog, formats
├── ui/<écran>/                accueil, ligues, championnat, équipe, joueur, match,
│                              calendrier, favoris, notifications, recherche, profil
└── util/                      UiUtils, LiveDataUtils
app/src/test/java/…/domain/    tests JUnit des règles métier
```

Flux : les écrans observent des `LiveData` issus de Room ; les actions passent par les
repositories (vérification du rôle, règles métier, transaction), qui écrivent dans Room ;
l'affichage se met à jour automatiquement.

## Documentation

- [Suivi du développement](Documentation/DEVELOPMENT_PROGRESS.md) : phases, tests, état
  de la compilation, points restants.
- [Conception du backend](Documentation/BACKEND_DESIGN.md) : DRF, API, permissions, JWT,
  synchronisation, notifications push (FCM).
- `App league.odt` (dossier parent) : document de conception d'origine.

## Données et comptes

- **Résultats réels** : Ligue 1 (240 matchs) et Coupe d'Algérie (des huitièmes à la finale) 2025-2026.
  Source : [RSSSF, Michel Menard](https://www.rsssf.org/tablesa/alg2026.html), vérifiée avec
  [Wikipédia](https://en.wikipedia.org/wiki/2025%E2%80%9326_Algerian_Ligue_Professionnelle_1).
  Un test vérifie que le classement calculé est le classement final officiel.
- **Données fictives** : les ligues de Tlemcen, Oran et Alger (équipes, joueurs, scores), pour montrer
  le direct, les joueurs et les inscriptions.

| Rôle | Identifiant | Mot de passe |
|---|---|---|
| Administrateur | `admin` | `Admin2026!` |
| Organisateur | `orga.ligue1`, `orga.tlemcen`, `orga.oran` | `Orga2026!` |
| Responsable d'équipe | `resp.mca`, `resp.irbm` | `Resp2026!` |
| Supporter | `supporter` | `Supp2026!` |

Comptes locaux de démonstration. Les données restent sur chaque téléphone : il n'y a pas de serveur.
