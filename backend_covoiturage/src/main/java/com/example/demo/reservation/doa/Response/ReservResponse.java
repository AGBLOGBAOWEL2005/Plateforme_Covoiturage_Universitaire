package com.example.demo.reservation.doa.Response;

import com.example.demo.reservation.model.StatutReservation;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservResponse {
    private Long id;

    private LocalDate dateReservation;

    private int nbPlacesReservees;

    private StatutReservation statutReservation;

    private Long trajetId;

    private String pointDepart;

    private String pointArrivee;

    private String conducteur;

    private String passager;

}
