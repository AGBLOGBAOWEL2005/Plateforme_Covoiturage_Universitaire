package com.example.demo.utilisateur.persistence;

import com.example.demo.utilisateur.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<Utilisateur,Long> {

}
