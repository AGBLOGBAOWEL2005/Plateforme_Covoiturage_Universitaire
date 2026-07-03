package com.example.demo.reservation.model;

import com.example.demo.trajet.model.Trajet;
import com.example.demo.utilisateur.model.Utilisateur;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "reservations")
public class Reservation {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, name = "date_reservation")
    private LocalDate dateReservation;

    @Column(name = "nb_places_reservees", nullable = false)
    private int nbPlacesReservees;

    @ManyToOne
    @JoinColumn(name = "trajet_id",nullable = false)
    private Trajet trajet;

    @ManyToOne
    @JoinColumn(name = "passager_id",nullable = false)
    private Utilisateur passager;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_reservation", nullable = false)
    private StatutReservation statutReservation = StatutReservation.EN_ATTENTE;
}
