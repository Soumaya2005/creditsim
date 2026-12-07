package com.emsi.creditsim.dto;

import com.emsi.creditsim.entities.Role;
import com.emsi.creditsim.entities.Utilisateur;

import java.time.LocalDateTime;

/** Vue publique d'un utilisateur : n'expose jamais le mot de passe haché. */
public record UtilisateurDto(Long id, String nom, String email, Role role, LocalDateTime dateCreation) {

    public static UtilisateurDto from(Utilisateur u) {
        return new UtilisateurDto(u.getId(), u.getNom(), u.getEmail(), u.getRole(), u.getDateCreation());
    }
}
