# Savoir+ — Plateforme de streaming éducatif

Application web développée dans le cadre du TP de Programmation Web (Niveau 4), structurée en monolithe modulaire Spring Boot (`4.2.0`). **Savoir+** propose un espace de diffusion de leçons vidéo structuré selon les programmes scolaires au Cameroun (systèmes francophone et anglophone) afin de faciliter l'accès aux contenus pédagogiques organisés par classe et matière.

## Fonctionnalités prévues (modules à venir)

- **Authentification et rôles (`comptes`)** : inscription (avec choix de la classe), connexion, déconnexion, contrôle d'accès élève / administrateur et gestion du profil.
- **Catalogue hiérarchique (`catalogue`)** : navigation selon l'arborescence *Système éducatif → Cycle → Classe → Matière → Chapitre*, mise en avant des nouveautés de la classe de l'élève et recherche par mots clés / filtres.
- **Visionnage et interactions (`lecture`)** : lecteur vidéo 16/9, reprise de lecture, mentions *J'aime*, commentaires et liste *À regarder plus tard*.
- **Administration (`administration`)** : gestion de la taxonomie pédagogique et du cycle de vie des leçons (brouillon, publiée, modification, suppression).

## Prérequis

- **JDK 21** installé (JDK 17 minimum accepté ; compatible JDK 25)
- **Git** (pour le travail en branches)
- Aucune installation manuelle de Maven ni de base de données externe requise (Maven Wrapper et H2 fichier inclus).

## Lancement rapide (moins de 5 commandes)

1. Ouvrir un terminal à la racine du dépôt.
2. Vérifier la version de Java (`java -version`).
3. Lancer l'application en profil `dev` (actif par défaut) :
   - **Linux / macOS :** `./mvnw spring-boot:run`
   - **Windows :** `mvnw.cmd spring-boot:run`
4. Ouvrir le navigateur sur `http://localhost:8080`.

Pages utiles en développement (profil `dev` uniquement) :
- Application : `http://localhost:8080`
- Guide de style des composants : `http://localhost:8080/styleguide`
- Console H2 : `http://localhost:8080/h2-console` (URL JDBC : `jdbc:h2:file:./data/savoirplus`, utilisateur `sa`, mot de passe vide)
- État de santé : `http://localhost:8080/actuator/health`

## Comptes de démonstration (profil `dev`)

Créés automatiquement de façon idempotente par `DemoDataLoader` :

| Rôle | E-mail | Mot de passe (dev) | Classe |
|---|---|---|---|
| Administrateur | `admin@savoirplus.test` | `Admin1234!` | — |
| Élève | `eleve@savoirplus.test` | `Eleve1234!` | Sixième |

## Exécuter les tests et vérifications

- **Linux / macOS :** `./mvnw verify`
- **Windows :** `mvnw.cmd verify`

## Configuration locale et profil PostgreSQL

Pour surcharger la configuration sans versionner de secrets, copiez `src/main/resources/application-local.properties.example` vers `application-local.properties` à la racine du projet.
Un profil `postgres` est prêt via `application-postgres.properties` (variables `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`).

## Problèmes fréquents

- **`JAVA_HOME` absent ou introuvable :** Définissez `JAVA_HOME` vers le répertoire du JDK 21 (ou 17+) et ajoutez `%JAVA_HOME%\bin` (Windows) ou `$JAVA_HOME/bin` (Linux/macOS) au `PATH`.
- **Java trop ancien (ex. Java 8 par défaut dans le `PATH`) :** Sous Windows PowerShell, pointez temporairement vers votre JDK récent avant de lancer le wrapper :
  `$env:JAVA_HOME = "C:\Program Files\Eclipse Adoptium\jdk-25.0.4.101-hotspot"; $env:Path = "$env:JAVA_HOME\bin;$env:Path"`
- **Port `8080` déjà occupé :** Lancez avec `--server.port=8081` (`./mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081` ou `mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--server.port=8081"`).
- **Base H2 verrouillée (`Database may be already in use`) :** Vérifiez qu'aucune autre instance de l'application ne tourne encore, puis relancez.
- **Réinitialiser la base de développement :** Arrêtez l'application, supprimez le dossier `data/` à la racine, puis relancez : Flyway recrée le schéma et `DemoDataLoader` réinsère les données de démonstration.
