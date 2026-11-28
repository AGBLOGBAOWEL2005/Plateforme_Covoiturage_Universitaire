package com.example.demo.trajet.service;

import com.example.demo.exception.NoVehicleException;
import com.example.demo.exception.TrajetIntrouvableException;
import com.example.demo.exception.UtilisateurIntrouvableException;
import com.example.demo.notifications.model.NotificationType;
import com.example.demo.notifications.service.NotificationService;
import com.example.demo.trajet.dto.TrajetRequest;
import com.example.demo.trajet.dto.TrajetResponse;
import com.example.demo.trajet.model.StatutTrajet;
import com.example.demo.trajet.model.Trajet;
import com.example.demo.trajet.persistence.TrajetRepository;
import com.example.demo.utilisateur.model.Utilisateur;
import com.example.demo.utilisateur.persistence.UserRepository;
import com.example.demo.vehicule.persistence.VehiculeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TrajetService {

    private final TrajetRepository trajetRepository;
    private final UserRepository userRepository;
    private final VehiculeRepository vehiculeRepository;
    private final NotificationService notificationService;

    private TrajetResponse mapToResponse(Trajet trajet) {
        return TrajetResponse.builder()
                .id(trajet.getId())
                .pointDepart(trajet.getPointDepart())
                .pointArrivee(trajet.getPointArrivee())
                .dateDepart(trajet.getDateDepart())
                .heureDepart(trajet.getHeureDepart())
                .nbPlacesDisponibles(trajet.getNbPlacesDisponibles())
                .statutTrajet(trajet.getStatutTrajet())
                .conducteurId(trajet.getConducteur().getId())
                .conducteurNom(trajet.getConducteur().getNom())
                .build();
    }

    private void ensureOwner(Long id) {
        var auth = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication();
        var user = userRepository.findById(id).orElseThrow(() -> new UtilisateurIntrouvableException("Utilisateur introuvable"));
        if (!user.getEmail().equals(auth.getName()) && auth.getAuthorities().stream().noneMatch(a -> a.getAuthority().equals("ROLE_ADMIN")))
            throw new com.example.demo.exception.ForbiddenOperationException("Action réservée au conducteur.");
    }
    public List<TrajetResponse> getAllTrajets(String depart, String arrivee) {
        return getAllTrajets().stream().filter(t -> matches(t.getPointDepart(), depart) && matches(t.getPointArrivee(), arrivee)).toList();
    }
    private boolean matches(String value, String query) {
        return query == null || query.isBlank() || value.toLowerCase(java.util.Locale.ROOT).contains(query.trim().toLowerCase(java.util.Locale.ROOT));
    }
    @org.springframework.transaction.annotation.Transactional
    public TrajetResponse updateStatus(Long id, StatutTrajet status) {
        Trajet t = trajetRepository.findById(id).orElseThrow(() -> new TrajetIntrouvableException("Trajet introuvable"));
        ensureOwner(t.getConducteur().getId());
        StatutTrajet old = t.getStatutTrajet();
        if (status == old) return mapToResponse(t);
        if (status == null || !(old == StatutTrajet.PLANIFIE && (status == StatutTrajet.EN_COURS || status == StatutTrajet.ANNULE) || old == StatutTrajet.EN_COURS && (status == StatutTrajet.TERMINE || status == StatutTrajet.ANNULE)))
            throw new com.example.demo.exception.ForbiddenOperationException("Transition de statut invalide.");
        t.setStatutTrajet(status);
        trajetRepository.save(t);
        var type = status == StatutTrajet.ANNULE ? NotificationType.TRAJET_CANCELLED : status == StatutTrajet.TERMINE ? NotificationType.TRAJET_TERMINATED : NotificationType.TRAJET_MODIFIED;
        notificationService.notifyTrajetChange(t, type, "Statut du trajet", "Nouveau statut : " + status);
        return mapToResponse(t);
    }
    public List<TrajetResponse> getAllTrajets() {
        return trajetRepository.findAll().stream().map(this::mapToResponse).toList();
    }

    public TrajetResponse getTrajetById(Long id) {
        Trajet trajet = trajetRepository.findById(id)
                .orElseThrow(() -> new TrajetIntrouvableException("Trajet introuvable"));
        return mapToResponse(trajet);
    }

    public TrajetResponse createTrajet(TrajetRequest request) {
        ensureOwner(request.getConducteurId());
        Utilisateur conducteur = userRepository.findById(request.getConducteurId())
                .orElseThrow(() -> new UtilisateurIntrouvableException("Conducteur introuvable"));

        if (vehiculeRepository.findByUtilisateurId(conducteur.getId()).isEmpty()) {
            throw new NoVehicleException("Impossible de créer un trajet sans véhicule enregistré.");
        }

        Trajet trajet = Trajet.builder()
                .pointDepart(request.getPointDepart())
                .pointArrivee(request.getPointArrivee())
                .dateDepart(request.getDateDepart())
                .heureDepart(request.getHeureDepart())
                .nbPlacesDisponibles(request.getNbPlacesDisponibles())
                .statutTrajet(request.getStatutTrajet() != null ? request.getStatutTrajet() : StatutTrajet.PLANIFIE)
                .conducteur(conducteur)
                .build();

        return mapToResponse(trajetRepository.save(trajet));
    }

    public TrajetResponse updateTrajet(Long id, TrajetRequest request) {
        Trajet trajet = trajetRepository.findById(id)
                .orElseThrow(() -> new TrajetIntrouvableException("Trajet introuvable"));

        Utilisateur conducteur = userRepository.findById(request.getConducteurId())
                .orElseThrow(() -> new UtilisateurIntrouvableException("Conducteur introuvable"));

        ensureOwner(trajet.getConducteur().getId());
        ensureOwner(request.getConducteurId());
        if (!trajet.getConducteur().getId().equals(request.getConducteurId())) throw new com.example.demo.exception.ForbiddenOperationException("Changement de conducteur interdit.");
        trajet.setPointDepart(request.getPointDepart());
        trajet.setPointArrivee(request.getPointArrivee());
        trajet.setDateDepart(request.getDateDepart());
        trajet.setHeureDepart(request.getHeureDepart());
        trajet.setNbPlacesDisponibles(request.getNbPlacesDisponibles());
        trajet.setStatutTrajet(request.getStatutTrajet() != null ? request.getStatutTrajet() : trajet.getStatutTrajet());
        trajet.setConducteur(conducteur);

        Trajet savedTrajet = trajetRepository.save(trajet);

        if (savedTrajet.getStatutTrajet() == StatutTrajet.ANNULE) {
            notificationService.notifyTrajetChange(savedTrajet, NotificationType.TRAJET_CANCELLED, "Trajet annulé", "Le trajet a été annulé.");
        } else if (savedTrajet.getStatutTrajet() == StatutTrajet.TERMINE) {
            notificationService.notifyTrajetChange(savedTrajet, NotificationType.TRAJET_TERMINATED, "Trajet terminé", "Le trajet est maintenant terminé.");
        } else {
            notificationService.notifyTrajetChange(savedTrajet, NotificationType.TRAJET_MODIFIED, "Trajet modifié", "Le trajet a été modifié.");
        }

        return mapToResponse(savedTrajet);
    }

    public void deleteTrajet(Long id) {
        Trajet trajet = trajetRepository.findById(id)
                .orElseThrow(() -> new TrajetIntrouvableException("Trajet introuvable"));
        ensureOwner(trajet.getConducteur().getId());
        trajet.setStatutTrajet(StatutTrajet.ANNULE);
        trajetRepository.save(trajet);
        notificationService.notifyTrajetChange(trajet, NotificationType.TRAJET_CANCELLED, "Trajet annulé", "Le trajet a été annulé.");
    }

    public List<TrajetResponse> getTrajetsByConducteur(Long conducteurId) {
        return trajetRepository.findAll().stream()
                .filter(trajet -> trajet.getConducteur() != null && trajet.getConducteur().getId().equals(conducteurId))
                .map(this::mapToResponse)
                .toList();
    }
}
