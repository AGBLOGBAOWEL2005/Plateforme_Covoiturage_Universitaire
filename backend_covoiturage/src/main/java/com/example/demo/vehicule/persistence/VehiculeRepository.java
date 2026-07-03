package com.example.demo.vehicule.persistence;

import com.example.demo.vehicule.model.Vehicule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VehiculeRepository  extends JpaRepository<Vehicule, Long> {

    Optional<Vehicule> findByMatricule(String matricule);

    Optional<Vehicule> findByUtilisateurId(Long utilisateurId);
}
