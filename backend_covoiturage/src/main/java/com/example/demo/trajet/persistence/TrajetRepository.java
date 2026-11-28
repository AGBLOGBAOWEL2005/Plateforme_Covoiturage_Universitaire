package com.example.demo.trajet.persistence;

import com.example.demo.trajet.model.Trajet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TrajetRepository extends JpaRepository<Trajet,Long> {

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select t from Trajet t where t.id = :id")
    Optional<Trajet> findForUpdate(@org.springframework.data.repository.query.Param("id") Long id);
}
