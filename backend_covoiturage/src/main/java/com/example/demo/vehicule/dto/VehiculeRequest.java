package com.example.demo.vehicule.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class VehiculeRequest {
    @NotBlank(message = "La marque est obligatoire")
    private String marque;

    @NotBlank(message = "Le modèle est obligatoire")
    private String modele;

    @NotBlank(message = "La matricule est obligatoire")
    private String matricule;

    @Min(value = 1, message = "Le nombre de places doit être supérieur à 0")
    private int nbPlaces;

    @NotNull(message = "L'identifiant du propriétaire est obligatoire")
    private Long utilisateurId;
}