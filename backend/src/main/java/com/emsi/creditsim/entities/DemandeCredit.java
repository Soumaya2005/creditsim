package com.emsi.creditsim.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "demandes_credit")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DemandeCredit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "client_id", nullable = false)
    private Utilisateur client;

    @ManyToOne
    @JoinColumn(name = "gestionnaire_id")
    private Utilisateur gestionnaire;

    @Column(nullable = false)
    private Double montant;

    @Column(name = "duree_mois", nullable = false)
    private Integer dureeMois;

    @Column(name = "revenus_mensuels", nullable = false)
    private Double revenusMensuels;

    @Column(name = "charges_mensuelles", nullable = false)
    private Double chargesMensuelles;

    @Column(nullable = false)
    private Integer age;

    @Column(name = "situation_pro", nullable = false)
    private String situationPro;

    @Column(name = "score_risque")
    private Integer scoreRisque;

    @Column(name = "taux_propose")
    private Double tauxPropose;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutDemande statut = StatutDemande.SOUMISE;

    @Column(name = "motif_decision", columnDefinition = "TEXT")
    private String motifDecision;

    @Column(name = "date_soumission", updatable = false)
    private LocalDateTime dateSoumission = LocalDateTime.now();
}