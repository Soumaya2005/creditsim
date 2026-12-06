package com.emsi.creditsim.controllers;

import com.emsi.creditsim.entities.DemandeCredit;
import com.emsi.creditsim.entities.StatutDemande;
import com.emsi.creditsim.repositories.DemandeCreditRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/gestionnaire")
public class GestionnaireController {

    @Autowired
    private DemandeCreditRepository demandeRepository;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        // Récupérer toutes les demandes qui ne sont pas encore traitées (BROUILLON, SOUMISE, EN_ETUDE)
        List<DemandeCredit> demandes = demandeRepository.findAll();
        model.addAttribute("demandes", demandes);
        return "gestionnaire/dashboard";
    }

    @PostMapping("/valider/{id}")
    public String validerDemande(@PathVariable Long id) {
        DemandeCredit demande = demandeRepository.findById(id).orElseThrow();
        demande.setStatut(StatutDemande.ACCEPTEE);
        demandeRepository.save(demande);
        return "redirect:/gestionnaire/dashboard";
    }

    @PostMapping("/rejeter/{id}")
    public String rejeterDemande(@PathVariable Long id) {
        DemandeCredit demande = demandeRepository.findById(id).orElseThrow();
        demande.setStatut(StatutDemande.REFUSEE);
        demandeRepository.save(demande);
        return "redirect:/gestionnaire/dashboard";
    }
}