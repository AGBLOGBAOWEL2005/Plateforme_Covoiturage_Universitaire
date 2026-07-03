package com.example.demo.reservation.controllers;

import com.example.demo.reservation.doa.Request.ReservRequest;
import com.example.demo.reservation.doa.Response.ReservResponse;
import com.example.demo.reservation.service.ReservService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reservations")
public class ReservController {
    public  final ReservService reservService ;

    public ReservController(ReservService reservService){
        this.reservService = reservService;
    }

    @PostMapping
    public ResponseEntity createReservation(@Valid @RequestBody ReservRequest request){
        ReservResponse response = reservService.createReservation(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping
    public ResponseEntity<List<ReservResponse>> getMyReservations(){

        return  ResponseEntity.ok(reservService.getMyReservations());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReservResponse> getReservationById(@PathVariable Long id){

        return   ResponseEntity.ok(reservService.getReservationById(id));
    }

    @GetMapping("/trajet/{trajetId}")
    public ResponseEntity<List<ReservResponse>> getReservationsByTrajet(@PathVariable Long trajetId) {
        return ResponseEntity.ok(reservService.getReservationsByTrajet(trajetId));
    }

    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<ReservResponse>> getReservationsByStatus(@PathVariable String statut) {
        return ResponseEntity.ok(reservService.getReservationsByStatus(statut));
    }

    @GetMapping("/admin/all")
    public ResponseEntity<List<ReservResponse>> getAllReservationsForAdmin() {
        return ResponseEntity.ok(reservService.getAllReservationsForAdmin());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReservResponse> updateReservation(
            @PathVariable Long id,
            @Valid @RequestBody ReservRequest request) {
        return ResponseEntity.ok(reservService.updateReservation(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReservation(@PathVariable Long id) {
        reservService.deleteReservation(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/cancel")
    public ResponseEntity<ReservResponse> cancelReservation(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                reservService.cancelReservation(id));
    }

    @PutMapping("/{id}/confirm")
    public ResponseEntity<ReservResponse> confirmReservation(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                reservService.confirmReservation(id));
    }

    @PutMapping("/{id}/reject")
    public ResponseEntity<ReservResponse> rejectReservation(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                reservService.rejectReservation(id));
    }
}
