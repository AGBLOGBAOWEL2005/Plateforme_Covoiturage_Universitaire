package com.example.demo.vehicule.service;

import com.example.demo.exception.DuplicateMatriculeException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.UtilisateurIntrouvableException;
import com.example.demo.utilisateur.model.Utilisateur;
import com.example.demo.utilisateur.persistence.UserRepository;
import com.example.demo.vehicule.dto.VehiculeRequest;
import com.example.demo.vehicule.dto.VehiculeResponse;
import com.example.demo.vehicule.model.Vehicule;
import com.example.demo.vehicule.persistence.VehiculeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class VehiculeService {
    private final VehiculeRepository vehiculeRepository;
    private final UserRepository userRepository;

    private VehiculeResponse mapToResponse(Vehicule vehicule) {
        return VehiculeResponse.builder()
                .id(vehicule.getId())
                .marque(vehicule.getMarque())
                .modele(vehicule.getModele())
                .matricule(vehicule.getMatricule())
                .nbPlaces(vehicule.getNbPlaces())
                .proprietaireId(vehicule.getUtilisateur().getId())
                .build();
    }

    public VehiculeResponse createVehicule(VehiculeRequest request) {
        Utilisateur utilisateur = userRepository.findById(request.getUtilisateurId())
                .orElseThrow(() -> new UtilisateurIntrouvableException("Utilisateur non trouvé"));

        if (vehiculeRepository.findByMatricule(request.getMatricule()).isPresent()) {
            throw new DuplicateMatriculeException("Un véhicule avec cette matricule existe déjà");
        }

        Vehicule nouveauVehicule = Vehicule.builder()
                .marque(request.getMarque())
                .modele(request.getModele())
                .nbPlaces(request.getNbPlaces())
                .matricule(request.getMatricule())
                .utilisateur(utilisateur)
                .build();

        return mapToResponse(vehiculeRepository.save(nouveauVehicule));
    }

    public List<VehiculeResponse> getMyVehicules(Long utilisateurId) {
        return vehiculeRepository.findByUtilisateurId(utilisateurId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public List<VehiculeResponse> getAllVehicules() {
        return vehiculeRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public VehiculeResponse getVehiculeById(Long id) {
        Vehicule vehicule = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable"));
        return mapToResponse(vehicule);
    }

    public VehiculeResponse updateVehicule(Long id, VehiculeRequest request) {
        Vehicule vehicule = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable"));

        if (vehiculeRepository.findByMatricule(request.getMatricule()).filter(existing -> !existing.getId().equals(id)).isPresent()) {
            throw new DuplicateMatriculeException("Un véhicule avec cette matricule existe déjà");
        }

        Utilisateur utilisateur = userRepository.findById(request.getUtilisateurId())
                .orElseThrow(() -> new UtilisateurIntrouvableException("Utilisateur introuvable"));

        vehicule.setMarque(request.getMarque());
        vehicule.setModele(request.getModele());
        vehicule.setMatricule(request.getMatricule());
        vehicule.setNbPlaces(request.getNbPlaces());
        vehicule.setUtilisateur(utilisateur);

        return mapToResponse(vehiculeRepository.save(vehicule));
    }

    public void deleteVehicule(Long id) {
        Vehicule vehicule = vehiculeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable"));
        vehiculeRepository.delete(vehicule);
    }
}
