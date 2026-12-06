package com.emsi.creditsim.controllers;

import com.emsi.creditsim.entities.Role;
import com.emsi.creditsim.entities.Utilisateur;
import com.emsi.creditsim.repositories.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("utilisateur", new Utilisateur());
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute Utilisateur utilisateur, Model model) {
        try {
            // Vérifier si l'email existe déjà
            if (utilisateurRepository.findByEmail(utilisateur.getEmail()).isPresent()) {
                model.addAttribute("error", "Cet email est déjà utilisé.");
                return "register";
            }

            // TOUS les nouveaux inscrits via le formulaire sont des CLIENTS
            utilisateur.setRole(Role.CLIENT);

            // Hachage du mot de passe (sécurité bancaire)
            utilisateur.setMotDePasse(passwordEncoder.encode(utilisateur.getMotDePasse()));

            // Sauvegarde en base de données
            utilisateurRepository.save(utilisateur);

            return "redirect:/login?success";

        } catch (Exception e) {
            model.addAttribute("error", "Une erreur est survenue lors de l'inscription.");
            return "register";
        }
    }
}