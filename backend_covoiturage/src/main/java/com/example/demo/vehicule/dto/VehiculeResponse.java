package com.example.demo.vehicule.dto;

import lombok.*;

@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VehiculeResponse {
    private Long id;
    private String marque;
    private String modele;
    private String matricule;
    private int nbPlaces;
    private Long proprietaireId;
}