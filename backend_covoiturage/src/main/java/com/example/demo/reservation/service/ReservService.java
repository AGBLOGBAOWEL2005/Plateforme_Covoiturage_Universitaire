package com.example.demo.reservation.service;

import com.example.demo.auth.persistence.AuthRepository;
import com.example.demo.exception.ForbiddenOperationException;
import com.example.demo.exception.InsufficientPlacesException;
import com.example.demo.exception.ReservationAlreadyExistsException;
import com.example.demo.exception.ReservationAlreadyProcessedException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.TrajetIntrouvableException;
import com.example.demo.exception.UtilisateurIntrouvableException;
import com.example.demo.notifications.model.NotificationType;
import com.example.demo.notifications.service.NotificationService;
import com.example.demo.reservation.doa.Request.ReservRequest;
import com.example.demo.reservation.doa.Response.ReservResponse;
import com.example.demo.reservation.model.Reservation;
import com.example.demo.reservation.model.StatutReservation;
import com.example.demo.reservation.persistence.ReservRepository;
import com.example.demo.trajet.model.Trajet;
import com.example.demo.trajet.persistence.TrajetRepository;
import com.example.demo.utilisateur.model.Utilisateur;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@org.springframework.transaction.annotation.Transactional
public class ReservService {
    private final ReservRepository reservRepository;
    private final TrajetRepository trajetRepository;
    private final AuthRepository authRepository;
    private final NotificationService notificationService;

    public ReservService(ReservRepository reservRepository,
                         TrajetRepository trajetRepository,
                         AuthRepository authRepository,
                         NotificationService notificationService) {
        this.reservRepository = reservRepository;
        this.trajetRepository = trajetRepository;
        this.authRepository = authRepository;
        this.notificationService = notificationService;
    }

