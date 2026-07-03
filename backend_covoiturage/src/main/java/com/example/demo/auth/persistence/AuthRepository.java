package com.example.demo.auth.persistence;

import com.example.demo.utilisateur.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthRepository extends JpaRepository<Utilisateur,Long> {
    Optional<Utilisateur> findByEmail(String email);
    Optional<Utilisateur> findByResetPasswordToken(String token);
}
