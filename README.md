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

---

## 3. Installation et configuration

### 3.1 Base de données

Créer la base de données MySQL puis exécuter le script de schéma fourni dans `specs/script.sql` :

```sql
CREATE DATABASE chatop_db;
USE chatop_db;
-- Exécuter ensuite le contenu de specs/script.sql
```

Hibernate est configuré avec `spring.jpa.hibernate.ddl-auto=none` : le schéma n'est ni créé ni modifié automatiquement.

### 3.2 Variables d'environnement (`.env`)

Copier `.env.example` vers `.env` à la racine du projet et renseigner vos valeurs :

```properties
# Database
MYSQL_URL=jdbc:mysql://localhost:3306/chatop_db
MYSQL_USER=your_db_user
MYSQL_PASSWORD=your_db_password

# JWT (clé secrète d'au moins 32 caractères pour HS256)
JWT_KEY=change-me-to-a-long-random-secret
```

---

## 4. Lancement et tests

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
