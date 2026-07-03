package com.example.demo.auth.dto.Response;

import com.example.demo.utilisateur.model.Role;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {
    private String token;

    private Long id;

    private String nom;

    private String prenom;

    private String email;

    private Role role;

    private boolean twoFactorRequired;

    private String message;
}
