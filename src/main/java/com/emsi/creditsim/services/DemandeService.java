package com.emsi.creditsim.services;

import com.emsi.creditsim.entities.DemandeCredit;
import com.emsi.creditsim.entities.StatutDemande;
import com.emsi.creditsim.entities.Utilisateur;
import com.emsi.creditsim.repositories.DemandeCreditRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DemandeService {

    @Autowired
    private DemandeCreditRepository demandeRepository;

    @Autowired
    private ScoringService scoringService;

    // Créer et évaluer une nouvelle demande
    public DemandeCredit soumettreDemande(DemandeCredit demande) {
        // 1. Sauvegarde initiale avec le statut SOUMISE
        demande.setStatut(StatutDemande.SOUMISE);
        DemandeCredit demandeSauvegardee = demandeRepository.save(demande);

        // 2. Évaluation par l'IA (Ollama)
        scoringService.evaluerDemande(demandeSauvegardee);

        // 3. Mise à jour finale avec le score et le statut
        return demandeRepository.save(demandeSauvegardee);
    }

    // Lister toutes les demandes (pour le gestionnaire et l'admin)
    public List<DemandeCredit> listerToutesLesDemandes() {
        return demandeRepository.findAll();
    }

    // Trouver une demande par son ID
    public DemandeCredit trouverParId(Long id) {
        return demandeRepository.findById(id).orElseThrow(() -> new RuntimeException("Demande non trouvée"));
    }

    // 🌟 LA MÉTHODE MANQUANTE : Trouver les demandes d'un client spécifique
    public List<DemandeCredit> trouverDemandesParClient(Utilisateur client) {
        return demandeRepository.findByClient(client);
    }
}