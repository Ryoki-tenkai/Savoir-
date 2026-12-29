# Architecture de Savoir+

## Arborescence et organisation modulaire

Le projet suit une architecture de **monolithe modulaire par fonctionnalité** sous le paquet racine `cm.savoirplus` :

- `cm.savoirplus.core` : noyau partagé (entités communes, migrations initiales, contrats de menu, sécurité, gestion d'erreurs, utilitaires web, politique vidéo, `DemoDataLoader`).
- `cm.savoirplus.comptes` : gestion des comptes et inscription (point de branchement `/comptes`, `/inscription`).
- `cm.savoirplus.administration` : gestion du catalogue et publication (point de branchement `/administration`).
- `cm.savoirplus.catalogue` : navigation, accueil élève et recherche (point de branchement `/catalogue`, `/accueil`).
- `cm.savoirplus.lecture` : lecteur vidéo, mentions J'aime, commentaires et leçons enregistrées (point de branchement `/lecture`).

Chaque module possède la même structure interne : `controller`, `service`, `repository`, `model`, `form`, ainsi que ses propres vues dans `src/main/resources/templates/<module>/` et ses migrations dans `src/main/resources/db/migration/<module>/`.

### Diagramme des modules

```mermaid
flowchart TD
    comptes["comptes"] --> core["core (noyau partagé)"]
    administration["administration"] --> core
    catalogue["catalogue"] --> core
    lecture["lecture"] --> core
```

### Règles de dépendance (vérifiées par `ArchitectureTest`)

1. Un module métier (`comptes`, `administration`, `catalogue`, `lecture`) ne dépend **que** de `core` (jamais d'un autre module).
2. `core` ne dépend d'**aucun** module métier.
3. Les classes `*Controller` passent par les services et n'appellent jamais les `*Repository`.
4. Les classes de formulaire (`..form..`) et les contrôleurs ne manipulent jamais directement les entités JPA (`..model..`).

## Modèle de données partagé (`core`)

```mermaid
erDiagram
    education_system ||--o{ cycle : "contient"
    cycle ||--o{ school_class : "regroupe"
    school_class ||--o{ app_user : "inscrit (STUDENT)"
    school_class ||--o{ subject : "propose"
    subject ||--o{ chapter : "structure"
    chapter ||--o{ lesson : "contient"

    education_system {
        bigint id PK
        varchar name UK
    }
    cycle {
        bigint id PK
        varchar name
        bigint education_system_id FK
    }
    school_class {
        bigint id PK
        varchar name
        bigint cycle_id FK
    }
    app_user {
        bigint id PK
        varchar display_name
        varchar email UK
        varchar password_hash
        varchar role
        bigint school_class_id FK
        boolean active
    }
    subject {
        bigint id PK
        varchar name
        bigint school_class_id FK
    }
    chapter {
        bigint id PK
        varchar title
        int position
        bigint subject_id FK
    }
    lesson {
        bigint id PK
        varchar title
        varchar description
        bigint chapter_id FK
        int position
        varchar video_type
        varchar video_source
        int duration_seconds
        varchar status
        timestamp published_at
    }
```

## Guides d'extension pour les prochains modules

### 1. Ajouter une page dans un module
1. Créez une méthode dans `cm.savoirplus.<module>.controller.<Nom>Controller`.
2. Utilisez un gabarit dans `src/main/resources/templates/<module>/<page>.html` héritant de `layout/base` (ou `layout/admin` / `layout/auth`).
3. Réutilisez les fragments de `templates/fragments/components.html` sans écrire de CSS/JS en ligne.

### 2. Ajouter une entrée de menu
1. Implémentez ou complétez `MenuProvider` dans `cm.savoirplus.<module>.service`.
2. Retournez un `MenuEntry(labelKey, url, requiredRole, order, location, iconId)`.
3. Ajoutez la clé `labelKey` dans `messages.properties` et `messages_en.properties`. Aucun gabarit partagé n'est à modifier.

### 3. Ajouter une entité et sa migration
1. Créez la migration `src/main/resources/db/migration/<module>/V<aaaammjjhhmm>__<module>_<description>.sql` en SQL portable (H2 et PostgreSQL), avec clés étrangères `ON DELETE RESTRICT`.
2. Créez l'entité JPA dans `cm.savoirplus.<module>.model` en héritant de `AuditedEntity`.
3. Créez son repository dans `cm.savoirplus.<module>.repository`.

### 4. Ajouter une règle d'accès
- Pour une règle par préfixe d'URL globale, déclarez-la dans `core/security/SecurityConfig.java`.
- Pour une autorisation fine au niveau contrôleur ou service de module, utilisez `@PreAuthorize("hasRole('...')")`.

### 5. Ajouter une chaîne de texte
1. Définissez la clé sous la forme `<module>.<page>.<element>` dans `src/main/resources/messages.properties`.
2. Ajoutez sa traduction dans `src/main/resources/messages_en.properties`.
3. Affichez-la dans le gabarit via `th:text="#{<module>.<page>.<element>}"`.

## Routes du module catalogue

| Route | Contenu |
| --- | --- |
| `/accueil` | 10 dernières leçons publiées visibles |
| `/catalogue` | systèmes (ADMIN) ou matières de la classe (élève) |
| `/catalogue/{systemes,cycles,classes,matieres,chapitres}/{id}` | niveau suivant ; 404 si inconnu ou interdit |
| `/recherche` | GET `q`, `matiereId`, `chapitreId`, `page` |

La visibilité vient de `VisibilityService`. Le module `lecture` ne peut pas l'importer et doit vérifier la classe de son côté sur `/lecture/{id}`.
