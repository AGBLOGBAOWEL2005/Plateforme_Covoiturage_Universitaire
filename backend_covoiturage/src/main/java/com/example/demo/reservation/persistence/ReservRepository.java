package com.example.demo.reservation.persistence;

import com.example.demo.reservation.model.Reservation;
import com.example.demo.reservation.model.StatutReservation;
import com.example.demo.trajet.model.Trajet;
import com.example.demo.utilisateur.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReservRepository extends JpaRepository<Reservation,Long> {
    Optional<Reservation> findByPassagerAndTrajetAndStatutReservationIn(
            Utilisateur passager,
            Trajet trajet,
            List<StatutReservation> statuts
    );

    List<Reservation> findByPassager(
            Utilisateur passager);

    List<Reservation> findByTrajet(
            Trajet trajet);

    List<Reservation> findByStatutReservation(StatutReservation statutReservation);

    List<Reservation> findByTrajetId(Long trajetId);

}
