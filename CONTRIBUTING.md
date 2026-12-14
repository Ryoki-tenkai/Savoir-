# Guide de contribution

## Branches et commits

1. Créez toujours une branche dédiée depuis `main` en respectant le format :
   `feature/<module>-<sujet>` (ex. `feature/catalogue-recherche-lecons`, `feature/comptes-inscription`).
2. Faites de petits commits atomiques avec un message clair en français commençant par le nom du module :
   - `comptes: ajouter formulaire d'inscription`
   - `catalogue: afficher la liste paginée des matières`
3. Ne poussez **jamais** directement sur `main`. Passez systématiquement par une pull request en remplissant la liste de contrôle du modèle.

## Règles de migration Flyway

- Placez les scripts SQL dans `src/main/resources/db/migration/<module>/`.
- Respectez strictement le nommage horodaté : `V<aaaammjjhhmm>__<module>_<description>.sql` (ex. `V202612151030__lecture_add_comments.sql`).
- Les migrations du module `core` restent antérieures à celles des autres modules.
- **Une migration déjà fusionnée sur `main` ne doit jamais être modifiée** : créez une nouvelle migration corrective si besoin.

## Vérification avant pull request

Exécutez `./mvnw verify` (Linux/macOS) ou `mvnw.cmd verify` (Windows) et vérifiez que la suite complète (tests unitaires, MockMvc, migrations et ArchUnit) passe sans erreur.
