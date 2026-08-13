# Note de conception — LabéStages

## 1. Contexte et problématique

L'Université de Labé souhaite centraliser le suivi des étudiants de Licence 3 Informatique engagés
dans des projets et stages de fin de cycle. LabéStages est une application Web de type SPA
permettant d'enregistrer les étudiants, gérer les encadreurs et suivre les thèmes de projets,
avec une architecture respectant la séparation Front-end / Back-end / Base de données.

## 2. Acteurs et cas d'utilisation

**Acteur principal** : Gestionnaire du département (secrétariat pédagogique / responsable de filière).

Cas d'utilisation principaux :

- Consulter le tableau de bord (indicateurs globaux)
- Gérer les étudiants (CRUD, recherche)
- Gérer les encadreurs (CRUD)
- Gérer les thèmes/projets (CRUD, affectation étudiant/encadreur, changement de statut)

## 3. Modèle de données

### 3.1. Entités et attributs

#### Étudiant

- id (technique), matricule (unique), nom, prénom, e-mail (unique), niveau (défaut `L3`), dateCreation

#### Encadreur

- id (technique), nom, e-mail (unique), spécialité, disponibilité (entier ≥ 0), dateCreation

#### Thème / Projet

- id (technique), titre (unique), description, domaine, statut (`EN_ATTENTE` | `VALIDE` | `REJETE` | `SOUTENU`), dateCreation
- **rapportPath** : chemin vers le fichier PDF du rapport téléversé.
- Relations : `etudiant` (ManyToOne obligatoire), `encadreur` (ManyToOne obligatoire), `taches` (OneToMany)

#### Tâche (Kanban)

- id (technique), titre, description, statut (`A_FAIRE`, `EN_COURS`, `TERMINE`), dateCreation, dateMiseAJour
- Relations : `theme` (ManyToOne obligatoire)

### 3.2. Relations

- Un **Étudiant** peut avoir plusieurs **Thèmes** (1..N) — en pratique généralement un seul thème actif.
- Un **Encadreur** peut suivre plusieurs **Thèmes** (1..N).
- Un **Thème** est rattaché à exactement un **Étudiant** et un **Encadreur**.
- Un **Thème** peut contenir plusieurs **Tâches** pour le suivi d'avancement.

### 3.3. Schéma conceptuel (résumé)

```text
Etudiant (1) ──────< (N) Theme (N) >────── (1) Encadreur
                           v
                          (N)
                         Tache
```

## 4. Architecture technique

```text
┌──────────────┐         HTTP / JSON          ┌───────────────┐         JDBC         ┌──────────────┐
│  Navigateur  │  <------------------------>  │  API REST     │ <------------------> │  PostgreSQL  │
│  Angular     │      (JWT Interceptor)       │  Spring Boot  │                      │  labe_stages │
│  Tailwind CSS│                              │  Securisé JWT │                      │              │
└──────────────┘                              └───────────────┘                      └──────────────┘
       ^                                              ^                                     ^
       │                                              │                                     │
┌──────┴───────┐                              ┌───────┴───────┐                      ┌──────┴───────┐
│ Docker Nginx │                              │ Docker Backend│                      │ Docker DB    │
└──────────────┘                              └───────────────┘                      └──────────────┘
```

- **Front-end (Angular + Tailwind CSS)** : responsable de l'interface utilisateur (design "glassmorphism"), de la navigation protégée (`AuthGuard`), et de l'appel à l'API via des services injectant le token JWT (`JwtInterceptor`).
- **Back-end (Spring Boot 3)** : expose une API REST sécurisée (Spring Security + JJWT), centralise les erreurs selon la RFC 7807 (`ProblemDetail`) et gère la persistance (Spring Data JPA).
- **Base de données (PostgreSQL)** : persistance relationnelle des ressources.
- **Déploiement (Docker Compose)** : orchestrateur multi-conteneurs assurant l'isolation et la portabilité des trois tiers.

## 5. Choix techniques

| Choix | Justification |
| --- | --- |
| Spring Boot 3 / Java 17 | Standard actuel, écosystème mature, Spring Data JPA simplifie l'accès aux données |
| PostgreSQL | SGBD relationnel robuste, gratuit, bien supporté par Spring |
| Tailwind CSS | Permet un design moderne et responsive (Bento grid, Glassmorphism) sans surcharger les fichiers CSS |
| Spring Security + JWT | Standard de facto pour sécuriser les API REST stateless |
| Gestion des erreurs (RFC 7807) | Utilisation de `ProblemDetail` pour des réponses d'erreur JSON standardisées et exploitables par le Front-end |
| Docker / multi-stage | Images légères (Alpine), sécurité (utilisateur non-root), reproductibilité des environnements |

## 6. Règles de validation implémentées

- **Étudiant** : matricule et e-mail uniques (contrôlés en base + en service), champs obligatoires, format e-mail vérifié, niveau par défaut `L3`.
- **Encadreur** : e-mail unique, spécialité obligatoire, disponibilité ≥ 0.
- **Thème** : titre unique, statut parmi les 4 valeurs autorisées, étudiant et encadreur obligatoires et existants (contrôle d'intégrité applicatif en plus de la contrainte de clé étrangère).

## 7. Difficultés rencontrées et solutions

- **Cohérence des références Étudiant/Encadreur dans un Thème** : le Front-end envoie uniquement l'`id` de l'étudiant/encadreur sélectionné ; le Back-end recharge l'entité complète depuis la base.
- **Support CSS multi-navigateurs** : L'utilisation de `backdrop-filter` pour le glassmorphism nécessitait le préfixe `-webkit-` pour le bon fonctionnement sur iOS/Safari.
- **Inférence de types IDE vs Runtime** : De nombreux faux positifs de type "Null type safety" (Eclipse/JDT) sur les lambdas Spring Security et JJWT (ex: `Claims::getSubject`) ont nécessité des `@SuppressWarnings("null")` car le code était parfaitement sûr à l'exécution.

## 8. Pistes d'évolution

- Gestion de différents rôles d'utilisateurs (SuperAdmin, Secrétariat, Encadreur, Étudiant).
- Pagination et tri des listes.
- Export PDF/Excel des thèmes par statut.
- Notifications par e-mail lors d'un changement de statut de thème.
