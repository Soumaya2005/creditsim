package com.emsi.creditsim.controllers;

import com.emsi.creditsim.entities.DemandeCredit;
import com.emsi.creditsim.services.DemandeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demandes")
public class DemandeController {

    @Autowired
    private DemandeService demandeService;

    // Endpoint pour soumettre une demande
    @PostMapping
    public DemandeCredit soumettre(@RequestBody DemandeCredit demande) {
        return demandeService.soumettreDemande(demande);
    }

    // Endpoint pour lister toutes les demandes
    @GetMapping
    public List<DemandeCredit> lister() {
        return demandeService.listerToutesLesDemandes();
    }
}