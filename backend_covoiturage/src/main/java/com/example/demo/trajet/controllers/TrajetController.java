package com.example.demo.trajet.controllers;

import com.example.demo.trajet.dto.TrajetRequest;
import com.example.demo.trajet.dto.TrajetResponse;
import com.example.demo.trajet.service.TrajetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trajets")
@RequiredArgsConstructor
public class TrajetController {

    private final TrajetService trajetService;

    @GetMapping
    public ResponseEntity<List<TrajetResponse>> getAllTrajets(@RequestParam(required = false) String depart, @RequestParam(required = false) String arrivee) {
        return ResponseEntity.ok(trajetService.getAllTrajets(depart, arrivee));
    }

    @GetMapping("/{id}")
    public ResponseEntity<TrajetResponse> getTrajetById(@PathVariable Long id) {
        return ResponseEntity.ok(trajetService.getTrajetById(id));
    }

    @PostMapping
    public ResponseEntity<TrajetResponse> createTrajet(@Valid @RequestBody TrajetRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(trajetService.createTrajet(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<TrajetResponse> updateTrajet(@PathVariable Long id, @Valid @RequestBody TrajetRequest request) {
        return ResponseEntity.ok(trajetService.updateTrajet(id, request));
    }

    @PatchMapping("/{id}/statut")
    public ResponseEntity<TrajetResponse> updateStatus(@PathVariable Long id, @RequestBody java.util.Map<String, com.example.demo.trajet.model.StatutTrajet> body) {
        return ResponseEntity.ok(trajetService.updateStatus(id, body.get("statutTrajet")));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTrajet(@PathVariable Long id) {
        trajetService.deleteTrajet(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/conducteur/{conducteurId}")
    public ResponseEntity<List<TrajetResponse>> getTrajetsByConducteur(@PathVariable Long conducteurId) {
        return ResponseEntity.ok(trajetService.getTrajetsByConducteur(conducteurId));
    }
}
