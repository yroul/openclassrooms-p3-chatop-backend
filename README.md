# ChâTop — API Backend

API REST du portail de location **ChâTop** (projet OpenClassrooms P3).

Le front-end Angular existe déjà et reste inchangé. Ce dépôt fournit l'API back-end en architecture en couches (`Controller` → `Service` → `Repository` → `Entity`), sécurisée par Spring Security + JWT, documentée avec Swagger/OpenAPI et connectée à MySQL.

---

## 1. Stack technique

- **Java 25**
- **Spring Boot 4.2.0** (Web MVC, Data JPA, Security, OAuth2 Resource Server JWT, Validation)
- **MySQL**
- **SpringDoc OpenAPI (`springdoc-openapi-starter-webmvc-ui` 3.2.1)**
- **Maven Wrapper (`./mvnw`)**

---

## 2. Prérequis

- JDK 25
- Serveur MySQL 8+

Vérifier que le JDK 25 est installé et utilisé par le terminal :

```bash
java -version
javac -version
```

Les deux commandes doivent indiquer la version 25. Si ce n'est pas le cas, installez un JDK 25 et configurez votre `PATH` (et `JAVA_HOME` si nécessaire).

---

## 3. Installation et configuration

### 3.1 Installer MySQL et préparer la base de données

Installez MySQL Server 8 ou plus récent avec le gestionnaire de paquets de votre système Unix, puis démarrez le service MySQL. Sur un système utilisant `systemd`, le service s'appelle généralement `mysql` ou `mysqld` :

```bash
sudo systemctl enable --now mysql
mysql --version
```

Si le service porte le nom `mysqld`, remplacez `mysql` par `mysqld` dans la commande. `mysql --version` vérifie que le client MySQL est disponible.

Connectez-vous au serveur avec un compte administrateur MySQL :

```bash
mysql -u root -p
```

Ces commandes peuvent varier selon le système d'exploitation.

Dans l'invite MySQL, vérifiez que le serveur est en version 8 ou supérieure, puis créez la base de données et un utilisateur applicatif disposant uniquement des privilèges nécessaires aux opérations courantes :

```sql
SELECT VERSION();
CREATE DATABASE chatop_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'chatop_app'@'localhost' IDENTIFIED BY 'mot_de_passe_fort';
GRANT SELECT, INSERT, UPDATE, DELETE ON chatop_db.* TO 'chatop_app'@'localhost';
EXIT;
```

Le schéma est créé séparément par un compte administrateur, depuis la racine du dépôt :

```bash
mysql -u root -p chatop_db < database/schema.sql
```

Le script de référence est [`database/schema.sql`](database/schema.sql). Hibernate est configuré avec `spring.jpa.hibernate.ddl-auto=none` : le schéma n'est ni créé ni modifié automatiquement.

### 3.2 Variables d'environnement (`.env`)

Copier `.env.example` vers `.env` à la racine du projet et renseigner vos valeurs :

```properties
# Base de données
MYSQL_URL=jdbc:mysql://localhost:3306/chatop_db
MYSQL_USER=chatop_app
MYSQL_PASSWORD=mot_de_passe_fort

# Clé secrète d'au moins 32 caractères pour HS256
JWT_KEY=une-cle-secrete-d-au-moins-32-caracteres
```

Ne versionnez pas le fichier `.env` ni les secrets qu'il contient.

---

## 4. Lancement et tests

### Installer les dépendances et construire le projet

Depuis la racine du dépôt, exécutez :

```bash
./mvnw install
```

Maven Wrapper télécharge Maven et les dépendances manquantes, compile le projet, exécute les tests et installe l'artefact dans le dépôt Maven local. Cette étape peut être plus longue lors de la première exécution.

### Démarrer le serveur (port `3001`)

```bash
./mvnw spring-boot:run
```

L'API écoute sur `http://localhost:3001` (port attendu par le proxy Angular `proxy.config.json`).

### Lancer les tests unitaires

```bash
./mvnw test
```

---

## 5. Endpoints disponibles

Toutes les routes `/api/**` exigent un header `Authorization: Bearer <token>`, sauf `/api/auth/register` et `/api/auth/login`.

