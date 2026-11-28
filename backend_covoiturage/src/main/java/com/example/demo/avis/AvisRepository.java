package com.example.demo.avis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
public interface AvisRepository extends JpaRepository<Avis,Long> {
 boolean existsByReservationIdAndAuteurId(Long reservationId, Long auteurId);
 long countByCibleId(Long cibleId);
 @Query("select avg(a.note) from Avis a where a.cibleId = :cibleId")
 Double moyenne(@org.springframework.data.repository.query.Param("cibleId") Long cibleId);
}
