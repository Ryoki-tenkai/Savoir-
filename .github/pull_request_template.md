## Résumé du changement

- Module concerné :
- Description courte :

## Liste « terminé quand »

- [ ] Le changement respecte les frontières modulaires (vérifié par `ArchitectureTest`).
- [ ] Aucune dépendance non justifiée n'a été ajoutée dans `pom.xml`.
- [ ] Les migrations Flyway sont horodatées `V<aaaammjjhhmm>__<module>_<description>.sql` et aucune migration déjà fusionnée n'a été modifiée.
- [ ] Les contrôleurs passent par les services et utilisent des classes/records `form` (jamais les entités JPA).
- [ ] Tous les textes visibles utilisent `messages.properties` (`th:text="#{...}"`) sans texte en dur.
- [ ] Aucun style ni script en ligne n'a été ajouté ; tout style passe par `charte.css`.
- [ ] L'interface reste utilisable à 360 px de large, sans JavaScript, et respecte WCAG 2.1 AA.
- [ ] Aucun secret ni donnée personnelle n'apparaît dans le code ou les journaux.
- [ ] `./mvnw verify` (ou `mvnw.cmd verify`) passe intégralement.
