package com.emsi.creditsim.controllers;

import com.emsi.creditsim.dto.DemandeDto;
import com.emsi.creditsim.entities.DemandeCredit;
import com.emsi.creditsim.entities.StatutDemande;
import com.emsi.creditsim.repositories.DemandeCreditRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/gestionnaire")
public class GestionnaireController {

    @Autowired
    private DemandeCreditRepository demandeRepository;

    @GetMapping("/demandes")
    public List<DemandeDto> demandes() {
        return demandeRepository.findAll().stream().map(DemandeDto::from).toList();
    }

    @PostMapping("/demandes/{id}/valider")
    public DemandeDto valider(@PathVariable Long id) {
        return changerStatut(id, StatutDemande.ACCEPTEE);
    }

    @PostMapping("/demandes/{id}/rejeter")
    public DemandeDto rejeter(@PathVariable Long id) {
        return changerStatut(id, StatutDemande.REFUSEE);
    }

    private DemandeDto changerStatut(Long id, StatutDemande statut) {
        DemandeCredit demande = demandeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Demande introuvable."));
        demande.setStatut(statut);
        return DemandeDto.from(demandeRepository.save(demande));
    }
}
