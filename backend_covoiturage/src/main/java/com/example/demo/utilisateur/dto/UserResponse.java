package com.example.demo.utilisateur.dto;

import com.example.demo.utilisateur.model.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String photoProfil;
    private boolean statutCompte;
    private Role role;
}
