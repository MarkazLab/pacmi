# Job Matching Platform

> Plateforme intelligente d'analyse de CV et de recommandation d'offres d'emploi.

**Version documentaire :** 0.1.0  
**Statut :** socle technique initialisé ; intégration inter-services à valider  
**Environnement de référence :** Windows 10/11, Java 17, Maven.

## Sommaire

1. [Présentation](#1-présentation)
2. [Vision et périmètre](#2-vision-et-périmètre)
3. [Architecture](#3-architecture)
4. [Stack technique](#4-stack-technique)
5. [Prérequis](#5-prérequis)
6. [Structure du dépôt](#6-structure-du-dépôt)
7. [Initialisation](#7-initialisation)
8. [Configuration](#8-configuration)
9. [Démarrage](#9-démarrage)
10. [Vérifications](#10-vérifications)
11. [Communication inter-services](#11-communication-inter-services)
12. [Base de données](#12-base-de-données)
13. [Sécurité](#13-sécurité)
14. [Git et conventions](#14-git-et-conventions)
15. [État d'avancement](#15-état-davancement)
16. [Feuille de route](#16-feuille-de-route)
17. [Dépannage](#17-dépannage)
18. [Documentation utile](#18-documentation-utile)

---

## 1. Présentation

Job Matching Platform est une plateforme qui analyse le CV d'un candidat, construit un profil professionnel structuré, recherche des offres d'emploi auprès de plusieurs sources accessibles et classe les cinq offres les plus pertinentes.

Le matching doit prendre en compte les compétences, l'expérience, le métier, la formation, la localisation et les préférences du candidat. Le résultat doit être explicable : score d'adéquation, points forts, compétences détectées et écarts avec l'annonce.

> Le pourcentage affiché est une estimation de compatibilité entre le profil connu et les critères détectés dans une annonce. Ce n'est ni une probabilité d'embauche ni une garantie que l'annonce est toujours ouverte.

## 2. Vision et périmètre

### Vision

Permettre à chaque candidat d'identifier plus facilement les opportunités professionnelles qui correspondent à son parcours, grâce à une analyse intelligente de son CV et à un classement transparent des offres disponibles.

### Objectifs

- Réduire le temps consacré à la recherche manuelle d'emploi.
- Structurer les compétences et expériences présentes dans un CV.
- Rechercher des annonces sur plusieurs sources accessibles et autorisées.
- Classer les offres selon leur adéquation au profil.
- Expliquer les scores et rendre visibles les écarts de compétences.
- Rediriger le candidat vers l'annonce originale.

### Fonctionnalités prévues

1. Création de compte et authentification.
2. Dépôt d'un CV PDF ou DOCX.
3. Extraction et structuration des informations du CV.
4. Vérification et correction du profil par le candidat.
5. Définition des métiers, localisations et préférences.
6. Collecte d'offres depuis des sources autorisées.
7. Normalisation et déduplication des annonces.
8. Vérification de la fraîcheur et du statut lorsque la source le permet.
9. Matching entre profil et annonces.
10. Classement des cinq meilleures offres avec explications.

### Hors périmètre du premier MVP

- Candidature automatique sans validation du candidat.
- Garantie d'exhaustivité de toutes les offres sur Internet.
- Garantie qu'une annonce est encore ouverte sans confirmation de sa source.
- Prédiction de la décision d'un recruteur ou de la probabilité d'embauche.
- Application mobile native.

## 3. Architecture

Le projet est organisé en monorepo. Chaque composant a une responsabilité distincte.

```text
                  +---------------------------+
                  | Angular Web App :4200     |
                  | Interface utilisateur     |
                  +-------------+-------------+
                                |
                             HTTP/REST
                                |
                  +-------------v-------------+
                  | Spring Boot API :8080     |
                  | API métier / orchestration|
                  +----------+-----------+----+
                             |           |
                         JDBC/JPA     HTTP interne
                             |           |
                 +-----------v--+   +----v----------------+
                 | PostgreSQL   |   | Python / FastAPI    |
                 | + pgvector   |   | Service IA :8000    |
                 +--------------+   +---------------------+
```

| Composant | Responsabilité |
|---|---|
| Angular | Interface, formulaires, dépôt du CV et affichage des recommandations |
| Spring Boot | API principale, règles métier, sécurité, orchestration et persistance |
| FastAPI | Traitements documentaires et IA spécialisés |
| PostgreSQL | Données relationnelles et structurées |
| pgvector | Stockage et recherche de représentations vectorielles |
| Docker Compose | Démarrage local des dépendances d'infrastructure |

Le MVP repose sur un backend Spring Boot organisé en modules métier et un service IA Python séparé. Cette séparation permet de faire évoluer les traitements IA sans complexifier prématurément l'architecture.

## 4. Stack technique

| Technologie | Choix de référence |
|---|---|
| OS de développement | Windows 10/11 |
| Java | 17 |
| Maven | 3.9+ recommandé |
| Spring Boot | 3.5.x compatible Java 17 |
| Angular | 22 selon la configuration proposée |
| Node.js | Version compatible avec Angular retenu |
| Python | 3.12 |
| FastAPI | Version installée dans l'environnement virtuel |
| PostgreSQL | 17 |
| pgvector | Image `pgvector/pgvector:pg17` |
| Docker Desktop | Backend WSL 2 recommandé |
| Git | Version stable |

**À vérifier dans le dépôt :** les versions réellement installées doivent correspondre à celles déclarées dans `pom.xml`, `package.json` et les fichiers Python. Pour Angular/Node.js, consulter la matrice officielle de compatibilité. Spring Boot doit rester sur une version 3.x compatible avec Java 17.

## 5. Prérequis

Installer et rendre accessibles depuis PowerShell :

- Git ;
- JDK 17 ;
- Maven 3.9+ ou Maven Wrapper ;
- Node.js et npm compatibles avec Angular ;
- Angular CLI correspondant au projet ;
- Python 3.12 ;
- Docker Desktop avec WSL 2.

Vérifier les installations :

```powershell
java -version
javac -version
mvn -version
node -version
npm -version
python --version
git --version
docker --version
docker compose version
```

## 6. Structure du dépôt

```text
job-matching-platform/
├── frontend/
│   └── web-app/                 # Application Angular
├── backend/
│   └── core-api/                # API Spring Boot
├── ai-service/
│   └── cv-matching-service/     # Service Python / FastAPI
├── infrastructure/
│   ├── database/
│   │   └── init.sql
│   └── docker/
├── docs/
│   ├── architecture/
│   ├── api/
│   └── decisions/
├── .env.example
├── .gitignore
├── docker-compose.yml
└── README.md
```

### Organisation Angular cible

```text
src/app/
├── core/          # guards, interceptors, services, models
├── features/
│   ├── authentication/
│   ├── dashboard/
│   ├── cv-analysis/
│   ├── candidate-profile/
│   ├── job-search/
│   └── recommendations/
├── shared/        # composants, pipes, directives
├── layouts/
└── app.routes.ts
```

### Organisation Spring Boot cible

```text
com/jobmatch/core/
├── config/
├── common/
│   ├── controller/
│   ├── service/
│   ├── exception/
│   └── response/
├── modules/
│   ├── authentication/
│   ├── user/
│   ├── candidate/
│   ├── cv/
│   ├── job/
│   ├── jobsource/
│   ├── matching/
│   └── recommendation/
└── CoreApiApplication.java
```

Chaque module métier pourra contenir `controller`, `service`, `repository`, `entity`, `dto` et `mapper`. Créer les classes progressivement, lorsqu'elles sont nécessaires.

### Organisation FastAPI cible

```text
cv-matching-service/
├── app/
│   ├── api/
│   ├── core/
│   ├── schemas/
│   ├── services/
│   └── main.py
├── tests/
├── requirements.txt
└── README.md
```

Si le service utilise actuellement un `main.py` à sa racine, le conserver jusqu'à une refactorisation dédiée.

## 7. Initialisation

Toutes les commandes ci-dessous sont prévues pour PowerShell.

### 7.1 Créer le dépôt

```powershell
New-Item -ItemType Directory -Force C:\Projects\job-matching-platform
Set-Location C:\Projects\job-matching-platform
git init
```

### 7.2 Créer les répertoires

```powershell
$directories = @(
  "frontend", "backend", "ai-service",
  "infrastructure\database", "infrastructure\docker",
  "docs\architecture", "docs\api", "docs\decisions"
)
foreach ($directory in $directories) {
  New-Item -ItemType Directory -Force -Path $directory
}
```

### 7.3 Générer Angular

```powershell
npm install -g @angular/cli@22

ng new web-app `
  --directory frontend/web-app `
  --routing `
  --style=scss `
  --standalone `
  --skip-git
```

Démarrer :

```powershell
Set-Location frontend/web-app
npm start
```

URL : http://localhost:4200

### 7.4 Générer Spring Boot

Utiliser [Spring Initializr](https://start.spring.io/) :

| Paramètre | Valeur |
|---|---|
| Project | Maven |
| Language | Java |
| Spring Boot | 3.5.x compatible Java 17 |
| Group | `com.jobmatch` |
| Artifact | `core-api` |
| Package | `com.jobmatch.core` |
| Packaging | Jar |
| Java | 17 |

Dépendances initiales :

- Spring Web
- Spring Data JPA
- PostgreSQL Driver
- Spring Validation
- Spring Boot Actuator

Décompresser le projet généré dans `backend/core-api`. Spring Security sera ajouté lors de la mise en place de l'authentification. Ajouter `spring-boot-starter-jdbc` si `JdbcTemplate` n'est pas disponible via les dépendances existantes.

### 7.5 Initialiser FastAPI

```powershell
Set-Location ai-service
New-Item -ItemType Directory -Force cv-matching-service
Set-Location cv-matching-service

python -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install --upgrade pip
pip install fastapi "uvicorn[standard]" pydantic-settings
pip freeze > requirements.txt
```

Si PowerShell bloque l'activation :

```powershell
Set-ExecutionPolicy -Scope CurrentUser RemoteSigned
```

Créer `main.py` :

```python
from fastapi import FastAPI

app = FastAPI(
    title="Job Matching AI Service",
    description="Service d'analyse de CV et de matching d'offres",
    version="0.1.0"
)

@app.get("/health")
def health():
    return {
        "status": "UP",
        "service": "cv-matching-service"
    }

@app.get("/")
def root():
    return {"message": "Job Matching AI Service is running"}
```

Démarrer :

```powershell
uvicorn main:app --reload --port 8000
```

URLs : http://localhost:8000, http://localhost:8000/health et http://localhost:8000/docs.

## 8. Configuration

Créer `.env.example` à la racine :

```env
DB_PASSWORD=change_me
DB_URL=jdbc:postgresql://localhost:5432/jobmatching
DB_USERNAME=jobmatching
AI_SERVICE_URL=http://localhost:8000
```

Créer une copie locale `.env` et adapter les valeurs. **Ne jamais versionner `.env`.**

Docker Compose charge automatiquement `.env` pour interpoler son YAML. En revanche, Spring Boot démarré directement depuis PowerShell ou un IDE ne charge pas automatiquement ce fichier. Définir ses variables dans la session ou dans la configuration de lancement :

```powershell
$env:DB_URL = "jdbc:postgresql://localhost:5432/jobmatching"
$env:DB_USERNAME = "jobmatching"
$env:DB_PASSWORD = "local_dev_password"
$env:AI_SERVICE_URL = "http://localhost:8000"
```

Exemple `application.yml` :

```yaml
spring:
  application:
    name: core-api
  datasource:
    url: ${DB_URL:jdbc:postgresql://localhost:5432/jobmatching}
    username: ${DB_USERNAME:jobmatching}
    password: ${DB_PASSWORD:local_dev_password}
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false
    properties:
      hibernate:
        format_sql: true

server:
  port: 8080

ai:
  service:
    base-url: ${AI_SERVICE_URL:http://localhost:8000}

management:
  endpoints:
    web:
      exposure:
        include: health,info
```

`ddl-auto: validate` suppose que le schéma existe. Ajouter Flyway et une première migration SQL avant de créer les entités métier.

## 9. Démarrage

Ouvrir quatre terminaux PowerShell.

**Terminal 1 — PostgreSQL**

```powershell
docker compose up -d
docker compose ps
```

**Terminal 2 — Spring Boot**

```powershell
Set-Location backend/core-api
.\mvnw.cmd spring-boot:run
```

Le Maven Wrapper doit être présent dans le projet généré. Sinon, utiliser `mvn spring-boot:run` si Maven est installé.

**Terminal 3 — FastAPI**

```powershell
Set-Location ai-service/cv-matching-service
.\.venv\Scripts\Activate.ps1
uvicorn main:app --reload --port 8000
```

**Terminal 4 — Angular**

```powershell
Set-Location frontend/web-app
npm start
```

## 10. Vérifications

| Composant | Vérification | Résultat attendu |
|---|---|---|
| Angular | http://localhost:4200 | Page Angular |
| Spring Boot | http://localhost:8080/actuator/health | Santé Actuator |
| FastAPI | http://localhost:8000/health | JSON `status: UP` |
| FastAPI Swagger | http://localhost:8000/docs | Documentation interactive |
| PostgreSQL | `docker compose ps` | Conteneur `healthy` |

Vérifier PostgreSQL :

```powershell
docker exec -it jobmatching-postgres `
  psql -U jobmatching -d jobmatching `
  -c "SELECT version();"
```

Vérifier pgvector :

```powershell
docker exec -it jobmatching-postgres `
  psql -U jobmatching -d jobmatching `
  -c "SELECT extname FROM pg_extension WHERE extname = 'vector';"
```

Le résultat doit contenir `vector`.

## 11. Communication inter-services

L'intégration initiale prévoit un endpoint Spring Boot qui vérifie PostgreSQL et FastAPI.

### 11.1 Client HTTP

`config/RestClientConfig.java` :

```java
package com.jobmatch.core.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {
    @Bean
    public RestClient aiRestClient(
            RestClient.Builder builder,
            @Value("${ai.service.base-url}") String baseUrl
    ) {
        return builder.baseUrl(baseUrl).build();
    }
}
```

### 11.2 Service de santé

`common/service/SystemHealthService.java` :

```java
package com.jobmatch.core.common.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class SystemHealthService {
    private final JdbcTemplate jdbcTemplate;
    private final RestClient aiRestClient;

    public SystemHealthService(
            JdbcTemplate jdbcTemplate,
            RestClient aiRestClient
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.aiRestClient = aiRestClient;
    }

    public Map<String, Object> checkHealth() {
        boolean databaseStatus = checkDatabase();
        boolean aiStatus = checkAiService();

        Map<String, Object> services = new LinkedHashMap<>();
        services.put("database", Map.of(
                "status", databaseStatus ? "UP" : "DOWN"
        ));
        services.put("ai-service", Map.of(
                "status", aiStatus ? "UP" : "DOWN"
        ));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("application", "core-api");
        result.put("status",
                databaseStatus && aiStatus ? "UP" : "DEGRADED");
        result.put("services", services);
        return result;
    }

    private boolean checkDatabase() {
        try {
            Integer value = jdbcTemplate.queryForObject(
                    "SELECT 1", Integer.class);
            return value != null && value == 1;
        } catch (Exception exception) {
            return false;
        }
    }

    private boolean checkAiService() {
        try {
            Map<?, ?> response = aiRestClient.get()
                    .uri("/health")
                    .retrieve()
                    .body(Map.class);
            return response != null
                    && "UP".equals(response.get("status"));
        } catch (Exception exception) {
            return false;
        }
    }
}
```

### 11.3 Contrôleur

`common/controller/SystemHealthController.java` :

```java
package com.jobmatch.core.common.controller;

import com.jobmatch.core.common.service.SystemHealthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/system")
public class SystemHealthController {
    private final SystemHealthService healthService;

    public SystemHealthController(SystemHealthService healthService) {
        this.healthService = healthService;
    }

    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> result = healthService.checkHealth();
        boolean up = "UP".equals(result.get("status"));

        return ResponseEntity.status(
                up ? HttpStatus.OK : HttpStatus.SERVICE_UNAVAILABLE
        ).body(result);
    }
}
```

### 11.4 Tester l'intégration

Démarrer PostgreSQL et FastAPI, puis Spring Boot.

```powershell
Invoke-RestMethod `
  -Uri "http://localhost:8080/api/v1/system/health"
```

Réponse attendue lorsque les deux dépendances sont disponibles :

```json
{
  "application": "core-api",
  "status": "UP",
  "services": {
    "database": {"status": "UP"},
    "ai-service": {"status": "UP"}
  }
}
```

Si une dépendance est indisponible, le contrôleur renvoie `503 Service Unavailable` et `DEGRADED`.

Cet endpoint est un contrôle d'intégration initial. Pour la production, séparer les contrôles de vivacité et de disponibilité, ajouter des délais d'attente et éviter de solliciter les dépendances à chaque contrôle de santé.

### Endpoints du socle

| Méthode | Endpoint | Composant | Rôle |
|---|---|---|---|
| GET | `/` | FastAPI | Vérifier que le service répond |
| GET | `/health` | FastAPI | Santé du service IA |
| GET | `/actuator/health` | Spring Boot | Santé Actuator |
| GET | `/api/v1/system/health` | Spring Boot | Santé PostgreSQL et FastAPI |

## 12. Base de données

Le choix retenu est PostgreSQL 17 avec pgvector.

- PostgreSQL stockera les utilisateurs, profils, CV, compétences, sources, offres et résultats de matching.
- pgvector stockera les embeddings de profils et d'offres pour la recherche de similarité.

Créer `infrastructure/database/init.sql` :

```sql
CREATE EXTENSION IF NOT EXISTS vector;
```

Créer `docker-compose.yml` à la racine :

```yaml
services:
  postgres:
    image: pgvector/pgvector:pg17
    container_name: jobmatching-postgres
    restart: unless-stopped
    environment:
      POSTGRES_DB: jobmatching
      POSTGRES_USER: jobmatching
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data
      - ./infrastructure/database/init.sql:/docker-entrypoint-initdb.d/init.sql:ro
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U jobmatching -d jobmatching"]
      interval: 10s
      timeout: 5s
      retries: 5

volumes:
  postgres_data:
```

Démarrer :

```powershell
docker compose up -d
```

**Note :** les scripts `/docker-entrypoint-initdb.d/` ne sont exécutés qu'à l'initialisation d'un volume de données vide. Si le volume existe déjà, exécuter la création de l'extension manuellement ou utiliser une migration dédiée.

Avant les entités métier, intégrer Flyway et versionner les migrations SQL. Éviter `ddl-auto: update` comme mécanisme de gestion du schéma partagé.

## 13. Sécurité

- Ne jamais versionner `.env`, mots de passe, clés API ou secrets.
- Utiliser des secrets différents en développement, test et production.
- Stocker les CV hors des répertoires publics.
- Valider le type réel, la taille et le contenu des fichiers.
- Prévoir une analyse antivirus lorsque possible.
- Restreindre l'accès aux CV aux utilisateurs autorisés.
- Utiliser HTTPS en environnement exposé.
- Minimiser les données personnelles transmises aux fournisseurs IA.
- Informer les utilisateurs sur l'utilisation et la conservation de leurs données.
- Prévoir la suppression des CV et des comptes.
- Traiter le contenu des CV comme une donnée non fiable ; ne jamais exécuter d'instructions qu'il pourrait contenir.
- Respecter les conditions d'utilisation et les limites des sources d'offres.
- Ne pas contourner CAPTCHA, authentification ou restrictions techniques.
- Conserver la provenance et la date de vérification des annonces.

## 14. Git et conventions

Exemple de `.gitignore` :

```gitignore
.env
.env.*
!.env.example

target/
*.class
*.jar
*.log

node_modules/
dist/
.angular/
coverage/

__pycache__/
*.py[cod]
.venv/
venv/
.pytest_cache/

.idea/
.vscode/
*.iml

.DS_Store
Thumbs.db
uploads/
```

Premier commit :

```powershell
git add .
git commit -m "chore: initialize job matching platform"
```

Conventions de commits recommandées :

- `feat:` nouvelle fonctionnalité ;
- `fix:` correction ;
- `refactor:` restructuration ;
- `test:` tests ;
- `docs:` documentation ;
- `chore:` maintenance et configuration ;
- `build:` dépendances et système de build.

Exemples :

```text
feat(cv): add CV upload endpoint
feat(ai): extract text from PDF documents
feat(matching): calculate candidate-job compatibility
fix(job): prevent duplicate job offers
docs: update API documentation
chore: configure local Docker environment
```

## 15. État d'avancement

Les statuts ci-dessous reflètent le parcours réalisé et les validations rapportées. Les tests détaillés de communication doivent être confirmés par l'exécution effective des endpoints.

| Étape | Description | État |
|---|---|---|
| 1 | Choix de la stack technique | Validé |
| 2 | Environnement Windows et prérequis | Déclaré opérationnel |
| 3 | Création du monorepo et des dossiers | Réalisé |
| 4 | Initialisation Angular | Réalisée |
| 5 | Initialisation Spring Boot / Maven | Réalisée |
| 6 | Initialisation FastAPI | Réalisée |
| 7 | PostgreSQL + pgvector sous Docker | Réalisé |
| 8 | Git et variables locales | À vérifier dans le dépôt |
| 9 | Endpoints de santé des services | Code proposé, validation à confirmer |
| 10 | Test global Spring / PostgreSQL / FastAPI | À confirmer |
| 11 | Communication Angular / Spring Boot | À réaliser |
| 12 | Authentification et gestion des utilisateurs | À réaliser |
| 13 | Upload et stockage sécurisé des CV | À réaliser |
| 14 | Extraction PDF / DOCX | À réaliser |
| 15 | Structuration du profil candidat | À réaliser |
| 16 | Collecte des offres | À réaliser |
| 17 | Normalisation et déduplication | À réaliser |
| 18 | Moteur de matching | À réaliser |
| 19 | Top 5 des recommandations | À réaliser |
| 20 | Tests, sécurité et déploiement | À réaliser |

Ne considérer une étape comme validée que lorsque son comportement a été testé.

## 16. Feuille de route

### Phase 1 — Socle technique

- [x] Définir la stack et l'architecture.
- [x] Préparer l'environnement.
- [x] Initialiser les applications.
- [x] Préparer PostgreSQL et pgvector.
- [ ] Valider les tests de santé et la communication inter-services.
- [ ] Ajouter Flyway et les tests automatisés.

### Phase 2 — Fondations métier et sécurité

- [ ] Modèle utilisateur et candidat.
- [ ] Inscription et connexion.
- [ ] Rôles et autorisations.
- [ ] CORS entre Angular et Spring Boot.
- [ ] Gestion centralisée des erreurs.
- [ ] Documentation OpenAPI.

### Phase 3 — Module CV

- [ ] Upload PDF et DOCX.
- [ ] Validation et stockage privé.
- [ ] Métadonnées et versionnement.
- [ ] Extraction du texte.
- [ ] Structuration des informations professionnelles.
- [ ] Correction du profil par le candidat.

### Phase 4 — Sources d'offres

- [ ] Identifier les sources et vérifier leurs conditions d'accès.
- [ ] Définir un contrat commun de connecteur.
- [ ] Implémenter les premiers connecteurs autorisés.
- [ ] Normaliser les annonces.
- [ ] Dédupliquer les résultats.
- [ ] Suivre la fraîcheur et le statut.

### Phase 5 — Matching

- [ ] Référentiel de compétences.
- [ ] Extraction des compétences des annonces.
- [ ] Génération des embeddings.
- [ ] Règles de scoring.
- [ ] Explication des scores et écarts.
- [ ] Évaluation sur un jeu de données annoté.

### Phase 6 — Recommandations et interface

- [ ] Top 5 des offres.
- [ ] Détail des compatibilités.
- [ ] Filtres et préférences.
- [ ] Liens vers les annonces originales.
- [ ] Historique des recherches.

### Phase 7 — Qualité et production

- [ ] Tests unitaires, intégration et end-to-end.
- [ ] Audit sécurité et confidentialité.
- [ ] Mesure des performances et coûts IA.
- [ ] Pipeline CI/CD.
- [ ] Préproduction et production.
- [ ] Sauvegardes et supervision.

## 17. Dépannage

### Docker ne démarre pas

- Vérifier que Docker Desktop est lancé.
- Vérifier que WSL 2 et la virtualisation sont activés.
- Exécuter `docker info` et consulter les messages d'erreur.

### PostgreSQL ne démarre pas

```powershell
docker compose logs postgres
docker compose ps
```

Vérifier qu'aucun autre service n'utilise le port 5432.

### Spring Boot ne se connecte pas à PostgreSQL

Vérifier que le conteneur est `healthy`, que l'URL JDBC utilise `localhost:5432` lorsque Spring tourne directement sur Windows et que les variables d'environnement sont définies dans le terminal de lancement.

### Maven Wrapper introuvable

Utiliser `mvn spring-boot:run` si Maven est installé, ou régénérer le wrapper dans le projet.

### FastAPI ne démarre pas

```powershell
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
```

### Spring Boot ne joint pas FastAPI

Lorsque les deux services tournent directement sur Windows, utiliser `http://localhost:8000`. S'ils tournent dans des conteneurs, `localhost` désigne le conteneur courant : utiliser le nom DNS du service sur le réseau Docker, par exemple `http://ai-service:8000`, après avoir ajouté ce service au Compose.

### Un port est déjà utilisé

```powershell
netstat -ano | findstr :8080
netstat -ano | findstr :8000
netstat -ano | findstr :4200
netstat -ano | findstr :5432
```

Identifier le processus avant de l'arrêter.

## 18. Documentation utile

- Angular : https://angular.dev/
- Spring Boot : https://docs.spring.io/spring-boot/
- Spring Initializr : https://start.spring.io/
- FastAPI : https://fastapi.tiangolo.com/
- PostgreSQL : https://www.postgresql.org/docs/
- pgvector : https://github.com/pgvector/pgvector
- Docker Desktop : https://docs.docker.com/desktop/
- Docker Compose : https://docs.docker.com/compose/
- Maven : https://maven.apache.org/
- OpenAPI : https://spec.openapis.org/oas/latest.html

---

## Maintenance du README

Ce document décrit l'architecture cible et le parcours d'initialisation. Il doit rester aligné avec le code réellement présent dans le dépôt. Mettre à jour ce README dans le même changement Git lorsqu'une version, une dépendance, une commande ou un endpoint évolue.

**Prochaine étape recommandée :** terminer et automatiser les tests d'intégration de santé, ajouter Flyway et les tests de base, puis développer le module CV : upload sécurisé, stockage et extraction PDF/DOCX.
