# Règles du projet Savoir+ pour l'assistant

## 1. Pile technique et commandes
- Java 21 (JDK 17 minimum accepté, compatible JDK 25), Spring Boot `4.2.0` (WebMVC, Thymeleaf + `thymeleaf-extras-springsecurity6`, Spring Security, Spring Data JPA/Hibernate en mode `validate`, Bean Validation, Flyway, H2 fichier en dev/test, profil `postgres`, Actuator limité à `/actuator/health`).
- Tests : Spring Boot Test, `spring-boot-starter-webmvc-test` (`MockMvc`), `spring-boot-starter-security-test`, `spring-boot-starter-data-jpa-test`, `ArchUnit` (`1.5.1`).
- Commandes obligatoires :
  - Vérification complète : `./mvnw verify` (Linux/macOS) ou `mvnw.cmd verify` (Windows).
  - Lancement local : `./mvnw spring-boot:run` ou `mvnw.cmd spring-boot:run`.
- Si `java` par défaut sur Windows pointe vers une version < 17, positionner `JAVA_HOME` sur le JDK récent avant d'appeler `mvnw.cmd`.

## 2. Architecture et règles de dépendance
- Paquet racine : `cm.savoirplus`.
- Modules : `core`, `comptes`, `administration`, `catalogue`, `lecture`.
- Structure de chaque module : `controller`, `service`, `repository`, `model`, `form`, vues dans `templates/<module>/`, migrations dans `db/migration/<module>/`, tests dans le même paquet côté `src/test/java`.
- Frontières vérifiées automatiquement par `ArchitectureTest` :
  - Un module métier n'importe que `core` ; jamais un autre module métier.
  - `core` n'importe aucun module métier.
  - Les contrôleurs appellent uniquement les services (jamais les repositories).
  - Les formulaires (`form`) et contrôleurs n'utilisent jamais directement les entités JPA (`model`).
- Réutiliser systématiquement les contrats `core` : `MenuProvider`, `CurrentUser`, `AuditedEntity`, `VideoSourcePolicy`, `Flash`, `PageRequests`, `NotFoundException`, `ForbiddenException`, `BusinessRuleException`.

## 3. Conventions de nommage et langue
- Code (classes, méthodes, variables, tables, colonnes en `snake_case`, fichiers) en **anglais**.
- Textes d'interface, messages de validation, documentation et commentaires utiles en **français**.
- Migrations Flyway : `V<aaaammjjhhmm>__<module>_<description>.sql` dans `src/main/resources/db/migration/<module>/`, en SQL portable H2 + PostgreSQL, clés étrangères en `ON DELETE RESTRICT`.
- Clés d'internationalisation : `<module>.<page>.<element>` dans `messages.properties` (français par défaut) et `messages_en.properties` (anglais).
- Horodatages : stockés en UTC (`Clock`), affichés en fuseau `Africa/Douala`.

## 4. Règles de sécurité
- Contrôle d'accès centralisé dans `SecurityConfig` (`/` , `/connexion`, `/inscription`, statiques, `/error/**`, `/acces-refuse`, `/actuator/health` publics ; `/administration/**` réservé `ADMIN` ; reste authentifié) + `@PreAuthorize` dans les modules.
- En-têtes stricts obligatoires : `Content-Security-Policy` sans `'unsafe-inline'`, `frame-src` limité via `VideoSourcePolicy`, `X-Content-Type-Options`, `Referrer-Policy`, `Permissions-Policy`.
- CSRF actif partout ; les appels JS lisent les balises `meta` via `static/js/app.js`.
- Aucune donnée personnelle ni mot de passe dans les journaux ; aucun secret dans Git (`application-local.properties` ignoré).
- Pages HTML dynamiques jamais mises en cache public (`Cache-Control: private, no-store`).

## 5. Règles d'interface et d'accessibilité
- Approche mobile d'abord testée à **360 px** de large ; navigation fonctionnelle **sans JavaScript** (`<details>` mobile + barre basse élève).
- Charte unique dans `src/main/resources/static/css/charte.css` avec Bootstrap `5.3.9` CSS local (sans CDN, sans `bootstrap.bundle.js`, sans police web).
- Réutiliser `templates/fragments/components.html` ; aucun texte en dur dans les gabarits (`th:text="#{...}"`).
- WCAG 2.1 AA : contrastes >= 4,5:1, `:focus-visible` net, cibles tactiles >= 44 px, lien d'évitement, attribut `lang`.
- Budget léger : pages sous 100 Ko transférés (compressés) hors vidéo ; `spring.jpa.open-in-view=false`, pagination plafonnée par `PageRequests`, `preload="metadata"` sur `<video>`.

## 6. Règles de tests et définition de « terminé »
- Toute nouvelle règle métier, route, contrainte SQL ou validation dispose d'un test automatisé (unitaires + `MockMvc`).
- Une tâche est **terminée** uniquement lorsque :
  1. le périmètre demandé est implémenté simplement sans abstraction inutile ;
  2. les vues utilisent exclusivement `messages.properties` et `charte.css` ;
  3. `./mvnw verify` (y compris `ArchitectureTest`) passe intégralement ;
  4. la documentation (`ARCHITECTURE.md` / `DECISIONS.md`) est à jour si une décision ou route structurante a changé.

## 7. Ce qu'il ne faut jamais faire
- Ne jamais modifier une migration Flyway déjà fusionnée.
- Ne jamais ajouter Lombok, Docker, de CDN, de service payant ou une dépendance non justifiée dans `pom.xml`.
- Ne jamais écrire de script ou style en ligne (`<script>`, `<style>`, `style="..."`, `onclick="..."`).
- Ne jamais lier une entité JPA directement dans un formulaire ou un contrôleur.
- Ne jamais contourner `ArchitectureTest` ni introduire de dépendance entre deux modules métier.
