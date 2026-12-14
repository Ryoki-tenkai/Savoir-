# Workflow : Relecture de code Savoir+

Utilisez cette liste de contrôle pour auditer un module ou une pull request avant fusion sur `main` :

1. **Architecture et périmètre (`AGENTS.md`)**
   - [ ] Aucun module (`comptes`, `administration`, `catalogue`, `lecture`) n'importe un autre module métier.
   - [ ] `core` n'importe aucun module métier.
   - [ ] Les contrôleurs n'appellent jamais les repositories et n'utilisent pas directement d'entités JPA.
   - [ ] `ArchitectureTest` passe sans exception.

2. **Base de données et migrations**
   - [ ] Chaque nouvelle table ou colonne est portée par une migration `V<aaaammjjhhmm>__<module>_<description>.sql`.
   - [ ] Aucune migration déjà fusionnée n'a été altérée.
   - [ ] Toutes les clés étrangères utilisent `ON DELETE RESTRICT` ; les contraintes métier critiques sont défendues en base.
   - [ ] Le SQL est portable entre H2 et PostgreSQL ; `spring.jpa.hibernate.ddl-auto=validate` passe sur une base vide.

3. **Sécurité**
   - [ ] Les routes sensibles portent `@PreAuthorize` ou sont protégées dans `SecurityConfig`.
   - [ ] Tous les formulaires `POST`/`PUT`/`DELETE` sont protégés par CSRF.
   - [ ] Aucune donnée saisie n'est affichée sans échappement (`th:text`, jamais `th:utext` sur des entrées utilisateur).
   - [ ] Les sources vidéo passent par `VideoSourcePolicy`.
   - [ ] Aucun secret, mot de passe ou donnée personnelle n'apparaît dans le dépôt ni dans les journaux.

4. **Interface, accessibilité et performance**
   - [ ] Tous les textes visibles passent par `messages.properties` (`th:text="#{...}"`) et possèdent leur équivalent `messages_en.properties`.
   - [ ] Aucun style ni script en ligne ; la mise en page repose uniquement sur `bootstrap.min.css` local et `charte.css`.
   - [ ] La page est utilisable à 360 px de large sans JavaScript ; les cibles tactiles font au moins 44 px et les contrastes respectent WCAG 2.1 AA.
   - [ ] Les listes utilisent `PageRequests` (plafond 50), `open-in-view` reste `false`, et les pages restent légères (< 100 Ko compressés hors vidéo).

5. **Qualité et validation finale**
   - [ ] Les méthodes sont courtes, lisibles et commentées en français là où c'est utile.
   - [ ] `pom.xml` ne contient aucune dépendance non commentée ou interdite (Lombok, Docker, service payant).
   - [ ] `./mvnw verify` (ou `mvnw.cmd verify`) passe à 100 % et la documentation est à jour.
