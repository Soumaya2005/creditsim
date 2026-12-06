package com.emsi.creditsim.config;

import com.emsi.creditsim.entities.Role;
import com.emsi.creditsim.entities.Utilisateur;
import com.emsi.creditsim.repositories.UtilisateurRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initDatabase(UtilisateurRepository utilisateurRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            // 1. Créer l'ADMIN
            if (utilisateurRepository.findByEmail("admin@creditsim.com").isEmpty()) {
                Utilisateur admin = new Utilisateur();
                admin.setNom("Administrateur Système");
                admin.setEmail("admin@creditsim.com");
                admin.setMotDePasse(passwordEncoder.encode("Admin1234!"));
                admin.setRole(Role.ADMIN);
                utilisateurRepository.save(admin);
                System.out.println("✅ Compte Admin créé : admin@creditsim.com / Admin1234!");
            }

            // 2. Créer le GESTIONNAIRE
            if (utilisateurRepository.findByEmail("gestionnaire@creditsim.com").isEmpty()) {
                Utilisateur gestionnaire = new Utilisateur();
                gestionnaire.setNom("Gestionnaire Bancaire");
                gestionnaire.setEmail("gestionnaire@creditsim.com");
                gestionnaire.setMotDePasse(passwordEncoder.encode("Gestion1234!"));
                gestionnaire.setRole(Role.GESTIONNAIRE);
                utilisateurRepository.save(gestionnaire);
                System.out.println("✅ Compte Gestionnaire créé : gestionnaire@creditsim.com / Gestion1234!");
            }
        };
    }
}