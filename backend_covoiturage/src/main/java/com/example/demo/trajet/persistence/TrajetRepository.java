package com.example.demo.trajet.persistence;

import com.example.demo.trajet.model.Trajet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TrajetRepository extends JpaRepository<Trajet,Long> {

   // Optional<Trajet>  findById();
}
