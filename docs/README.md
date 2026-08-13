# LabéStages

Application Web de gestion des projets et stages de fin de cycle — Université de Labé, Licence 3 Informatique.

Architecture client/serveur :

- **Front-end** : Angular (SPA), Tailwind CSS, formulaires réactifs, HttpClient, Interceptor JWT
- **Back-end** : Spring Boot 3 (API REST), Spring Security (JWT), Spring Data JPA, Swagger UI
- **Base de données** : PostgreSQL
- **Déploiement** : Docker & Docker Compose

---

## 1. Structure du projet

```text
labe-stages/
├── backend/                 # API REST Spring Boot
│   ├── pom.xml
│   └── src/main/java/com/labe/stages/
│       ├── entity/          # Etudiant, Encadreur, Theme, StatutTheme
│       ├── repository/      # Interfaces Spring Data JPA
│       ├── service/         # Logique métier + règles de validation
│       ├── controller/      # Endpoints REST
│       ├── exception/       # Gestion centralisée des erreurs
│       └── dto/             # DashboardDTO
│   └── src/main/resources/application.properties
├── frontend/                 # SPA Angular
│   └── src/app/
│       ├── models/           # Interfaces TypeScript
│       ├── services/         # Appels HTTP vers l'API
│       └── components/       # dashboard, etudiants, encadreurs, themes
└── docs/
    ├── README.md
    ├── NOTE_DE_CONCEPTION.md
    └── LabeStages.postman_collection.json
```

## 2. Prérequis

- JDK 17+
- Maven 3.9+
- Node.js 18+ et npm
- Angular CLI (`npm install -g @angular/cli`)
- PostgreSQL 14+ (pour le mode dev)
- Docker & Docker Compose (pour le déploiement conteneurisé)

## 3. Installation et lancement du Back-end

### 3.1. Créer la base de données PostgreSQL

```sql
CREATE DATABASE labe_stages;
```

### 3.2. Configurer la connexion

Modifier si besoin `backend/src/main/resources/application.properties` :

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/labe_stages
spring.datasource.username=postgres
spring.datasource.password=postgres
```

### 3.3. Lancer l'application

```bash
cd backend
mvn spring-boot:run
```

L'API démarre sur **<http://localhost:8080>**. Les tables sont créées automatiquement au démarrage (`ddl-auto=update`).

## 4. Installation et lancement du Front-end

```bash
cd frontend
npm install
ng serve
```

L'application est accessible sur **<http://localhost:4200>**.

## 4bis. Lancement via Docker (Recommandé)

```bash
cp .env.example .env
docker-compose up -d --build
```

- **Frontend** : <http://localhost>
- **Backend / API** : <http://localhost:8080>
- **Swagger UI** : <http://localhost:8080/swagger-ui.html>

## 5. Fonctionnalités

- **Authentification & Sécurité** : Connexion via JWT, routes Angular protégées par AuthGuard. Gestion automatique des comptes utilisateurs (Étudiants, Encadreurs, Admin).
- **Tableaux de bord (Dashboards)** : Vues spécifiques selon le rôle (Admin, Encadreur, Étudiant) avec statistiques dynamiques, jauges de capacité, et UI "glassmorphism" premium.
- **Étudiants** : CRUD, recherche, unicité du matricule/e-mail, auto-création du compte de connexion.
- **Encadreurs** : CRUD, spécialité, suivi de capacité d'encadrement, auto-création du compte.
- **Thèmes/Projets** : CRUD, affectation, changement de statut (`EN_ATTENTE`, `VALIDE`, `REJETE`, `SOUTENU`).
- **Kanban interactif** : Gestion visuelle des tâches de stage par Drag & Drop avec création rapide de tâches.
- **Gestion documentaire** : Soumission (upload) et téléchargement (download) des rapports de stage au format PDF (max 20 Mo) limités selon le statut du projet.
- **Standardisation des Erreurs** : Utilisation du standard RFC 7807 (`ProblemDetail`) pour toutes les erreurs backend.
- **Documentation API** : Auto-générée avec Swagger UI.

## 6. Endpoints de l'API REST

| Ressource  | Méthode             | URL                                 | Description                     |
| ---------- | ------------------- | ----------------------------------- | ------------------------------- |
| Auth       | POST                | `/api/v1/auth/register`             | Créer un nouvel utilisateur     |
| Auth       | POST                | `/api/v1/auth/authenticate`         | Obtenir un token JWT            |
| Étudiants  | GET                 | `/api/etudiants`                    | Liste (optionnel `?q=recherche`)|
| Étudiants  | GET                 | `/api/etudiants/{id}`               | Détail                          |
| Étudiants  | POST                | `/api/etudiants`                    | Création (crée aussi le compte) |
| Étudiants  | PUT                 | `/api/etudiants/{id}`               | Modification                    |
| Étudiants  | DELETE              | `/api/etudiants/{id}`               | Suppression                     |
| Encadreurs | GET/POST/PUT/DELETE | `/api/encadreurs[/{id}]`            | CRUD complet (crée le compte)   |
| Thèmes     | GET/POST/PUT/DELETE | `/api/themes[/{id}]`                | CRUD complet                    |
| Thèmes     | PATCH               | `/api/themes/{id}/statut`           | Changement de statut            |
| Rapports   | POST                | `/api/themes/{id}/rapport`          | Soumettre un rapport PDF        |
| Rapports   | GET                 | `/api/themes/{id}/rapport/download` | Télécharger le rapport PDF      |
| Tâches     | GET/POST/PUT/DELETE | `/api/themes/{id}/taches[/{tId}]`   | CRUD des tâches (Kanban)        |
| Dashboard  | GET                 | `/api/dashboard/stats`              | Statistiques selon le rôle      |

Codes HTTP utilisés : `200 OK`, `201 Created`, `204 No Content`, `400 Bad Request` (validation), `401 Unauthorized`, `403 Forbidden`, `404 Not Found`, `409 Conflict` (règle métier), `500 Internal Server Error`.

## 7. Tests

Voir `docs/LabeStages.postman_collection.json` (à importer dans Postman) ainsi que le tableau de tests dans `NOTE_DE_CONCEPTION.md`.

## 8. Limites connues

- La suppression d'un étudiant/encadreur ayant des thèmes associés doit être gérée soit par archivage, soit par suppression en cascade (non implémenté).

## 9. Auteur

Étudiant(e) — Licence 3 Informatique — Université de Labé — 2026.
