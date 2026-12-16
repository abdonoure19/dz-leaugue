# DzLeague : suivi du développement

Branche de travail : `feature/mobile-development` (aucun push effectué).
Langage : Java 17 + XML (aucune migration Kotlin / Flutter / React Native).
Dernière mise à jour : 6 décembre 2026.

## Résumé de l'état

| Élément | État |
|---|---|
| Phases 1 à 12 | Terminées côté code et documentation (détails ci-dessous) |
| Compilation Android (Gradle / aapt / Room) | **Réussie** (16 décembre 2026) |
| APK debug | **Produit** (version 0.3.0), installé et testé sur un téléphone Android 13 |
| Tests (JUnit 4 + Robolectric) | **29 tests, tous réussis** : règles, classement officiel 2025-2026, parcours de tous les rôles |
| Vérification syntaxique Java (javac sur les 102 fichiers) | Aucune erreur de syntaxe ; erreurs restantes uniquement dues à l'absence d'android.jar / AndroidX |
| Références de ressources (`R.*`, `@type/…`) | Toutes résolues (script de contrôle) ; aucune chaîne orpheline |
| Serveur | **Aucun.** Données locales Room ; conception DRF documentée dans `BACKEND_DESIGN.md` |

## Phases

### Phase 1 : audit et roadmap (validée par l'utilisateur)
Clonage, lecture de `App league.odt`, audit du prototype (un écran statique avec données
codées en dur), Figma inaccessible (403) → design system existant conservé.

### Phase 2 : architecture, persistance, navigation
- `AppContainer` (injection manuelle), `AppExecutors` (disque / thread principal),
  `AppSettings`, `DzLeagueApp` (canaux de notification, données de démo au premier lancement,
  restauration de session, reprogrammation des rappels).
- Room : `AppDatabase` (11 entités), 11 DAO, `Converters` (énumérations stockées par nom).
- Repositories avec contrôle des droits (`BaseRepository.requireLeagueManager`…) et
  `Callback` sur le thread principal.
- Navigation : activité unique, fragments, pile de retour, onglets qui vident la pile.

### Phases 3 et 4 : design system et accueil
- Thème Material 3 sombre reprenant les couleurs du prototype ; `styles.xml`
  (typographie), nouveaux fonds et icônes vectorielles.
- Écran générique `FeedFragment` + `FeedAdapter` (DiffUtil, 15 types de lignes) +
  `FormDialog` (formulaires dynamiques avec erreurs dans la boîte).
- Accueil : bandeau « données de démonstration », 7 jours, filtres Tous / En direct /
  Favoris / régions, regroupement par championnat, minute de jeu actualisée, buteurs.

### Phases 5 et 6 : ligues, championnats, équipes, joueurs
- Ligues (création par l'admin, organisateur désigné), championnats (3 formats, barème,
  départage, groupes, inscriptions, règlement, dates).
- Inscriptions : demande par le responsable, acceptation / refus par l'organisateur,
  notification.
- Équipes : création, logo (sélecteur de fichiers Android), couleur, responsable.
- Joueurs : numéro unique 1–99, poste, capitaine unique, photo, fiche statistique.

### Phases 7 et 8 : matchs, classements, statistiques
- Génération des calendriers : aller-retour (méthode du cercle), élimination directe
  (tirage, exempts), groupes puis phase finale ; réinitialisation.
- Match : démarrage, événements (buts, penalty, c.s.c., cartons, remplacements), score
  recalculé, fin, **validation obligatoire** (tirs au but en KO), réouverture, report,
  annulation, reprogrammation.
- Classement automatique à partir des seuls résultats validés, départage configurable,
  zone de qualification ; tableau final avec progression automatique et champion.
- Statistiques : buteurs, meilleures défenses, cartons ; discipline automatique
  (rouge = 1 match, 3 jaunes = 1 match) et sanctions manuelles.

### Phases 9 et 10 : favoris, notifications, authentification, rôles, profil
- Favoris (équipes, ligues, championnats, matchs) stockés sur l'appareil.
- Notifications **locales** : centre de notifications, badge, rappels avant match
  (AlarmManager, délai réglable), redémarrage de l'appareil géré, permission Android 13.
- Authentification **locale de démonstration** : comptes dans Room, mots de passe hachés
  PBKDF2 + sel, règles de robustesse. Clairement signalée dans l'interface comme non
  sécurisée côté serveur.
