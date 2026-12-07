package com.emsi.creditsim.dto;

import com.emsi.creditsim.entities.DemandeCredit;
import com.emsi.creditsim.entities.StatutDemande;

import java.time.LocalDateTime;

/** Vue d'une demande de crédit renvoyée par l'API (le client est réduit à son nom). */
public record DemandeDto(
        Long id,
        String clientNom,
        Double montant,
        Integer dureeMois,
        Double revenusMensuels,
        Double chargesMensuelles,
        Integer age,
        String situationPro,
        Integer scoreRisque,
        Double tauxPropose,
        StatutDemande statut,
        String motifDecision,
        LocalDateTime dateSoumission) {

    public static DemandeDto from(DemandeCredit d) {
        return new DemandeDto(
                d.getId(),
                d.getClient() != null ? d.getClient().getNom() : null,
                d.getMontant(),
                d.getDureeMois(),
                d.getRevenusMensuels(),
                d.getChargesMensuelles(),
                d.getAge(),
                d.getSituationPro(),
                d.getScoreRisque(),
                d.getTauxPropose(),
                d.getStatut(),
                d.getMotifDecision(),
                d.getDateSoumission());
    }
}
