package com.emsi.creditsim.controllers;

import com.emsi.creditsim.dto.RegisterRequest;
import com.emsi.creditsim.dto.UtilisateurDto;
import com.emsi.creditsim.entities.Role;
import com.emsi.creditsim.entities.Utilisateur;
import com.emsi.creditsim.repositories.UtilisateurRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/**
 * Authentification. La connexion (POST /api/auth/login) et la déconnexion
 * (POST /api/auth/logout) sont gérées par Spring Security, voir SecurityConfig.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UtilisateurDto register(@Valid @RequestBody RegisterRequest request) {
        if (utilisateurRepository.findByEmail(request.email()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Cet email est déjà utilisé.");
        }

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNom(request.nom());
        utilisateur.setEmail(request.email());
        // TOUS les nouveaux inscrits via le formulaire sont des CLIENTS
        utilisateur.setRole(Role.CLIENT);
        // Hachage du mot de passe
        utilisateur.setMotDePasse(passwordEncoder.encode(request.motDePasse()));

        return UtilisateurDto.from(utilisateurRepository.save(utilisateur));
    }

    /** Utilisateur actuellement connecté (utilisé par le frontend pour connaître son rôle). */
    @GetMapping("/me")
    public UtilisateurDto me(Authentication auth) {
        Utilisateur utilisateur = utilisateurRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return UtilisateurDto.from(utilisateur);
    }
}
