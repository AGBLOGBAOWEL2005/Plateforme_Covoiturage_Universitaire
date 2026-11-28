package com.example.demo.avis;
import jakarta.persistence.*;
import lombok.*;
@Entity @Getter @Setter @NoArgsConstructor
@Table(name="avis", uniqueConstraints=@UniqueConstraint(columnNames={"reservation_id","auteur_id"}))
public class Avis {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="reservation_id",nullable=false) private Long reservationId;
 @Column(name="auteur_id",nullable=false) private Long auteurId;
 @Column(nullable=false) private Long cibleId;
 @Column(nullable=false) private int note;
 @Column(length=1000) private String commentaire;
}
