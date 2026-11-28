package com.example.demo.avis;
import com.example.demo.auth.persistence.AuthRepository;
import com.example.demo.exception.*;
import com.example.demo.reservation.persistence.ReservRepository;
import com.example.demo.reservation.model.StatutReservation;
import com.example.demo.trajet.model.StatutTrajet;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;
import java.security.Principal;
import java.util.Map;
@RestController @RequestMapping("/api/avis") @RequiredArgsConstructor
public class AvisController {
 private final AvisRepository avis;
 private final ReservRepository reservations;
 private final AuthRepository users;
 public record Request(@NotNull Long reservationId, @NotNull Long cibleId, @Min(1) @Max(5) int note, @Size(max=1000) String commentaire) {}
 private Long userId(Principal principal) {
  return users.findByEmail(principal.getName()).orElseThrow(() -> new UtilisateurIntrouvableException("Utilisateur introuvable")).getId();
 }
 @PostMapping @ResponseStatus(HttpStatus.CREATED) @Transactional
 public Map<String,Long> create(@Valid @RequestBody Request request, Principal principal) {
  Long auteur = userId(principal);
  var r = reservations.findById(request.reservationId()).orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable"));
  if (!r.getPassager().getId().equals(auteur) || !r.getTrajet().getConducteur().getId().equals(request.cibleId()) || r.getStatutReservation()!=StatutReservation.CONFIRMEE || r.getTrajet().getStatutTrajet()!=StatutTrajet.TERMINE)
   throw new ForbiddenOperationException("Seul le passager confirmé peut évaluer le conducteur d’un trajet terminé.");
  if (avis.existsByReservationIdAndAuteurId(request.reservationId(), auteur)) throw new ReservationAlreadyExistsException("Avis déjà enregistré.");
  Avis a = new Avis(); a.setAuteurId(auteur); a.setReservationId(request.reservationId()); a.setCibleId(request.cibleId()); a.setNote(request.note()); a.setCommentaire(request.commentaire());
  return Map.of("id", avis.save(a).getId());
 }
 @GetMapping("/utilisateur/{id}/moyenne") @Transactional(readOnly=true)
 public Map<String,Number> average(@PathVariable Long id) {
  Double moyenne=avis.moyenne(id);
  return Map.of("moyenne", moyenne==null?0.0:moyenne, "nombreAvis", avis.countByCibleId(id));
 }
 @GetMapping("/reservation/{id}/existe")
 public Map<String,Boolean> exists(@PathVariable Long id, Principal principal) {
  return Map.of("existe", avis.existsByReservationIdAndAuteurId(id,userId(principal)));
 }
}
