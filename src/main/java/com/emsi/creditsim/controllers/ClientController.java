package com.emsi.creditsim.controllers;

import com.emsi.creditsim.entities.DemandeCredit;
import com.emsi.creditsim.entities.Utilisateur;
import com.emsi.creditsim.repositories.UtilisateurRepository;
import com.emsi.creditsim.services.DemandeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/client")
public class ClientController {

    @Autowired
    private DemandeService demandeService;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    // Afficher le tableau de bord du client AVEC son historique
    @GetMapping("/dashboard")
    public String dashboard(Model model, Authentication auth) {
        // 1. Récupérer le client connecté
        Utilisateur client = utilisateurRepository.findByEmail(auth.getName()).orElseThrow();

        // 2. Récupérer toutes ses demandes
        List<DemandeCredit> mesDemandes = demandeService.trouverDemandesParClient(client);

        // 3. Envoyer la liste à la page HTML
        model.addAttribute("demandes", mesDemandes);

        return "client/dashboard";
    }

    // Afficher le formulaire de nouvelle demande
    @GetMapping("/nouvelle-demande")
    public String showForm(Model model) {
        model.addAttribute("demande", new DemandeCredit());
        return "client/nouvelle-demande";
    }

    // Traiter la soumission du formulaire
    @PostMapping("/soumettre")
    public String soumettreDemande(@ModelAttribute DemandeCredit demande, Authentication auth) {
        // Récupérer le client connecté via son email
        Utilisateur client = utilisateurRepository.findByEmail(auth.getName()).orElseThrow();
        demande.setClient(client);

        // Appel au service qui va calculer le score via l'IA (Ollama)
        demandeService.soumettreDemande(demande);

        // Redirection vers la page de confirmation
        return "redirect:/client/confirmation";
    }

    // Afficher la page de confirmation (Message d'attente)
    @GetMapping("/confirmation")
    public String confirmation() {
        return "client/confirmation";
    }
}