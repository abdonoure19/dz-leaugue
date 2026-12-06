# DzLeague : conception du backend (Phase 11)

> **État actuel : aucun serveur n'existe.** L'application fonctionne entièrement en local
> (Room/SQLite). Ce document décrit le backend cible et la manière de brancher l'application
> dessus sans réécrire les écrans.

## 1. Choix de la technologie

| Critère | Django REST Framework | Flask (+ extensions) | Firebase (Firestore + Auth) |
|---|---|---|---|
| Données relationnelles (ligues → championnats → matchs → événements, classements) | Excellent : ORM PostgreSQL, contraintes, transactions | Bon, mais tout est à assembler (SQLAlchemy, Marshmallow…) | Faible : NoSQL, pas de jointures, agrégations coûteuses |
| Règles métier côté serveur (validation de résultat, suspensions, tableau KO) | Natif (services Python, transactions atomiques) | Possible, plus de code d'infrastructure | Cloud Functions requises, cohérence difficile |
| Permissions par rôle | `permissions.BasePermission` par vue/objet | À écrire à la main | Règles de sécurité Firestore, limitées pour des règles complexes |
| Interface d'administration | Django Admin fourni (utile pour les ligues) | Aucune | Console Firebase (données brutes) |
| Authentification | JWT (`djangorestframework-simplejwt`) | Flask-JWT-Extended | Firebase Auth (très simple) |
| Notifications push | FCM via `firebase-admin` (Python) | Idem | FCM natif |
| Coût / hébergement | VPS ou PaaS + PostgreSQL | Idem | Gratuit au départ, coût à l'usage |
| Compétences de l'équipe (projet académique) | Python, documentation abondante | Python | JavaScript/console |

**Décision : Django REST Framework + PostgreSQL**, avec Firebase Cloud Messaging utilisé
**uniquement** pour l'envoi des notifications push. Le modèle de données de DzLeague est
fortement relationnel et les règles (classement, validation, discipline, progression du
tableau) doivent être exécutées de façon atomique côté serveur : c'est précisément ce que
DRF + PostgreSQL fait bien.

## 2. Entités et relations

Les entités Room de l'application (`app/src/main/java/com/dzleague/app/model/`) ont été
conçues pour correspondre 1:1 aux modèles Django ci-dessous.

| Modèle Django | Champs principaux | Relations / contraintes |
|---|---|---|
| `User` (AbstractUser) | username, display_name, role (`ADMIN`, `ORGANIZER`, `TEAM_MANAGER`, `SUPPORTER`) | `managed_team` FK → Team (nullable) |
| `League` | name, wilaya, description, created_at | `organizer` FK → User (nullable : gérée par l'admin) |
| `Championship` | name, season, category, format (`ROUND_ROBIN`, `KNOCKOUT`, `GROUPS_KNOCKOUT`), points_win/draw/loss, tiebreak (`GOAL_DIFFERENCE_FIRST`, `HEAD_TO_HEAD_FIRST`), group_count, qualifiers_per_group, registration_open, rules, start_date, end_date | FK → League (cascade) |
| `Team` | name, short_name, commune, wilaya, stadium, founded_year, color, logo (ImageField) | `manager` FK → User (nullable) |
| `Player` | first_name, last_name, number (1–99), position, captain, birth_year, photo | FK → Team ; unique (team, number) ; un seul capitaine par équipe |
| `Registration` | status (`PENDING`, `APPROVED`, `REJECTED`), group_name, created_at | FK → Championship, FK → Team ; unique (championship, team) |
| `Match` | round, stage, group_name, knockout, kickoff, stadium, status (`SCHEDULED`, `LIVE`, `FINISHED`, `POSTPONED`, `CANCELLED`), home_score, away_score, winner (tirs au but), result_validated, started_at, note | FK → Championship ; home/away FK → Team |
| `MatchEvent` | type (`GOAL`, `PENALTY_GOAL`, `OWN_GOAL`, `YELLOW_CARD`, `RED_CARD`, `SUBSTITUTION`), minute | FK → Match ; FK → Team ; player et related_player (entrant) FK → Player (nullable) |
| `Sanction` | type (`SUSPENSION`, `WARNING`, `FINE`), matches, reason, automatic | FK → Championship, Player, Team ; source_match FK nullable |
| `Favorite` | type (`TEAM`, `LEAGUE`, `CHAMPIONSHIP`, `MATCH`), ref_id | FK → User ; unique (user, type, ref_id) |
| `Notification` | type, title, body, read, created_at | FK → User ; match FK nullable |
| `DeviceToken` (nouveau côté serveur) | fcm_token, platform, updated_at | FK → User |

Le **classement n'est pas stocké** : il est calculé à partir des matchs validés (même
algorithme que `domain/StandingsCalculator`, à porter en Python et couvrir par les mêmes
cas de test). Un cache (vue matérialisée ou Redis) pourra être ajouté si nécessaire.

