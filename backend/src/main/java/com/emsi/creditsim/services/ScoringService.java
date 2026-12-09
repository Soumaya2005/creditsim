package com.emsi.creditsim.services;

import com.emsi.creditsim.entities.DemandeCredit;
import com.emsi.creditsim.entities.StatutDemande;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ScoringService {

    @Autowired
    private OllamaService ollamaService;

    public void evaluerDemande(DemandeCredit demande) {
        // ==========================================================
        // 1. CALCUL DU SCORE EN JAVA (Règles strictes, 100% déterministe)
        // ==========================================================
        int score = 0;

        // A. Taux d'endettement (40 points max)
        double mensualite = demande.getMontant() / demande.getDureeMois();
        double tauxEndettement = ((demande.getChargesMensuelles() + mensualite) / demande.getRevenusMensuels()) * 100;

        if (tauxEndettement < 33) {
            score += 40;
        } else if (tauxEndettement <= 40) {
            score += 20;
        } else {
            // Si > 40%, c'est un critère éliminatoire (score 0 sur cette partie)
        }

        // B. Reste à vivre (30 points max)
        double resteAVivre = demande.getRevenusMensuels() - demande.getChargesMensuelles() - mensualite;
        if (resteAVivre > 1500) {
            score += 30;
        } else if (resteAVivre > 800) {
            score += 15;
        }

        // C. Stabilité professionnelle (20 points max)
        if ("CDI".equals(demande.getSituationPro())) {
            score += 20;
        } else if ("CDD".equals(demande.getSituationPro()) || "Fonctionnaire".equals(demande.getSituationPro())) {
            score += 10;
        }

        // D. Âge (10 points max)
        if (demande.getAge() >= 25 && demande.getAge() <= 55) {
            score += 10;
        } else if (demande.getAge() > 55 && demande.getAge() <= 60) {
            score += 5;
        }

        // E. Décision finale
        StatutDemande decision;
        if (score >= 70) {
            decision = StatutDemande.ACCEPTEE;
        } else if (score >= 40) {
            decision = StatutDemande.EN_ETUDE;
        } else {
            decision = StatutDemande.REFUSEE;
        }

        // Mise à jour de la demande avec le score calculé par Java
        demande.setScoreRisque(score);
        demande.setStatut(decision);

        // ==========================================================
        // 2. JUSTIFICATION PAR OLLAMA (L'IA ne calcule rien, elle explique)
        // ==========================================================
        String prompt = String.format(
                "Tu es un analyste de risque bancaire. Rédige une justification professionnelle en 3 phrases maximum pour expliquer la décision suivante. Ne calcule pas de score, utilise uniquement les données ci-dessous.\n\n" +
                        "Données du client :\n" +
                        "- Revenus : %.2f DH\n" +
                        "- Charges : %.2f DH\n" +
                        "- Mensualité : %.2f DH\n" +
                        "- Taux d'endettement : %.2f %%\n" +
                        "- Situation : %s\n" +
                        "- Âge : %d ans\n\n" +
                        "Score de risque calculé par le système : %d / 100\n" +
                        "Décision : %s\n\n" +
                        "Justification :",
                demande.getRevenusMensuels(), demande.getChargesMensuelles(), mensualite,
                tauxEndettement, demande.getSituationPro(), demande.getAge(), score, decision
        );

        String reponseIA = ollamaService.demanderAnalyseIA(prompt);

        // On stocke la justification de l'IA dans le motif de décision
        demande.setMotifDecision("Décision système : " + decision + ". Justification IA : " + reponseIA);
    }
}