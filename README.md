# CreditSim — Simulateur de prêt avec évaluation automatique du risque

PFA EMSI — encadrant : M. Said WAHID — équipe : Soumaya Rizaoui, EL Kasmi Nouhaila

Application web Spring Boot : un client remplit une demande de crédit (revenus, âge, montant, durée), le système calcule un score de risque et une décision préliminaire (accord, refus, étude manuelle) avec un taux proposé, puis le gestionnaire valide ou rejette.

## Structure

- `backend/` : API Spring Boot (controller, service, repository, model, scoring)
- `frontend/` : interfaces client et gestionnaire
- `docs/` : cahier des charges, backlog, UML, comptes rendus de séance

## Méthode

Scrum, sprints de 2 semaines.

- Backlog Jira : https://rzasoumaya-1795190050296.atlassian.net/jira/software/projects/SCRUM/boards/1/backlog
- Copie du backlog : `docs/backlog.xlsx` (et `docs/backlog.csv`)

## Branches et commits

- `main` : version stable ; `develop` : intégration 
- Merge vers `develop` par pull request relue par l'autre membre
- Commits : `feat(scoring): ...`, `fix: ...`, `docs: ...`, `test: ...`

## Lancement

À compléter au sprint 1 (prérequis, base de données, commandes).
## Technologies utilisées

| Domaine | Technologie |
|---|---|
| Langage | Java 21 |
| Framework backend | Spring Boot (Spring Web, Spring Data JPA) |
| Sécurité | Spring Security, JWT |
| Base de données | MySQL ou PostgreSQL (à confirmer) |
| Gestion de projet | Scrum, Jira |
| Versionnement | Git, GitHub |
| Documentation |  LaTeX |