## 3. Règles métier à exécuter côté serveur

Elles existent déjà côté application (Java pur, testées) et doivent être **réimplémentées
côté serveur**, qui devient la source de vérité :

1. Barème : victoire ≥ nul ≥ défaite ; dates de fin ≥ début ; configuration des groupes
   (groupes × qualifiés = puissance de 2).
2. Génération du calendrier : aller-retour (méthode du cercle), élimination directe (tirage
   au sort, exempts), groupes puis phase finale (croisement des qualifiés).
3. Score calculé à partir des événements « but » dès qu'un but est saisi.
4. Validation d'un résultat : obligatoire avant prise en compte dans le classement ;
   vainqueur aux tirs au but exigé en cas d'égalité en élimination directe.
5. Discipline : carton rouge = 1 match de suspension ; chaque série de 3 jaunes = 1 match ;
   suspensions automatiques retirées si le résultat est rouvert.
6. Progression automatique du tableau : tour suivant créé quand tous les matchs du tour
   sont validés ; champion notifié à la finale.
7. Un responsable d'équipe ne gère qu'une équipe ; numéros uniques dans l'effectif.

## 4. Permissions (DRF)

| Action | Admin | Organisateur | Responsable d'équipe | Supporter | Visiteur |
|---|---|---|---|---|---|
| Lire ligues, championnats, matchs, classements | ✔ | ✔ | ✔ | ✔ | ✔ |
| Gérer les utilisateurs et les rôles | ✔ | | | | |
| Créer / supprimer une ligue | ✔ | | | | |
| Gérer une ligue et ses championnats | ✔ | sa ligue | | | |
| Valider les inscriptions, générer le calendrier | ✔ | sa ligue | | | |
| Saisir le direct, valider un résultat, sanctions | ✔ | sa ligue | | | |
| Créer une équipe | ✔ | ✔ | si aucune équipe | | |
| Gérer équipe et effectif, demander une inscription | ✔ | ✔ | son équipe | | |
| Favoris, notifications | ✔ | ✔ | ✔ | ✔ | local uniquement |

Les mêmes règles sont codées dans `domain/RolePolicy.java` (testées par
`SecurityRulesTest`). **Côté client, elles ne servent qu'à adapter l'interface** : seule la
vérification serveur (classes `IsAdmin`, `IsLeagueOrganizer`, `IsTeamManager`,
`ReadOnlyOrAuthenticated`) protège réellement les données.

## 5. Contrat d'API REST (v1)

Base : `https://<hôte>/api/v1/`. JSON, dates ISO 8601 UTC, pagination
`?page=&page_size=` pour les listes.

### Authentification

| Méthode | Route | Description |
|---|---|---|
| POST | `auth/register/` | Création d'un compte supporter ou responsable |
| POST | `auth/token/` | `{username, password}` → `{access, refresh}` (JWT) |
| POST | `auth/token/refresh/` | Renouvelle le jeton d'accès |
| GET/PATCH | `auth/me/` | Profil courant |
| POST | `auth/password/` | Changement de mot de passe |
| POST | `devices/` | Enregistre le jeton FCM de l'appareil |

### Ressources

| Méthode | Route | Rôle requis |
|---|---|---|
| GET | `leagues/`, `leagues/{id}/` | public |
| POST/PATCH/DELETE | `leagues/…` | admin (PATCH : organisateur de la ligue) |
| GET | `championships/?league=` , `championships/{id}/` | public |
| GET | `championships/{id}/standings/?group=` | public (calculé) |
| GET | `championships/{id}/stats/` | public (buteurs, défenses, cartons) |
| POST | `championships/{id}/schedule/` / DELETE pour réinitialiser | organisateur |
| GET/POST | `championships/{id}/registrations/` | public / responsable |
| PATCH | `registrations/{id}/` (`status`) | organisateur |
| GET/POST/PATCH/DELETE | `teams/`, `teams/{id}/players/`, `players/{id}/` | lecture publique / gestion selon §4 |
| GET | `matches/?championship=&team=&from=&to=&status=` | public |
| POST | `matches/{id}/start/`, `finish/`, `validate/`, `reopen/`, `postpone/`, `cancel/`, `reschedule/` | organisateur |
| GET/POST/DELETE | `matches/{id}/events/` | lecture publique / organisateur |
| GET/POST/DELETE | `championships/{id}/sanctions/` | lecture publique / organisateur |
| GET/POST/DELETE | `me/favorites/` | authentifié |
| GET/PATCH | `me/notifications/` | authentifié |
| GET | `search/?q=` | public |
| GET | `sync/?since=<horodatage>` | public : changements depuis la date donnée |

