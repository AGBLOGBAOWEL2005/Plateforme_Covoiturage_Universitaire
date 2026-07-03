package com.example.demo.trajet.dto;

import com.example.demo.trajet.model.StatutTrajet;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class TrajetRequest {

    @NotBlank(message = "Le point de départ est obligatoire")
    private String pointDepart;

    @NotBlank(message = "Le point d'arrivée est obligatoire")
    private String pointArrivee;

    @NotNull(message = "La date de départ est obligatoire")
    private LocalDate dateDepart;

    @NotNull(message = "L'heure de départ est obligatoire")
    private LocalTime heureDepart;

    @Min(value = 1, message = "Le nombre de places doit être supérieur à 0")
    private int nbPlacesDisponibles;

    @NotNull(message = "L'identifiant du conducteur est obligatoire")
    private Long conducteurId;

    private StatutTrajet statutTrajet;
}
