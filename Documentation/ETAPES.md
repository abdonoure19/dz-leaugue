# DzLeague : les 5 étapes

Le projet est découpé en 5 étapes qui se suivent : A, B, C, D, E. Chaque branche contient le code de
son étape **et celui des étapes précédentes**. Chaque étape compile et se lance seule.
La branche de l'étape E contient l'application complète, comme `main`.

Le code de base a été écrit avant ce découpage. Chaque membre étudie son étape, puis ajoute
lui-même une fonction qui manque encore.

| Étape | Membre | Contenu de l'étape | Fonction à ajouter | Branche |
|---|---|---|---|---|
| A | Benmostefa Abdennour | Base du projet : navigation, base de données, comptes, rôles, favoris, notifications | Changement de responsable d'équipe | `etape-a-benmostefa` |
| B | Ougherb Mohammed | Ligues, championnats, inscriptions, création du calendrier | Rapport de championnat à partager | `etape-b-ougherb` |
| C | Matallah Abdessamad | Équipes, joueurs, recherche, saison réelle 2025-2026 | Suppression d'équipe protégée | `etape-c-matallah` |
| D | Kara Slimane Rayan | Matchs, direct, événements, validation, écran Calendrier | Conflit de stade | `etape-d-kara-slimane` |
| E | Ichou Omar | Accueil, classement, statistiques, discipline, ligues de démonstration | Statistiques par organisateur | `etape-e-ichou` |

Un écran qui n'est pas encore là affiche « Disponible à l'étape X ». Quelques classes ont une version
provisoire, remplacée par la version complète à l'étape indiquée dans leur commentaire.

Voir ce qu'une étape apporte, par exemple l'étape B :
https://github.com/abdonoure19/dz-leaugue/compare/etape-a-benmostefa...etape-b-ougherb

# Les fonctions à ajouter

Chemins : à partir de `app/src/main/java/com/dzleague/app/`. Les vérifications se font sur l'application
complète (étape E), car les premières étapes n'ont pas encore d'équipes ni de matchs.

## Étape A : changement de responsable

- **Fichier** : `data/repository/SessionManager.java`, méthode `setRole()`.
- **Problème** : quand une équipe change de responsable, l'ancien garde `teamId`. Quand un responsable
  change de rôle, son ancienne équipe garde `managerUserId`.
- **À coder** : vider `managerUserId` de l'ancienne équipe de l'utilisateur, et remettre à `null` le
  `teamId` du responsable remplacé.
- **Vérifier** : nommer un autre responsable pour IRB Maghnia, puis se connecter avec `resp.irbm` :
  il ne doit plus pouvoir modifier l'équipe.

## Étape B : rapport de championnat

- **Fichier** : `ui/championship/ChampionshipFragment.java`, là où le menu est construit.
- **À coder** : une action « Partager le rapport » qui prépare un texte (classement, résultats validés,
  meilleurs buteurs) et l'envoie avec `Intent.ACTION_SEND`.
- **Vérifier** : partager le rapport de la Ligue 1 et comparer les points avec l'onglet Classement.

## Étape C : suppression d'équipe protégée

- **Fichiers** : `data/repository/TeamRepository.java`, méthode `deleteTeam()`, et `data/local/dao/MatchDao.java`.
- **Problème** : supprimer une équipe supprime aussi ses matchs, même déjà joués.
- **À coder** : compter les matchs joués de l'équipe ; s'il y en a, refuser avec un message d'erreur.
  Vérifier aussi qu'un organisateur ne supprime pas une équipe étrangère à ses ligues.
- **Vérifier** : supprimer une équipe qui a joué (refusé), puis une équipe nouvelle (accepté).

## Étape D : conflit de stade

- **Fichiers** : `data/repository/MatchRepository.java`, méthode `reschedule()`, et `data/local/dao/MatchDao.java`.
- **Problème** : deux matchs peuvent être programmés dans le même stade au même moment.
- **À coder** : une requête qui cherche un autre match dans le même stade à moins de 2 heures ; s'il
  existe, refuser avec un message d'erreur. Ignorer les matchs annulés ou reportés.
- **Vérifier** : programmer deux matchs dans le même stade à la même heure (refusé), puis à 3 heures d'écart (accepté).

## Étape E : statistiques par organisateur

- **Fichier** : `ui/profile/StatsFragment.java`, méthodes `onReady()` et `build()`.
- **Problème** : un organisateur voit les chiffres de toutes les ligues.
- **À coder** : pour un organisateur, garder seulement les championnats, matchs, buteurs et inscriptions
  de ses ligues. L'administrateur garde la vue complète.
- **Vérifier** : comparer les chiffres de `orga.oran`, `orga.ligue1` et `admin`.

## Travailler sur son étape

Une seule fois, avec son nom et l'adresse e-mail de son compte GitHub :

```powershell
git clone https://github.com/abdonoure19/dz-leaugue.git
cd dz-leaugue
git config user.name "Nom Prénom"
git config user.email "adresse-du-compte-github"
```

Aller sur sa branche, puis récupérer le travail de l'étape précédente (exemple pour l'étape B) :

```powershell
git switch etape-b-ougherb
git pull --no-rebase --no-edit origin etape-a-benmostefa
```

Coder, puis vérifier que tout compile et que les tests passent :

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
```

Enregistrer et envoyer :

```powershell
git add app
git commit -m "feat: rapport de championnat"
git push
```

Le membre suivant fait la même chose avec la branche précédente : B récupère A, C récupère B,
D récupère C, E récupère D. L'étape A n'a rien à récupérer.

Quand l'étape E est poussée, ouvrir sur GitHub une **pull request** de `etape-e-ichou` vers `main`,
puis **Merge**. Ne pas fusionner les étapes A à D dans `main` : elles sont incomplètes.
