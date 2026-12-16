# DzLeague : les 5 étapes

L'application de base est dans `main`. Le projet se termine en 5 étapes, dans l'ordre A, B, C, D, E.
Chaque membre ajoute une fonction à l'application, sur sa branche, avec son propre compte GitHub.

| Étape | Membre | Partie | Fonction à ajouter | Branche |
|---|---|---|---|---|
| A | Benmostefa Abdennour | Comptes, rôles, favoris, notifications | Changement de responsable d'équipe | `etape-a-benmostefa` |
| B | Ougherb Mohammed | Ligues, championnats, inscriptions | Rapport de championnat à partager | `etape-b-ougherb` |
| C | Matallah Abdessamad | Équipes, joueurs, base de données | Suppression d'équipe protégée | `etape-c-matallah` |
| D | Kara Slimane Rayan | Matchs, direct, calendrier | Conflit de stade | `etape-d-kara-slimane` |
| E | Ichou Omar | Classement, statistiques, discipline | Statistiques par organisateur | `etape-e-ichou` |

Chemins : à partir de `app/src/main/java/com/dzleague/app/`.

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

Quand l'étape précédente est fusionnée dans `main` (exemple pour l'étape B) :

```powershell
git switch etape-b-ougherb
git pull origin main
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

Enfin, sur GitHub : **Compare & pull request** vers `main`, puis **Merge**. Le membre suivant peut commencer.

Après l'étape E, `main` contient le projet complet.
