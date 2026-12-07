package com.emsi.creditsim.controllers;

import com.emsi.creditsim.dto.DemandeDto;
import com.emsi.creditsim.dto.DemandeRequest;
import com.emsi.creditsim.entities.DemandeCredit;
import com.emsi.creditsim.entities.Utilisateur;
import com.emsi.creditsim.repositories.UtilisateurRepository;
import com.emsi.creditsim.services.DemandeService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/client")
public class ClientController {

    @Autowired
    private DemandeService demandeService;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    // Historique des demandes du client connecté
    @GetMapping("/demandes")
    public List<DemandeDto> mesDemandes(Authentication auth) {
        Utilisateur client = utilisateurRepository.findByEmail(auth.getName()).orElseThrow();
        return demandeService.trouverDemandesParClient(client).stream().map(DemandeDto::from).toList();
    }

    // Soumission d'une nouvelle demande (score calculé via l'IA Ollama)
    @PostMapping("/demandes")
    @ResponseStatus(HttpStatus.CREATED)
    public DemandeDto soumettre(@Valid @RequestBody DemandeRequest request, Authentication auth) {
        Utilisateur client = utilisateurRepository.findByEmail(auth.getName()).orElseThrow();

        DemandeCredit demande = new DemandeCredit();
        demande.setClient(client);
        demande.setMontant(request.montant());
        demande.setDureeMois(request.dureeMois());
        demande.setRevenusMensuels(request.revenusMensuels());
        demande.setChargesMensuelles(request.chargesMensuelles());
        demande.setAge(request.age());
        demande.setSituationPro(request.situationPro());

        return DemandeDto.from(demandeService.soumettreDemande(demande));
    }
}