    private Utilisateur getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        return authRepository.findByEmail(email)
                .orElseThrow(() -> new UtilisateurIntrouvableException("Utilisateur Introuvable !!!"));
    }

    public ReservResponse createReservation(ReservRequest request) {
        Utilisateur passager = getCurrentUser();
        Trajet trajet = trajetRepository.findForUpdate(request.getTrajetId())
                .orElseThrow(() -> new TrajetIntrouvableException("Trajet introuvable"));

        if (trajet.getStatutTrajet() != com.example.demo.trajet.model.StatutTrajet.PLANIFIE) {
            throw new ForbiddenOperationException("Ce trajet n’est plus ouvert aux réservations.");
        }
        if (trajet.getConducteur().getId().equals(passager.getId())) {
            throw new ForbiddenOperationException("Vous ne pouvez pas réserver votre propre trajet.");
        }

        if (trajet.getNbPlacesDisponibles() < request.getNbPlacesReservees()) {
            throw new InsufficientPlacesException("Nombre de places insuffisant !!!");
        }

        if (reservRepository
                .findByPassagerAndTrajetAndStatutReservationIn(
                        passager,
                        trajet,
                        List.of(
                                StatutReservation.EN_ATTENTE,
                                StatutReservation.CONFIRMEE
                        ))
                .isPresent()) {

            throw new ReservationAlreadyExistsException("Vous avez déjà réservé ce trajet.");
        }

        trajet.setNbPlacesDisponibles(trajet.getNbPlacesDisponibles() - request.getNbPlacesReservees());
        trajetRepository.save(trajet);

        Reservation reservation = Reservation.builder()
                .dateReservation(LocalDate.now())
                .nbPlacesReservees(request.getNbPlacesReservees())
                .trajet(trajet)
                .passager(passager)
                .statutReservation(StatutReservation.EN_ATTENTE)
                .build();

        Reservation savedReservation = reservRepository.save(reservation);

        notificationService.notifyReservationEvent(
                savedReservation,
                NotificationType.RESERVATION_CREATED,
                "Nouvelle réservation",
                "Une nouvelle réservation a été créée pour votre trajet."
        );

        return mapToResponse(savedReservation);
    }

    private ReservResponse mapToResponse(Reservation reservation) {

        return ReservResponse.builder()
                .id(reservation.getId())
                .dateReservation(reservation.getDateReservation())
                .nbPlacesReservees(reservation.getNbPlacesReservees())
                .statutReservation(reservation.getStatutReservation())
                .trajetId(reservation.getTrajet().getId())
                .pointDepart(reservation.getTrajet().getPointDepart())
                .pointArrivee(reservation.getTrajet().getPointArrivee())
                .conducteur(
                        reservation.getTrajet()
                                .getConducteur()
                                .getNom())
                .passager(
                        reservation.getPassager()
                                .getNom())
                .build();
    }

    public List<ReservResponse> getMyReservations(){
        Utilisateur passager = getCurrentUser();

        return  reservRepository.findByPassager(passager)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    public ReservResponse getReservationById(Long id){

        Reservation reservation = reservRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation introuvable"));

        return mapToResponse(reservation);

    }

    public List<ReservResponse> getReservationsByTrajet(Long trajetId) {
        Utilisateur currentUser = getCurrentUser();
        Trajet trajet = trajetRepository.findById(trajetId)
                .orElseThrow(() -> new TrajetIntrouvableException("Trajet introuvable"));

        if (!currentUser.getId().equals(trajet.getConducteur().getId())
                && currentUser.getRole() != com.example.demo.utilisateur.model.Role.ROLE_ADMIN) {
            throw new ForbiddenOperationException("Vous n'êtes pas autorisé à voir ces réservations.");
        }

        return reservRepository.findByTrajetId(trajetId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ReservResponse> getReservationsByStatus(String statut) {
        StatutReservation statutReservation = StatutReservation.valueOf(statut.toUpperCase());
        return reservRepository.findByStatutReservation(statutReservation).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<ReservResponse> getAllReservationsForAdmin() {
        Utilisateur currentUser = getCurrentUser();
        if (currentUser.getRole() != com.example.demo.utilisateur.model.Role.ROLE_ADMIN) {
            throw new ForbiddenOperationException("Accès réservé à l'administrateur.");
        }

        return reservRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public ReservResponse updateReservation(Long id, ReservRequest request) {
        Utilisateur currentUser = getCurrentUser();
        Reservation reservation = reservRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation introuvable"));

        if (reservation.getStatutReservation() != StatutReservation.EN_ATTENTE) {
            throw new ReservationAlreadyProcessedException("Cette réservation ne peut plus être modifiée.");
        }

        if (!currentUser.getId().equals(reservation.getPassager().getId())
                && currentUser.getRole() != com.example.demo.utilisateur.model.Role.ROLE_ADMIN) {
            throw new ForbiddenOperationException("Vous n'êtes pas autorisé à modifier cette réservation.");
        }

        Trajet trajet = reservation.getTrajet();
        int difference = request.getNbPlacesReservees() - reservation.getNbPlacesReservees();
        if (difference > 0 && trajet.getNbPlacesDisponibles() < difference) {
            throw new InsufficientPlacesException("Nombre de places insuffisant.");
        }

        trajet.setNbPlacesDisponibles(trajet.getNbPlacesDisponibles() - difference);
        reservation.setNbPlacesReservees(request.getNbPlacesReservees());

        trajetRepository.save(trajet);
        Reservation savedReservation = reservRepository.save(reservation);

        notificationService.notifyReservationEvent(
                savedReservation,
                NotificationType.RESERVATION_MODIFIED,
                "Réservation modifiée",
                "La réservation a été mise à jour."
        );

        return mapToResponse(savedReservation);
    }

    public void deleteReservation(Long id) {
        Utilisateur currentUser = getCurrentUser();
        Reservation reservation = reservRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation introuvable"));

        if (!currentUser.getId().equals(reservation.getPassager().getId())
                && currentUser.getRole() != com.example.demo.utilisateur.model.Role.ROLE_ADMIN) {
            throw new ForbiddenOperationException("Vous n'êtes pas autorisé à supprimer cette réservation.");
        }

        if (reservation.getStatutReservation() != StatutReservation.EN_ATTENTE) {
            throw new ReservationAlreadyProcessedException("Cette réservation ne peut plus être supprimée.");
        }

        Trajet trajet = reservation.getTrajet();
        trajet.setNbPlacesDisponibles(trajet.getNbPlacesDisponibles() + reservation.getNbPlacesReservees());
        trajetRepository.save(trajet);
        reservRepository.delete(reservation);
    }

    public ReservResponse cancelReservation(Long id){
        Utilisateur currentUser = getCurrentUser();
        Reservation reservation = reservRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation non Trouvée"));

        if (reservation.getStatutReservation() == StatutReservation.ANNULEE
                || reservation.getStatutReservation() == StatutReservation.REJETEE) {
            throw new ReservationAlreadyProcessedException("Cette réservation a déjà été traitée.");
        }

        if (!currentUser.getId().equals(reservation.getPassager().getId())
                && currentUser.getRole() != com.example.demo.utilisateur.model.Role.ROLE_ADMIN) {
            throw new ForbiddenOperationException("Vous n'êtes pas autorisé à annuler cette réservation.");
        }

        Trajet trajet = reservation.getTrajet();

        trajet.setNbPlacesDisponibles(trajet.getNbPlacesDisponibles()
         + reservation.getNbPlacesReservees());

        reservation.setStatutReservation(StatutReservation.ANNULEE);

        trajetRepository.save(trajet);
        reservRepository.save(reservation);

        return  mapToResponse(reservation);
    }

    public ReservResponse rejectReservation(Long id){
        Utilisateur currentUser = getCurrentUser();
        Reservation reservation = reservRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation Introuvable"));

        if (reservation.getStatutReservation() != StatutReservation.EN_ATTENTE) {
            throw new ReservationAlreadyProcessedException("Cette réservation a déjà été traitée.");
        }

        if (!currentUser.getId().equals(reservation.getTrajet().getConducteur().getId())
                && currentUser.getRole() != com.example.demo.utilisateur.model.Role.ROLE_ADMIN) {
            throw new ForbiddenOperationException("Vous n'êtes pas autorisé à refuser cette réservation.");
        }

        Trajet trajet = reservation.getTrajet();

        trajet.setNbPlacesDisponibles(trajet.getNbPlacesDisponibles() + reservation.getNbPlacesReservees());

        reservation.setStatutReservation(StatutReservation.REJETEE);

        trajetRepository.save(trajet);
        reservRepository.save(reservation);

        notificationService.notifyReservationEvent(
                reservation,
                NotificationType.RESERVATION_REJECTED,
                "Réservation refusée",
                "Votre réservation a été refusée par le conducteur."
        );

        return  mapToResponse(reservation);
    }

    public ReservResponse confirmReservation(Long id){
        Utilisateur currentUser = getCurrentUser();

        Reservation reservation = reservRepository.findById(id)
                .orElseThrow(()-> new ResourceNotFoundException("Reservation introuvale"));

        if (reservation.getStatutReservation() != StatutReservation.EN_ATTENTE) {
            throw new ReservationAlreadyProcessedException("Cette réservation a déjà été traitée.");
        }

        if (!currentUser.getId().equals(reservation.getTrajet().getConducteur().getId())
                && currentUser.getRole() != com.example.demo.utilisateur.model.Role.ROLE_ADMIN) {
            throw new ForbiddenOperationException("Vous n'êtes pas autorisé à confirmer cette réservation.");
        }

        Trajet trajet = reservation.getTrajet();

        trajet.setNbPlacesDisponibles(trajet.getNbPlacesDisponibles() - reservation.getNbPlacesReservees());

        reservation.setStatutReservation(StatutReservation.CONFIRMEE);

        trajetRepository.save(trajet);
        reservRepository.save(reservation);

        notificationService.notifyReservationEvent(
                reservation,
                NotificationType.RESERVATION_CONFIRMED,
                "Réservation confirmée",
                "Votre réservation a été confirmée par le conducteur."
        );

        return mapToResponse(reservation);
    }


}