Erreurs : `400` (validation, `{"field": ["message"]}`), `401` (jeton absent ou expiré),
`403` (rôle insuffisant), `404`, `409` (conflit métier : calendrier déjà généré, résultats
validés, numéro déjà pris…).

## 6. Authentification JWT

- `djangorestframework-simplejwt` : jeton d'accès de 15 min, jeton de rafraîchissement de
  30 jours avec rotation et liste noire.
- Mots de passe : hachage Django (PBKDF2 par défaut, ou Argon2), validateurs de robustesse.
- Côté Android : jetons stockés avec `EncryptedSharedPreferences` (Jetpack Security) ou le
  Keystore, intercepteur OkHttp qui ajoute `Authorization: Bearer` et renouvelle le jeton
  sur `401`.
- **Différence avec la version actuelle** : aujourd'hui, les comptes sont **locaux à
  l'appareil** (hachage PBKDF2 dans Room, `SessionManager`). C'est une authentification de
  démonstration, adaptée à un usage hors ligne mais **pas** une sécurité réelle : quiconque
  a accès à l'appareil (ou à une sauvegarde) peut modifier la base locale.

## 7. Synchronisation et intégration côté Android

L'application est déjà découpée pour accueillir l'API sans toucher aux écrans :

```
Écrans (Fragments) ──observe──▶ LiveData ◀── Room (source unique d'affichage)
        │                                      ▲
        └─ actions ─▶ Repositories ─────────────┘
                          │  (à ajouter)
                          └─▶ ApiService (Retrofit) ─▶ DRF
```

Étapes prévues :

1. Ajouter Retrofit + OkHttp + Gson/Moshi, un `ApiService` et des DTO (mêmes noms de
   champs en snake_case via `@SerializedName`).
2. Ajouter aux entités un `remoteId` et un `updatedAt` (migration Room v2, remplacer
   `fallbackToDestructiveMigration` par de vraies migrations).
3. **Lecture** : les repositories rafraîchissent Room depuis l'API (`sync/?since=`) ; les
   écrans continuent d'observer Room (fonctionnement hors ligne conservé).
4. **Écriture** : les opérations des repositories (`saveTeam`, `validate`, `addEvent`…)
   appellent l'API ; la réponse du serveur est écrite dans Room. Les contrôles locaux
   (`RolePolicy`, validations) restent pour l'expérience utilisateur ; les erreurs `403/409`
   du serveur sont affichées via le même `Callback`.
5. Mode hors ligne : file d'attente des écritures (WorkManager) pour les favoris ; les
   actions d'organisation (direct, validation) exigent une connexion.
6. Supprimer `DemoDataSeeder` du chemin par défaut (le conserver pour une variante
   `demo`).

## 8. Notifications

**Aujourd'hui (réel, local)** : `notifications/ReminderScheduler` programme des rappels via
`AlarmManager` avant les matchs des favoris ; `NotificationRepository` crée des
notifications dans l'application et des notifications système locales lors des actions
effectuées **sur cet appareil** (but, coup d'envoi, report, résultat validé, inscription).
Aucun serveur n'envoie de push : un supporter ne reçoit donc pas les buts saisis par un
organisateur sur un autre téléphone.

**Cible (FCM)** :

1. Projet Firebase, `google-services.json`, dépendance `firebase-messaging`.
2. `FirebaseMessagingService` : `onNewToken` → `POST devices/` ; `onMessageReceived` →
   `NotificationHelper.show` (canal `matches` déjà créé) et insertion dans Room.
3. Côté serveur : signal Django sur `MatchEvent`/`Match` → tâche Celery → `firebase-admin`
   envoie aux appareils des utilisateurs ayant l'équipe ou le championnat en favori
   (ou abonnement par *topic* `team_<id>` / `championship_<id>`).
4. Les rappels locaux (AlarmManager) peuvent être conservés : ils ne dépendent pas du
   réseau.
