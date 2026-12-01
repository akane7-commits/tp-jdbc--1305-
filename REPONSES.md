# Réponses aux questions du TP JDBC avec Maven

## Partie 1 — Le projet Maven

**1. À quoi servent groupId, artifactId et version ?**

- `groupId` identifie le groupe ou l'organisation du projet.
- `artifactId` représente le nom du projet.
- `version` indique la version du projet.

**2. Où Maven a-t-il rangé le fichier mysql-connector-j-9.1.0.jar ?**

Dans le dépôt local Maven, généralement dans le dossier `.m2/repository/com/mysql/mysql-connector-j/9.1.0/`.

**3. Quelle dépendance apparaît sans que vous l'ayez écrite ? Pourquoi ?**

Maven peut afficher des dépendances supplémentaires nécessaires au fonctionnement du pilote MySQL. Elles sont téléchargées automatiquement parce que le pilote dépend d'autres bibliothèques.

**4. Que contient le dossier target après mvn compile ? Pourquoi ne faut-il pas le pousser sur GitHub ?**

Le dossier `target` contient les fichiers compilés et les ressources du projet. Il ne faut pas le pousser sur GitHub parce qu'il peut être recréé automatiquement avec Maven.
## Partie 2 — Connexion JDBC

**5. Que se passe-t-il si MySQL est arrêté ou si le mot de passe est incorrect ?**

La connexion échoue et Java affiche une exception. Si MySQL est arrêté, la connexion est impossible. Si le mot de passe est incorrect, MySQL refuse l'accès.

**6. Que se passe-t-il si on retire mysql-connector-j du pom.xml ?**

Java ne trouve plus le pilote JDBC de MySQL. La connexion à la base de données ne peut donc pas se faire.

**7. Pourquoi ne faut-il jamais pousser un vrai mot de passe dans db.properties sur GitHub ?**

Parce que les autres personnes pourraient récupérer le mot de passe et accéder à notre base de données.

## Partie 3 — Créer la table

**8. Pourquoi commencer par DROP TABLE IF EXISTS ?**

Cela permet de supprimer l'ancienne table si elle existe avant de la recréer. Sans cette ligne, le deuxième lancement provoque une erreur parce que la table existe déjà.

**9. Pourquoi colonnes() utilise-t-elle executeQuery et pas executeUpdate ?**

Parce que `SHOW COLUMNS` renvoie des résultats à lire. `executeQuery` permet de récupérer ces résultats.
## Partie 4 — INSERT

**10. Avant d'écrire trouver, que se passe-t-il pour le doublon ?**

MySQL refuse l'insertion parce que le numéro existe déjà et qu'il est une clé primaire. Une exception `SQLIntegrityConstraintViolationException` est déclenchée.

**11. Que se passe-t-il si le titulaire est Ndeye N'Diaye ? Pourquoi ?**

La requête SQL provoque une erreur de syntaxe parce que l'apostrophe dans N'Diaye coupe la chaîne de caractères.

## Partie 5 — SELECT

**12. Que se passe-t-il si on appelle rs.getString("numero") sans avoir appelé rs.next() ?**

Une exception est déclenchée parce que le curseur n'est pas encore placé sur une ligne.

**13. Dans trouver, pourquoi un if (rs.next()) suffit-il, sans while ?**

Parce que le numéro est une clé primaire. Il ne peut donc correspondre qu'à un seul compte.

**14. Pourquoi faire la somme en SQL avec SUM plutôt qu'en Java ?**

Parce que MySQL fait directement le calcul. Cela évite de récupérer tous les comptes pour faire la somme en Java.
## Partie 6 — UPDATE

**15. Que renvoie executeUpdate après un dépôt sur un compte existant ? Et sur un compte inexistant ?**

Sur un compte existant, il renvoie `1` car une ligne a été modifiée. Sur un compte inexistant, il renvoie `0` car aucune ligne n'a été modifiée.

**16. Pourquoi vérifier que le montant du dépôt est positif ?**

Pour éviter d'effectuer un dépôt avec un montant négatif ou nul.

## Partie 7 — DELETE

**17. Que renvoie supprimer pour un compte existant, puis pour un compte déjà supprimé ?**

Pour un compte existant, la méthode renvoie `1`. Pour un compte déjà supprimé, elle renvoie `0`.

**18. Pourquoi supprimerSoldesNuls doit-elle être appelée après les autres opérations ?**

Parce qu'elle supprime tous les comptes dont le solde est égal à zéro. Il faut donc terminer les autres opérations avant de la lancer.
## Partie 8 — ALTER TABLE

**19. Quelle différence entre ajouter une colonne et modifier une colonne ?**

Ajouter une colonne permet de créer un nouveau champ dans la table. Modifier une colonne permet de changer les caractéristiques d'un champ existant.

**20. Quelle commande SQL permet de renommer une colonne ?**

On utilise `ALTER TABLE` avec `RENAME COLUMN`.

**21. Pourquoi faut-il afficher les colonnes après chaque modification ?**

Pour vérifier que les changements ont bien été effectués dans la table.