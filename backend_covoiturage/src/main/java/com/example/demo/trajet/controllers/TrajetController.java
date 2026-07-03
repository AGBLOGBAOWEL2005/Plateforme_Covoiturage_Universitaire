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
    public ResponseEntity<List<TrajetResponse>> getAllTrajets() {
        return ResponseEntity.ok(trajetService.getAllTrajets());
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