| Verbe | Route | Auth | Description |
|---|---|---|---|
| `POST` | `/api/auth/register` | Public | Inscription d'un utilisateur et retour d'un JWT |
| `POST` | `/api/auth/login` | Public | Connexion et retour d'un JWT |
| `GET` | `/api/auth/me` | JWT | Informations de l'utilisateur connecté |
| `GET` | `/api/user/{id}` | JWT | Informations publiques d'un utilisateur |
| `GET` | `/api/rentals` | JWT | Liste de toutes les locations |
| `GET` | `/api/rentals/{id}` | JWT | Détail d'une location |
| `POST` | `/api/rentals` | JWT | Création d'une location (`multipart/form-data` + image) |
| `PUT` | `/api/rentals/{id}` | JWT | Mise à jour d'une location (`multipart/form-data`, propriétaire uniquement) |
| `POST` | `/api/messages` | JWT | Envoi d'un message au propriétaire d'une location |
| `GET` | `/uploads/**` | Public | Accès aux images uploadées sur disque (`uploads/`) |

### Documentation Swagger / OpenAPI

- Interface Swagger UI : `http://localhost:3001/swagger-ui.html`
- Spécification OpenAPI JSON : `http://localhost:3001/v3/api-docs`
- Swagger UI et la spécification OpenAPI sont accessibles publiquement, sans jeton JWT.

#### Schéma multipart de `POST /api/rentals`

Le schéma `multipart/form-data` de `POST /api/rentals` est déclaré explicitement dans `RentalController` via `@Operation(requestBody = ...)` et la classe de documentation `RentalCreateRequestDoc`, au lieu d'être inféré depuis `RentalRequestDTO`.

Ce choix évite de déplacer `MultipartFile picture` dans `RentalRequestDTO`, qui est partagé avec `PUT /api/rentals/{id}` : le code d'exécution (DTO, contrôleur, service) reste inchangé et le schéma du `PUT` n'expose pas de champ image inutilisé. Springdoc 3.2.1 ne fusionne pas un `@RequestParam MultipartFile` séparé dans le schéma inféré d'un `@ModelAttribute`, et une simple mise à jour de springdoc ne corrige pas ce comportement à ce jour.

Contrepartie assumée : `RentalCreateRequestDoc` duplique la forme des champs texte de `RentalRequestDTO` pour la documentation ; toute évolution de `RentalRequestDTO` (ajout, renommage ou changement de type d'un champ) doit être reportée dans `RentalCreateRequestDoc` et vérifiée sur `/v3/api-docs` ou dans Swagger UI. La validation d'exécution reste inchangée : `FileStorageService.storeImage` exige une image pour `POST`.

### Fichiers uploadés

Les images sont stockées dans `uploads/`. Ce dossier est créé automatiquement lors du premier téléversement et les fichiers sont servis publiquement sous `/uploads/**`.

## 6. Contrat et décisions de conception

- Les créations et mises à jour de locations répondent `200` et retournent un corps `{"message":"Rental created !"}` ou `{"message":"Rental updated !"}`, conformément au contrat utilisé par le front et Mockoon.
- La validation Spring de `RentalRequestDTO` est exécutée par `@Valid @ModelAttribute` dans le contrôleur. Un payload invalide répond donc `400` avant les contrôles d'existence (`404`) et de propriété (`403`) dans le service.
- Les réponses `403`, `404` et `500` incluent un `errorCode` en extension au contrat Mockoon.

## 7. Erreurs HTTP

| Cas | Statut | Corps |
|---|---:|---|
| Identifiants de connexion invalides | 401 | `{"message":"error"}` |
| Validation ou requête mal formée | 400 | `{}` |
| Mise à jour par un non-propriétaire | 403 | `{"errorCode":"FORBIDDEN","message":"..."}` |
| Ressource ou route inconnue | 404 | `{"errorCode":"NOT_FOUND","message":"..."}` |
| Méthode HTTP non supportée | 405 | `{"errorCode":"METHOD_NOT_ALLOWED","message":"HTTP method not supported"}` |
| Type de contenu non supporté | 415 | `{"errorCode":"UNSUPPORTED_MEDIA_TYPE","message":"Content type not supported"}` |
| Erreur serveur inattendue | 500 | `{"errorCode":"INTERNAL_ERROR","message":"Internal server error"}` |
