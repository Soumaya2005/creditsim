package com.emsi.creditsim.controllers;

import com.emsi.creditsim.dto.DemandeDto;
import com.emsi.creditsim.dto.UtilisateurDto;
import com.emsi.creditsim.repositories.DemandeCreditRepository;
import com.emsi.creditsim.repositories.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private DemandeCreditRepository demandeRepository;

    @GetMapping("/utilisateurs")
    public List<UtilisateurDto> utilisateurs() {
        return utilisateurRepository.findAll().stream().map(UtilisateurDto::from).toList();
    }

    @GetMapping("/demandes")
    public List<DemandeDto> demandes() {
        return demandeRepository.findAll().stream().map(DemandeDto::from).toList();
    }
}
