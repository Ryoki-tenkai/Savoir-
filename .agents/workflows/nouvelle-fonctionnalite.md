# Workflow : Nouvelle fonctionnalité dans un module Savoir+

Suivez ces étapes dans l'ordre pour implémenter un module ou une fonctionnalité sur le socle Savoir+ :

1. **Relire les règles du projet**
   - Lisez intégralement `AGENTS.md`, `ARCHITECTURE.md` et `CONTRIBUTING.md`.
   - Vérifiez que la fonctionnalité appartient bien à un seul module (`comptes`, `administration`, `catalogue` ou `lecture`) et n'introduit aucun couplage inter-module.

2. **Produire un plan court avant de coder**
   - Listez : la branche cible (`feature/<module>-<sujet>`), les éventuelles migrations SQL, les entités/dépôts, les formulaires (`form`), les services, les contrôleurs, les gabarits/fragments, les clés `messages*.properties` et les tests prévus.
   - Vérifiez les contrats `core` réutilisables (`MenuProvider`, `CurrentUser`, `AuditedEntity`, `VideoSourcePolicy`, `Flash`, `PageRequests`, exceptions).

3. **Créer la branche dédiée**
   - Créez la branche `feature/<module>-<sujet>` depuis `main` à jour.

4. **Migration SQL (si évolution du schéma)**
   - Ajoutez un fichier `src/main/resources/db/migration/<module>/V<aaaammjjhhmm>__<module>_<description>.sql`.
   - Respectez le SQL portable H2/PostgreSQL, `ON DELETE RESTRICT`, contraintes `UNIQUE`/`CHECK` et index utiles.
   - Ne modifiez jamais une migration existante déjà fusionnée.

5. **Entités et repositories (si besoin)**
   - Placez les entités dans `cm.savoirplus.<module>.model` (héritant d'`AuditedEntity`).
   - Placez les dépôts dans `cm.savoirplus.<module>.repository`.

6. **Formulaires et services**
   - Créez des classes ou records de validation dans `cm.savoirplus.<module>.form` (aucune référence à `..model..`).
   - Implémentez la logique métier dans `cm.savoirplus.<module>.service`, avec méthodes courtes et commentaires en français.

7. **Contrôleurs et menu**
   - Implémentez le contrôleur dans `cm.savoirplus.<module>.controller` (appels exclusifs aux services, `@PreAuthorize` si accès restreint, redirection PRG avec `Flash`).
   - Mettez à jour `<Module>MenuProvider` si de nouvelles entrées de navigation sont nécessaires.

8. **Gabarits et messages i18n**
   - Créez ou mettez à jour les vues dans `src/main/resources/templates/<module>/` en réutilisant `layout/*` et `fragments/components.html`.
   - Ajoutez tous les textes dans `messages.properties` et `messages_en.properties` ; aucun texte en dur, aucun style/script en ligne.

9. **Tests automatisés**
   - Ajoutez les tests unitaires, tests de contraintes en base et tests `MockMvc` (rôles, CSRF, validation, cas limites) dans `src/test/java/cm/savoirplus/<module>/`.
   - Exécutez `./mvnw verify` (ou `mvnw.cmd verify`) jusqu'à réussite complète, y compris `ArchitectureTest`.

10. **Documentation et commit**
    - Mettez à jour `ARCHITECTURE.md` ou `DECISIONS.md` si une structure ou décision importante évolue.
    - Créez de petits commits clairs en français commençant par `<module>: ...`, puis ouvrez une pull request en suivant `.github/pull_request_template.md`.
