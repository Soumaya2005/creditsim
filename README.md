# CreditSim — Simulateur de prêt avec évaluation automatique du risque

PFA EMSI — encadrant : M. Said WAHID — équipe : Soumaya Rizaoui, EL Kasmi Nouhaila

Application web Spring Boot : un client remplit une demande de crédit (revenus, âge, montant, durée), le système calcule un score de risque et une décision préliminaire (accord, refus, étude manuelle) avec un taux proposé, puis le gestionnaire valide ou rejette.

## Structure

- `backend/` : API REST Spring Boot (controllers, services, repositories, entities, scoring) + `Dockerfile`
- `frontend/` : interface web (HTML + Bootstrap + JavaScript) qui appelle l'API, servie par Nginx + `Dockerfile`
- `docs/` : cahier des charges, backlog, UML, comptes rendus de séance
- `docker-compose.yml` : lance backend + frontend ensemble
- `.github/workflows/ci.yml` : pipeline CI/CD (GitHub Actions)

Le navigateur ne parle qu'au frontend : Nginx (ou `dev-server.js` en développement) sert les pages et relaie
les appels `/api/...` vers le backend. L'authentification repose sur une session (cookie).

## Méthode

Scrum, sprints de 2 semaines.

- Backlog Jira : https://rzasoumaya-1795190050296.atlassian.net/jira/software/projects/SCRUM/boards/1/backlog
- Copie du backlog : `docs/backlog.xlsx` (et `docs/backlog.csv`)

## Branches et commits

- `main` : version stable ; `develop` : intégration 
- Merge vers `develop` par pull request relue par l'autre membre
- Commits : `feat(scoring): ...`, `fix: ...`, `docs: ...`, `test: ...`

## Lancement

### Avec Docker (recommandé)

Prérequis : Docker Desktop.

```bash
docker compose up --build
```

Ouvrir http://localhost:4200. Comptes créés au démarrage :

| Rôle | Email | Mot de passe |
|---|---|---|
| Administrateur | `admin@creditsim.com` | `Admin1234!` |
| Gestionnaire | `gestionnaire@creditsim.com` | `Gestion1234!` |

Les clients s'inscrivent depuis la page d'inscription. La base PostgreSQL est conservée dans un volume Docker
(`docker compose down -v` la supprime). Arrêt : `docker compose down`.

L'analyse IA utilise Ollama (modèle `llama3`). Par défaut le conteneur contacte l'Ollama installé sur ta machine
(`http://host.docker.internal:11434`). Pour lancer Ollama dans Docker : `docker compose --profile ia up --build`
avec la variable `OLLAMA_URL=http://ollama:11434`, puis `docker compose exec ollama ollama pull llama3`.

### Sans Docker (développement)

Prérequis : JDK 21 (ou 17+), Node.js 18+, Docker (pour la base de données).

```bash
# Terminal 0 : base PostgreSQL sur localhost:5432
docker compose up -d db

# Terminal 1 : backend sur http://localhost:8080
cd backend
./mvnw spring-boot:run        # Windows : mvnw.cmd spring-boot:run

# Terminal 2 : frontend sur http://localhost:4200 (relaie /api vers le backend)
cd frontend
node dev-server.js
```

Dans IntelliJ, ouvrir le fichier `backend/pom.xml` comme projet Maven.

## CI/CD

Le pipeline `.github/workflows/ci.yml` s'exécute à chaque push et pull request :

1. **backend** : compilation et tests (`mvn verify`, Java 21) ;
2. **frontend** : vérification de la syntaxe JavaScript ;
3. **docker** : construction des images, démarrage de la pile avec `docker compose` et test de bout en bout
   (page d'accueil, API protégée, connexion admin via Nginx). Sur `main` et sur les tags `v*`, les images sont
   publiées sur GitHub Container Registry (`ghcr.io/<propriétaire>/creditsim-backend` et `creditsim-frontend`).

## Technologies utilisées

| Domaine | Technologie |
|---|---|
| Langage | Java 21 |
| Framework backend | Spring Boot (Spring Web, Spring Data JPA) |
| Sécurité | Spring Security, JWT |
| Base de données | PostgreSQL |
| Gestion de projet | Scrum, Jira |
| Versionnement | Git, GitHub |
| Documentation |  LaTeX |
