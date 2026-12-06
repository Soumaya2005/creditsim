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
        // 1. Calcul du taux d'endettement (règle métier)
        double mensualiteEstimee = demande.getMontant() / demande.getDureeMois();
        double tauxEndettement = ((demande.getChargesMensuelles() + mensualiteEstimee) / demande.getRevenusMensuels()) * 100;

        // 2. Préparation du prompt pour Ollama
        String prompt = String.format(
                "Tu es un analyste bancaire. Évalue cette demande de crédit. " +
                        "Client de %d ans, profession : %s. Revenus : %.2f DH, Charges : %.2f DH. " +
                        "Montant demandé : %.2f DH sur %d mois. Taux d'endettement : %.2f%%. " +
                        "Donne un score de risque sur 100 (100 = risque très faible), une décision préliminaire " +
                        "(ACCORD, REFUS, ou EN_ETUDE) et une justification de 2 lignes. " +
                        "Réponds uniquement au format JSON : {\"score\": 85, \"decision\": \"ACCORD\", \"justification\": \"...\"}",
                demande.getAge(), demande.getSituationPro(), demande.getRevenusMensuels(),
                demande.getChargesMensuelles(), demande.getMontant(), demande.getDureeMois(), tauxEndettement
        );

        // 3. Appel à Ollama
        String reponseIA = ollamaService.demanderAnalyseIA(prompt);

        // 4. Mise à jour de la demande avec le résultat
        // NOTE: Pour l'instant, on met un score fixe en attendant de parser le JSON.
        demande.setScoreRisque(75);
        demande.setStatut(StatutDemande.EN_ETUDE);
        demande.setMotifDecision("Analyse IA : " + reponseIA);
    }
}