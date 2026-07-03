package com.example.demo.trajet.model;

import com.example.demo.reservation.model.Reservation;
import com.example.demo.utilisateur.model.Utilisateur;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "trajets")
public class Trajet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, name = "point_depart")
    private String pointDepart;

    @Column(nullable = false, name = "point_arrivee")
    private String pointArrivee;

    @Column(nullable = false, name = "date_depart")
    private LocalDate dateDepart;

    @Column(name = "heure_depart", nullable = false)
    private LocalTime heureDepart;

    @Column(name = "nb_places_disponibles", nullable = false)
    private int nbPlacesDisponibles;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutTrajet statutTrajet = StatutTrajet.PLANIFIE;

    @ManyToOne
    @JoinColumn(name = "conducteur_id",nullable = false)
    private Utilisateur conducteur;

    @Builder.Default
    @OneToMany(mappedBy = "trajet")
    private List<Reservation> reservations = new ArrayList<>();
}
