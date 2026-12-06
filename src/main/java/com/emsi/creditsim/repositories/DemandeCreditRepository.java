package com.emsi.creditsim.repositories;

import com.emsi.creditsim.entities.DemandeCredit;
import com.emsi.creditsim.entities.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DemandeCreditRepository extends JpaRepository<DemandeCredit, Long> {

    // Cette ligne permet de trouver toutes les demandes d'un client spécifique
    List<DemandeCredit> findByClient(Utilisateur client);
}