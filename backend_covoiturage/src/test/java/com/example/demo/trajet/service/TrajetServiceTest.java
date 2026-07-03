package com.example.demo.trajet.service;

import com.example.demo.trajet.dto.TrajetRequest;
import com.example.demo.trajet.dto.TrajetResponse;
import com.example.demo.trajet.model.Trajet;
import com.example.demo.trajet.persistence.TrajetRepository;
import com.example.demo.utilisateur.model.Utilisateur;
import com.example.demo.utilisateur.persistence.UserRepository;
import com.example.demo.vehicule.persistence.VehiculeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrajetServiceTest {

    @Mock
    private TrajetRepository trajetRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private VehiculeRepository vehiculeRepository;

    @InjectMocks
    private TrajetService trajetService;

    @Test
    void shouldCreateTrajetWithConducteur() {
        TrajetRequest request = TrajetRequest.builder()
                .pointDepart("Tunis")
                .pointArrivee("Sousse")
                .dateDepart(LocalDate.of(2026, 6, 30))
                .heureDepart(LocalTime.of(8, 30))
                .nbPlacesDisponibles(3)
                .conducteurId(7L)
                .build();

        Utilisateur conducteur = Utilisateur.builder().id(7L).build();
        when(userRepository.findById(7L)).thenReturn(Optional.of(conducteur));
        when(vehiculeRepository.findByUtilisateurId(7L)).thenReturn(Optional.of(new com.example.demo.vehicule.model.Vehicule()));
        when(trajetRepository.save(any(Trajet.class))).thenAnswer(invocation -> invocation.getArgument(0));

        TrajetResponse response = trajetService.createTrajet(request);

        assertThat(response.getPointDepart()).isEqualTo("Tunis");
        assertThat(response.getConducteurId()).isEqualTo(7L);
    }

    @Test
    void shouldRejectTrajetCreationWhenConducteurHasNoVehicle() {
        TrajetRequest request = TrajetRequest.builder()
                .pointDepart("Tunis")
                .pointArrivee("Sousse")
                .dateDepart(LocalDate.of(2026, 6, 30))
                .heureDepart(LocalTime.of(8, 30))
                .nbPlacesDisponibles(3)
                .conducteurId(7L)
                .build();

        Utilisateur conducteur = Utilisateur.builder().id(7L).build();
        when(userRepository.findById(7L)).thenReturn(Optional.of(conducteur));
        when(vehiculeRepository.findByUtilisateurId(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trajetService.createTrajet(request))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Impossible de créer un trajet sans véhicule enregistré.");
    }
}
