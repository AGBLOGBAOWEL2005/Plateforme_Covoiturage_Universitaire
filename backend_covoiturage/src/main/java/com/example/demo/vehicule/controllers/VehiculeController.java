package com.example.demo.vehicule.controllers;

import com.example.demo.vehicule.dto.VehiculeRequest;
import com.example.demo.vehicule.dto.VehiculeResponse;
import com.example.demo.vehicule.service.VehiculeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final VehiculeService vehiculeService;

    @GetMapping
    public ResponseEntity<List<VehiculeResponse>> getAllVehicules() {
        return ResponseEntity.ok(vehiculeService.getAllVehicules());
    }

    @GetMapping("/{id}")
    public ResponseEntity<VehiculeResponse> getVehiculeById(@PathVariable Long id) {
        return ResponseEntity.ok(vehiculeService.getVehiculeById(id));
    }

    @GetMapping("/proprietaire/{utilisateurId}")
    public ResponseEntity<List<VehiculeResponse>> getMyVehicules(@PathVariable Long utilisateurId) {
        return ResponseEntity.ok(vehiculeService.getMyVehicules(utilisateurId));
    }

    @PostMapping
    public ResponseEntity<VehiculeResponse> createVehicule(@Valid @RequestBody VehiculeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vehiculeService.createVehicule(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<VehiculeResponse> updateVehicule(@PathVariable Long id, @Valid @RequestBody VehiculeRequest request) {
        return ResponseEntity.ok(vehiculeService.updateVehicule(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteVehicule(@PathVariable Long id) {
        vehiculeService.deleteVehicule(id);
        return ResponseEntity.noContent().build();
    }
}
