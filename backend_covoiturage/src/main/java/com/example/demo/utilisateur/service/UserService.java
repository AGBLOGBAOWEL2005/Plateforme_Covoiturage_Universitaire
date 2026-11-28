package com.example.demo.utilisateur.service;

import com.example.demo.auth.persistence.AuthRepository;
import com.example.demo.exception.ForbiddenOperationException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.exception.UtilisateurIntrouvableException;
import com.example.demo.utilisateur.dto.UserRequest;
import com.example.demo.utilisateur.dto.UserResponse;
import com.example.demo.utilisateur.model.Role;
import com.example.demo.utilisateur.model.Utilisateur;
import com.example.demo.utilisateur.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;

    private Utilisateur getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return authRepository.findByEmail(email)
                .orElseThrow(() -> new UtilisateurIntrouvableException("Utilisateur introuvable"));
    }

    private boolean isAdmin(Utilisateur utilisateur) {
        return utilisateur.getRole() == Role.ROLE_ADMIN;
    }

    private void ensureAdmin() {
        Utilisateur currentUser = getCurrentUser();
        if (!isAdmin(currentUser)) {
            throw new ForbiddenOperationException("Seul un administrateur peut effectuer cette action.");
        }
    }

    private void ensureOwnerOrAdmin(Long targetUserId) {
        Utilisateur currentUser = getCurrentUser();
        if (!isAdmin(currentUser) && !currentUser.getId().equals(targetUserId)) {
            throw new ForbiddenOperationException("Vous ne pouvez modifier ou supprimer que votre propre compte.");
        }
    }

    private UserResponse mapToResponse(Utilisateur utilisateur) {
        return UserResponse.builder()
                .id(utilisateur.getId())
                .nom(utilisateur.getNom())
                .prenom(utilisateur.getPrenom())
                .email(utilisateur.getEmail())
                .telephone(utilisateur.getTelephone())
                .photoProfil(utilisateur.getPhotoProfil())
                .statutCompte(utilisateur.isStatutCompte())
                .role(utilisateur.getRole())
                .build();
    }

    public UserResponse updateOwnProfile(com.example.demo.utilisateur.dto.ProfileUpdateRequest request) {
        Utilisateur user = getCurrentUser();
        user.setNom(request.nom());
        user.setPrenom(request.prenom());
        user.setTelephone(request.telephone());
        return mapToResponse(userRepository.save(user));
    }

    public UserResponse getCurrentUserProfile() {
        return mapToResponse(getCurrentUser());
    }

    public List<UserResponse> getAllUsers() {
        ensureAdmin();
        return userRepository.findAll().stream().map(this::mapToResponse).toList();
    }

    public UserResponse getUserById(Long id) {
        ensureAdmin();
        Utilisateur utilisateur = userRepository.findById(id)
                .orElseThrow(() -> new UtilisateurIntrouvableException("Utilisateur introuvable"));
        return mapToResponse(utilisateur);
    }

    public UserResponse createUser(UserRequest request) {
        ensureAdmin();
        Utilisateur utilisateur = Utilisateur.builder()
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .telephone(request.getTelephone())
                .photoProfil(request.getPhotoProfil())
                .statutCompte(request.getStatutCompte() != null ? request.getStatutCompte() : true)
                .role(request.getRole() != null ? request.getRole() : Role.ROLE_USER)
                .build();

        return mapToResponse(userRepository.save(utilisateur));
    }

    public UserResponse updateUser(Long id, UserRequest request) {
        ensureOwnerOrAdmin(id);
        Utilisateur utilisateur = userRepository.findById(id)
                .orElseThrow(() -> new UtilisateurIntrouvableException("Utilisateur introuvable"));

        utilisateur.setNom(request.getNom());
        utilisateur.setPrenom(request.getPrenom());
        utilisateur.setEmail(request.getEmail());
        utilisateur.setTelephone(request.getTelephone());

        if (isAdmin(getCurrentUser())) {
            utilisateur.setPhotoProfil(request.getPhotoProfil());
            utilisateur.setStatutCompte(request.getStatutCompte() != null ? request.getStatutCompte() : utilisateur.isStatutCompte());
            utilisateur.setRole(request.getRole() != null ? request.getRole() : utilisateur.getRole());
        } else {
            utilisateur.setPhotoProfil(request.getPhotoProfil() != null ? request.getPhotoProfil() : utilisateur.getPhotoProfil());
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            utilisateur.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return mapToResponse(userRepository.save(utilisateur));
    }

    public void deleteUser(Long id) {
        ensureOwnerOrAdmin(id);
        Utilisateur utilisateur = userRepository.findById(id)
                .orElseThrow(() -> new UtilisateurIntrouvableException("Utilisateur introuvable"));
        userRepository.delete(utilisateur);
    }

    public UserResponse blockUser(Long id) {
        ensureAdmin();
        Utilisateur utilisateur = userRepository.findById(id)
                .orElseThrow(() -> new UtilisateurIntrouvableException("Utilisateur introuvable"));
        utilisateur.setStatutCompte(false);
        return mapToResponse(userRepository.save(utilisateur));
    }

    public UserResponse unblockUser(Long id) {
        ensureAdmin();
        Utilisateur utilisateur = userRepository.findById(id)
                .orElseThrow(() -> new UtilisateurIntrouvableException("Utilisateur introuvable"));
        utilisateur.setStatutCompte(true);
        return mapToResponse(userRepository.save(utilisateur));
    }

    public UserResponse updateProfilePhoto(MultipartFile file) {
        Utilisateur currentUser = getCurrentUser();
        if (file == null || file.isEmpty()) {
            throw new ResourceNotFoundException("Veuillez sélectionner une image.");
        }

        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new ForbiddenOperationException("Le fichier doit être une image.");
        }

        try {
            Path uploadDir = Paths.get("src", "main", "resources", "static", "uploads", "profiles");
            Files.createDirectories(uploadDir);

            String originalName = file.getOriginalFilename();
            String fileName = UUID.randomUUID() + "_" + (originalName != null ? originalName.replaceAll("\\s", "_") : "photo.png");
            Path target = uploadDir.resolve(fileName).normalize();
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            currentUser.setPhotoProfil("/uploads/profiles/" + fileName);
            return mapToResponse(userRepository.save(currentUser));
        } catch (IOException e) {
            throw new ResourceNotFoundException("Impossible de télécharger la photo de profil.");
        }
    }
}
