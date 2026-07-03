package com.example.demo.trajet.dto;

import com.example.demo.trajet.model.StatutTrajet;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TrajetResponse {
    private Long id;
    private String pointDepart;
    private String pointArrivee;
    private LocalDate dateDepart;
    private LocalTime heureDepart;
    private int nbPlacesDisponibles;
    private StatutTrajet statutTrajet;
    private Long conducteurId;
    private String conducteurNom;
}
