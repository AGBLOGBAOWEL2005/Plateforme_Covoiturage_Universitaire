package com.example.demo.reservation.doa.Request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReservRequest {
    @NotNull(message = "Le trajet est obligatoire.")
    private Long trajetId;

    @Min(value = 1, message = "Vous devez réserver au moins une place.")
    private int nbPlacesReservees;

}
