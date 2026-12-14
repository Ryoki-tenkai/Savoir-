# Décisions d'architecture (DECISIONS.md)

Chaque décision ci-dessous documente un choix structurant du socle Savoir+.

## 1. Monolithe modulaire par fonctionnalité vérifié par ArchUnit
- **Contexte :** Une équipe d'une personne pendant 4 semaines a besoin d'un déploiement simple mais sans couplage caché entre modules.
- **Choix :** Découper `cm.savoirplus` en `core`, `comptes`, `administration`, `catalogue` et `lecture`, avec vérification automatique par `ArchitectureTest` (ArchUnit).
- **Raison :** Un module peut être ajouté, relu et testé isolément sans risquer de régressions transverses.
- **Alternative écartée :** Microservices (complexité opérationnelle et latence inutiles) ou monolithe en couches techniques sans frontières.

## 2. Séparation stricte controller / service / repository / form
- **Contexte :** Les formulaires web ne doivent pas exposer directement les champs internes des entités JPA (ex. `role`, `active`).
- **Choix :** Les contrôleurs n'appellent que les services et lient uniquement des classes/records `form`, règle contrôlée par ArchUnit.
- **Raison :** Protège contre l'affectation de masse et garde la logique métier hors des contrôleurs.
- **Alternative écartée :** Liaison directe des entités JPA dans les contrôleurs MVC.

## 3. Flyway source unique du schéma et Hibernate en mode `validate`
- **Contexte :** Le schéma doit être reproductible à l'identique sur H2 en développement et PostgreSQL en production.
- **Choix :** Gérer tout le DDL via Flyway (`V<aaaammjjhhmm>__<module>_<description>.sql`) et fixer `spring.jpa.hibernate.ddl-auto=validate`.
- **Raison :** Garantit qu'Hibernate ne modifie jamais la base silencieusement et évite tout conflit de numéro de migration entre branches.
- **Alternative écartée :** Génération automatique du schéma par Hibernate (`update` ou `create-drop`).

## 4. Contraintes d'intégrité directement en base de données
- **Contexte :** Un défaut applicatif ou une insertion manuelle ne doit pas corrompre les relations ni permettre un élève sans classe.
- **Choix :** Déclarer `ON DELETE RESTRICT`, contraintes `UNIQUE`, index ciblés et `CHECK` SQL (`STUDENT` avec classe, `ADMIN` sans classe).
- **Raison :** La base défend les invariants métier en dernier ressort.
- **Alternative écartée :** Validation uniquement dans le code Java.

## 5. Spring Boot 4.2.0 avec starters modulaires et Java 21
- **Contexte :** Le socle doit s'appuyer sur la dernière version stable vérifiée sur `spring.io`.
- **Choix :** Utiliser Spring Boot `4.2.0` (`spring-boot-starter-webmvc`, `spring-boot-starter-flyway`, `spring-boot-h2console`, starters de test modulaires) et cibler Java 21.
- **Raison :** Évite les API dépréciées et assure un support LTS long terme.
- **Alternative écartée :** Rester sur Spring Boot 3.x déjà en fin de support OSS.

## 6. Spring Security avec CSP stricte, CSRF partout et limitation en mémoire
- **Contexte :** L'application héberge des comptes élèves/administrateurs et intègre des lecteurs vidéo externes.
- **Choix :** Politique `Content-Security-Policy` sans script ni style en ligne, `frame-src` limité par `VideoSourcePolicy`, cookies `HttpOnly`/`SameSite=Lax`/`Secure` en prod, CSRF actif partout (balises `meta` pour JS), et limitation des échecs de connexion en mémoire (`LoginAttemptService`).
- **Raison :** Défense en profondeur contre XSS, CSRF et force brute sans infrastructure externe.
- **Alternative écartée :** Authentification sans état par JWT ou service externe de limitation (Redis).

## 7. Rendu serveur Thymeleaf, Bootstrap 5.3 CSS seul et `charte.css` unique
- **Contexte :** Les élèves consultent la plateforme sur smartphone d'entrée de gamme avec connexion lente ou coûteuse.
- **Choix :** Copier localement `bootstrap.min.css` (v5.3.9) sans `bootstrap.bundle.js`, centraliser tout le design dans `charte.css`, utiliser un sprite SVG local et des vignettes CSS sans images lourdes ni polices web.
- **Raison :** Maintient la page d'accueil largement sous 100 Ko compressés et rend la navigation fonctionnelle sans JavaScript à 360 px.
- **Alternative écartée :** SPA JavaScript, CDN externe ou police d'icônes distante.

## 8. Internationalisation dès le socle (`messages.properties`)
- **Contexte :** Le Cameroun comporte deux sous-systèmes éducatifs, francophone et anglophone.
- **Choix :** Externaliser 100 % des textes visibles dans `messages.properties` (français par défaut) avec un `messages_en.properties` de départ.
- **Raison :** L'anglais pourra être activé sans modifier les gabarits ni le code Java.
- **Alternative écartée :** Textes codés en dur en français dans les vues HTML.

## 9. Performance réseau et désactivation d'`open-in-view`
- **Contexte :** Chaque requête inutile ou page trop lourde pénalise les élèves sur réseau mobile lent.
- **Choix :** Activer la compression GZIP, le versionnement par contenu avec cache long + `ETag`, `Cache-Control: private, no-store` sur les pages dynamiques, `spring.jpa.open-in-view=false`, `PageRequests` (12 par défaut, 50 max) et `preload="metadata"` sur `<video>`.
- **Raison :** Supprime les requêtes SQL cachées dans les vues et économise la bande passante.
- **Alternative écartée :** Chargement paresseux dans les gabarits et pagination libre.
