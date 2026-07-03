package com.example.demo.reservation.service;

import com.example.demo.auth.persistence.AuthRepository;
import com.example.demo.reservation.doa.Request.ReservRequest;
import com.example.demo.reservation.doa.Response.ReservResponse;
import com.example.demo.reservation.model.Reservation;
import com.example.demo.reservation.model.StatutReservation;
import com.example.demo.reservation.persistence.ReservRepository;
import com.example.demo.trajet.model.Trajet;
import com.example.demo.trajet.persistence.TrajetRepository;
import com.example.demo.utilisateur.model.Role;
import com.example.demo.utilisateur.model.Utilisateur;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class ReservServiceTest {

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void createReservationShouldSaveReservationAndUpdatePlaces() {
        ReservRepository reservRepository = mock(ReservRepository.class);
        TrajetRepository trajetRepository = mock(TrajetRepository.class);
        AuthRepository authRepository = mock(AuthRepository.class);

        Utilisateur conducteur = Utilisateur.builder().id(2L).nom("Doe").prenom("Jane").email("conducteur@example.com").password("pwd").telephone("0123456789").build();
        Utilisateur passager = Utilisateur.builder().id(1L).nom("Smith").prenom("John").email("passager@example.com").password("pwd").telephone("0123456789").build();

        Trajet trajet = Trajet.builder()
                .id(10L)
                .pointDepart("Paris")
                .pointArrivee("Lyon")
                .nbPlacesDisponibles(3)
                .conducteur(conducteur)
                .build();

        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(passager.getEmail(), null));

        when(authRepository.findByEmail(passager.getEmail())).thenReturn(Optional.of(passager));
        when(trajetRepository.findById(10L)).thenReturn(Optional.of(trajet));
        when(reservRepository.findByPassagerAndTrajet(passager, trajet)).thenReturn(Optional.empty());
        when(trajetRepository.save(any(Trajet.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(reservRepository.save(any(Reservation.class))).thenAnswer(invocation -> {
            Reservation reservation = invocation.getArgument(0);
            reservation.setId(99L);
            return reservation;
        });

        ReservService service = new ReservService(reservRepository, trajetRepository, authRepository);

        ReservResponse response = service.createReservation(new ReservRequest(10L, 2));

        assertEquals(99L, response.getId());
        assertEquals(1, trajet.getNbPlacesDisponibles());
        assertEquals(10L, response.getTrajetId());
        verify(trajetRepository).save(any(Trajet.class));
        verify(reservRepository).save(ArgumentMatchers.any(Reservation.class));
    }

    @Test
    void getReservationsByStatusShouldReturnMatchingReservations() {
        ReservRepository reservRepository = mock(ReservRepository.class);
        TrajetRepository trajetRepository = mock(TrajetRepository.class);
        AuthRepository authRepository = mock(AuthRepository.class);

        Utilisateur passager = Utilisateur.builder().id(1L).nom("Smith").prenom("John").email("passager@example.com").password("pwd").telephone("0123456789").role(Role.ROLE_USER).build();
        Trajet trajet = Trajet.builder().id(10L).conducteur(Utilisateur.builder().id(2L).nom("Doe").build()).build();
        Reservation reservation = Reservation.builder()
                .id(100L)
                .trajet(trajet)
                .passager(passager)
                .nbPlacesReservees(1)
                .statutReservation(StatutReservation.EN_ATTENTE)
                .build();

        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(passager.getEmail(), null));
        when(authRepository.findByEmail(passager.getEmail())).thenReturn(Optional.of(passager));
        when(reservRepository.findByStatutReservation(StatutReservation.EN_ATTENTE)).thenReturn(List.of(reservation));

        ReservService service = new ReservService(reservRepository, trajetRepository, authRepository);

        List<ReservResponse> response = service.getReservationsByStatus("EN_ATTENTE");

        assertEquals(1, response.size());
        assertEquals(StatutReservation.EN_ATTENTE, response.get(0).getStatutReservation());
    }

    @Test
    void updateReservationShouldAllowPassengerToModifyPendingReservation() {
        ReservRepository reservRepository = mock(ReservRepository.class);
        TrajetRepository trajetRepository = mock(TrajetRepository.class);
        AuthRepository authRepository = mock(AuthRepository.class);

        Utilisateur passager = Utilisateur.builder().id(1L).nom("Smith").prenom("John").email("passager@example.com").password("pwd").telephone("0123456789").role(Role.ROLE_USER).build();
        Trajet trajet = Trajet.builder().id(10L).nbPlacesDisponibles(5).conducteur(Utilisateur.builder().id(2L).nom("Doe").build()).build();
        Reservation reservation = Reservation.builder()
                .id(100L)
                .trajet(trajet)
                .passager(passager)
                .nbPlacesReservees(1)
                .statutReservation(StatutReservation.EN_ATTENTE)
                .build();

        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(passager.getEmail(), null));
        when(authRepository.findByEmail(passager.getEmail())).thenReturn(Optional.of(passager));
        when(reservRepository.findById(100L)).thenReturn(Optional.of(reservation));
        when(trajetRepository.save(any(Trajet.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(reservRepository.save(any(Reservation.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ReservService service = new ReservService(reservRepository, trajetRepository, authRepository);

        ReservResponse response = service.updateReservation(100L, new ReservRequest(10L, 2));

        assertEquals(2, response.getNbPlacesReservees());
        assertEquals(StatutReservation.EN_ATTENTE, response.getStatutReservation());
        verify(reservRepository).save(any(Reservation.class));
    }

    @Test
    void cancelReservationShouldRejectWhenUserIsNotThePassengerOrAdmin() {
        ReservRepository reservRepository = mock(ReservRepository.class);
        TrajetRepository trajetRepository = mock(TrajetRepository.class);
        AuthRepository authRepository = mock(AuthRepository.class);

        Utilisateur conducteur = Utilisateur.builder().id(2L).nom("Doe").prenom("Jane").email("conducteur@example.com").password("pwd").telephone("0123456789").role(Role.ROLE_USER).build();
        Utilisateur passager = Utilisateur.builder().id(1L).nom("Smith").prenom("John").email("passager@example.com").password("pwd").telephone("0123456789").role(Role.ROLE_USER).build();
        Utilisateur autreUtilisateur = Utilisateur.builder().id(3L).nom("Brown").prenom("Alice").email("autre@example.com").password("pwd").telephone("0123456789").role(Role.ROLE_USER).build();

        Trajet trajet = Trajet.builder().id(10L).conducteur(conducteur).build();
        Reservation reservation = Reservation.builder()
                .id(100L)
                .trajet(trajet)
                .passager(passager)
                .nbPlacesReservees(1)
                .statutReservation(StatutReservation.EN_ATTENTE)
                .build();

        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(autreUtilisateur.getEmail(), null));

        when(authRepository.findByEmail(autreUtilisateur.getEmail())).thenReturn(Optional.of(autreUtilisateur));
        when(reservRepository.findById(100L)).thenReturn(Optional.of(reservation));

        ReservService service = new ReservService(reservRepository, trajetRepository, authRepository);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.cancelReservation(100L));

        assertEquals("Vous n'êtes pas autorisé à annuler cette réservation.", exception.getMessage());
        assertEquals(StatutReservation.EN_ATTENTE, reservation.getStatutReservation());
        verify(reservRepository, never()).save(any(Reservation.class));
    }

    @Test
    void confirmReservationShouldRejectWhenReservationIsAlreadyProcessed() {
        ReservRepository reservRepository = mock(ReservRepository.class);
        TrajetRepository trajetRepository = mock(TrajetRepository.class);
        AuthRepository authRepository = mock(AuthRepository.class);

        Utilisateur conducteur = Utilisateur.builder().id(2L).nom("Doe").prenom("Jane").email("conducteur@example.com").password("pwd").telephone("0123456789").role(Role.ROLE_USER).build();
        Utilisateur passager = Utilisateur.builder().id(1L).nom("Smith").prenom("John").email("passager@example.com").password("pwd").telephone("0123456789").role(Role.ROLE_USER).build();

        Trajet trajet = Trajet.builder().id(10L).conducteur(conducteur).build();
        Reservation reservation = Reservation.builder()
                .id(100L)
                .trajet(trajet)
                .passager(passager)
                .nbPlacesReservees(1)
                .statutReservation(StatutReservation.CONFIRMEE)
                .build();

        SecurityContextHolder.getContext().setAuthentication(new TestingAuthenticationToken(conducteur.getEmail(), null));

        when(authRepository.findByEmail(conducteur.getEmail())).thenReturn(Optional.of(conducteur));
        when(reservRepository.findById(100L)).thenReturn(Optional.of(reservation));

        ReservService service = new ReservService(reservRepository, trajetRepository, authRepository);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> service.confirmReservation(100L));

        assertEquals("Cette réservation a déjà été traitée.", exception.getMessage());
        verify(trajetRepository, never()).save(any(Trajet.class));
    }
}