- Rôles : Administrateur, Organisateur, Responsable d'équipe, Supporter (+ visiteur).
  Interface adaptée et contrôles dans les repositories (`RolePolicy`).
- Profil : connexion / inscription, modification du nom et du mot de passe, espace selon
  le rôle (gestion des utilisateurs et statistiques globales pour l'admin, ligues gérées
  pour l'organisateur, « Mon équipe » pour le responsable), réglages des notifications,
  rechargement des données de démo ou base vide (admin).

### Phase 11 : conception backend
`Documentation/BACKEND_DESIGN.md` : comparaison DRF / Flask / Firebase, choix de Django
REST Framework + PostgreSQL (+ FCM pour le push), entités et relations, règles métier,
matrice des permissions, contrat d'API v1, JWT, stratégie de synchronisation,
préparation FCM.

### Phase 12 : tests, vérifications, documentation
- Tests JUnit (`app/src/test/java/com/dzleague/app/domain/`) :
  `StandingsCalculatorTest`, `FixtureGeneratorTest`, `MatchRulesTest`,
  `SecurityRulesTest` (27 tests), `RealSeasonTest` (classement officiel), `RolesIntegrationTest` (tous les rôles).
- Contrôle des références de ressources et passage javac (voir tableau).
- Script `scripts/setup-android-sdk.ps1`, README mis à jour, ce document.

## Comptes et données de démonstration

Au premier lancement, l'application insère un jeu de données **fictif** (3 ligues,
4 championnats, équipes, effectifs, matchs dont un en direct) signalé par un bandeau sur
l'accueil et dans le profil. Les comptes de démonstration et leurs mots de passe sont
affichés dans la boîte de connexion (`demo_accounts` dans `strings.xml`) et définis dans
`DemoDataSeeder`. L'administrateur peut recharger ces données ou démarrer avec une base
vide depuis le profil.

## Suppressions et renommages justifiés

| Élément | Raison |
|---|---|
| `item_match_stream.xml`, `bg_card_stream.xml`, `bg_badge_stream.xml`, `ic_videocam.xml`, `ic_play_circle.xml` | Carte « streaming vidéo » du prototype : aucune fonctionnalité de diffusion n'existe ni n'est prévue par le cahier des charges ; la garder aurait présenté un bouton sans comportement. |
| `data/FakeData.java` → `data/demo/DemoDataSeeder.java` (`git mv`) | Les données fictives deviennent un jeu de démonstration inséré dans Room et signalé comme tel. |
| `adapter/MatchAdapter.java` → `ui/common/FeedAdapter.java`, `model/ListItem.java` → `ui/common/FeedItem.java` (`git mv` puis réécriture) | Adaptateur unique réutilisé par tous les écrans. |
| Chaînes `chip_*` et `soon` | Filtres désormais calculés dynamiquement ; plus aucun écran « bientôt disponible ». |

Drawables du prototype non utilisés mais conservés (aucune raison de les supprimer) :
`bg_button_filled`, `bg_vs_pill`, `bg_vs_tertiary`, `dot_live_selector`. Icônes ajoutées
non encore utilisées : `ic_close`, `ic_edit`, `ic_photo`, `ic_rules`, `bg_tab_segment`.

## Compilation

Le blocage du SDK est levé : `gradlew assembleDebug` et `gradlew testDebugUnitTest` réussissent.
APK : `app\build\outputs\apk\debug\app-debug.apk`.

## Points restant à vérifier ou à faire

1. Compilation : faite le 16 décembre 2026 (requêtes Room vérifiées).
2. Test manuel : connexion des 7 comptes vérifiée sur téléphone Android 13. Restent à essayer
   à la main : rotation d'écran, réception d'un rappel, et les actions de modification (elles
   sont testées automatiquement par `RolesIntegrationTest`).
3. Tests instrumentés Room (`androidTest`) : dépendances ajoutées, tests à écrire.
4. Backend DRF à implémenter selon `BACKEND_DESIGN.md`, puis Retrofit + synchronisation.
5. Push FCM (aujourd'hui seulement des notifications locales).
6. Migrations Room réelles avant toute mise en production (actuellement
   `fallbackToDestructiveMigration`).
7. Comparer l'interface à la maquette Figma lorsque l'accès sera disponible.
