package com.example.demo.utilisateur.dto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
public record ProfileUpdateRequest(@NotBlank String nom, @NotBlank String prenom,
 @NotBlank @Pattern(regexp="^(77|76|78|70|75)\\d{7}$") String telephone) {}
