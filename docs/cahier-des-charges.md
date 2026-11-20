---
title: "Cahier des charges — CreditSim"
subtitle: "PFA EMSI — Simulateur de prêt avec évaluation automatique du risque"
author: "Équipe CreditSim : Soumaya Rizaoui, EL Kasmi Nouhaila — Encadrant : M. Said WAHID"
date: "20 novembre 2026"
lang: fr
---

# 1. Contexte et objectifs

CreditSim est une application web Spring Boot qui permet à un client de simuler un prêt et d'obtenir une décision préliminaire (accord, refus ou étude manuelle) calculée automatiquement, que le gestionnaire valide ensuite.

- Digitaliser la demande de crédit : formulaire en ligne au lieu d'un dossier papier.
- Évaluer le risque automatiquement (capacité de remboursement, taux d'endettement, score).
- Laisser la décision finale au gestionnaire, avec un historique traçable.
- Livrer un projet complet en 4 sprints de 2 semaines (Scrum).

# 2. Acteurs

| Acteur | Rôle | Actions principales |
|-----------|----------------|------------------------------|
| Visiteur | Utilisateur non connecté | Simuler un prêt sans compte, créer un compte |
| Client | Demandeur de crédit | Remplir une demande, suivre son statut, consulter son historique |
| Gestionnaire | Employé de la banque | Consulter les dossiers, valider ou rejeter, commenter |
| Administrateur | Gestion de la plateforme | Gérer les utilisateurs et les paramètres de scoring |

# 3. Périmètre

**Inclus :** inscription et authentification, simulation de prêt, demande de crédit, scoring automatique, validation par le gestionnaire, tableau de bord, notifications par e-mail.

**Exclus (hors PFA) :** paiement réel, signature électronique, intégration à un vrai système bancaire, vérification réelle des pièces d'identité.

# 4. Exigences fonctionnelles

| Réf. | Exigence |
|------|--------------------------------------------|
| EF1 | Le visiteur crée un compte et se connecte (rôles client, gestionnaire, admin). |
| EF2 | Le client simule un prêt : montant, durée, taux → mensualité et coût total. |
| EF3 | Le client soumet une demande : revenus, âge, charges, situation professionnelle, montant et durée demandés. |
| EF4 | Le système calcule un score de risque et une décision préliminaire (accord, refus, étude manuelle). |
| EF5 | Le système propose un taux d'intérêt selon le niveau de risque. |
| EF6 | Le client suit le statut de ses demandes (brouillon, soumise, en étude, acceptée, refusée). |
| EF7 | Le gestionnaire liste, filtre et ouvre les dossiers avec leur score. |
| EF8 | Le gestionnaire valide ou rejette une demande avec un motif. |
| EF9 | L'administrateur gère les utilisateurs et les paramètres de scoring (seuils, taux de base). |
| EF10 | Export d'un dossier en PDF (tableau d'amortissement, décision). |
| EF11 | Le client est notifié par e-mail à chaque changement de statut. |

# 5. Règles métier du scoring (version 1)

Le sujet autorise une API externe ou un moteur de règles. La version 1 utilise un moteur de règles, placé derrière une interface `ScoringService`, afin de pouvoir brancher plus tard une API ou un modèle de machine learning sans modifier le reste du code.

Mensualité : M = C × t / (1 − (1 + t)^(−n)), avec C le capital emprunté, t le taux mensuel et n le nombre de mensualités.

Taux d'endettement = (charges mensuelles + M) / revenus mensuels.

- **Accord :** taux d'endettement sous le seuil (40 %, paramétrable) et score suffisant.
- **Étude manuelle :** cas limite, tranché par le gestionnaire.
- **Refus :** seuil dépassé ou critère éliminatoire (âge hors plage, revenu nul).
- Le taux proposé augmente avec le niveau de risque (faible, moyen, élevé).

# 6. Exigences non fonctionnelles

| Domaine | Exigence |
|---------|----------------------------------------|
| Sécurité | Spring Security, JWT, mots de passe hachés (BCrypt), contrôle d'accès par rôle |
| Performance | Simulation et scoring en moins de 2 secondes |
| Qualité | Tests unitaires du scoring et de la mensualité, couverture visée supérieure à 70 % |
| Traçabilité | Historique des décisions (qui, quand, pourquoi) |
| Ergonomie | Interface responsive, messages d'erreur clairs |
| Maintenabilité | Architecture en couches, API REST documentée avec Swagger/OpenAPI |
| Données | Données de test fictives uniquement |

# 7. Contraintes

- Stack : Java, Spring Boot, base relationnelle (MySQL ou PostgreSQL). Front à confirmer en séance 3 (Angular ou Thymeleaf).
- Méthode Scrum, sprints de 2 semaines, équipe de 2 personnes.
- Livraison d'une démonstration fonctionnelle pour la pré-soutenance.

# 8. Planning

| Sprint | Objectifs | Durée |
|--------|------------------------------------|----------|
| Sprint 0 | Cahier des charges, UML, architecture Spring Boot, modélisation de la base | 2 semaines |
| Sprint 1 | Interface client (formulaire), utilisateurs, base de données des dossiers | 2 semaines |
| Sprint 2 | Module de scoring, calcul du risque, résultats pour le gestionnaire | 2 semaines |
| Sprint 3 | Tests, corrections, documentation, préparation de la soutenance | 2 semaines |
