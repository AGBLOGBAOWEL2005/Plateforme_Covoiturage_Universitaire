package com.example.demo.auth.service;

import com.example.demo.auth.dto.Request.AuthRequest;
import com.example.demo.auth.dto.Request.ForgotPasswordRequest;
import com.example.demo.auth.dto.Request.ResetPasswordRequest;
import com.example.demo.auth.dto.Request.TwoFactorRequest;
import com.example.demo.auth.dto.Request.RegisterRequest;
import com.example.demo.auth.dto.Response.AuthResponse;
import com.example.demo.auth.dto.Response.RegisterResponse;
import com.example.demo.auth.exception.ResetPasswordTokenExpiredException;
import com.example.demo.auth.exception.ResetPasswordTokenInvalidException;
import com.example.demo.auth.exception.TwoFactorCodeExpiredException;
import com.example.demo.auth.exception.TwoFactorCodeInvalidException;
import com.example.demo.auth.persistence.AuthRepository;
import com.example.demo.exception.CompteBloqueException;
import com.example.demo.exception.EmailDejaUtiliseException;
import com.example.demo.exception.IdentifiantsInvalidesException;
import com.example.demo.exception.MailNonValideException;
import com.example.demo.utilisateur.model.Role;
import com.example.demo.utilisateur.model.Utilisateur;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class AuthService {
    private static final long TWO_FACTOR_EXPIRY_MILLIS = 5 * 60 * 1000;
    private static final long RESET_PASSWORD_EXPIRY_MILLIS = 15 * 60 * 1000;

    private final PasswordEncoder passwordEncoder;
    private final AuthRepository repository;
    private final JwtService jwtService;
    private final MailService mailService;

    public AuthService(PasswordEncoder passwordEncoder,
                       AuthRepository repository,
                       JwtService jwtService,
                       MailService mailService) {
        this.passwordEncoder = passwordEncoder;
        this.repository = repository;
        this.jwtService = jwtService;
        this.mailService = mailService;
    }

    public RegisterResponse register(RegisterRequest request) {
        if (repository.findByEmail(request.getEmail()).isPresent()) {
            throw new EmailDejaUtiliseException("Ce mail est déjà utilisé ");
        }

        if (!request.getEmail().endsWith("@esmt.sn")) {
            throw new MailNonValideException(
                    "Seules les adresses @esmt.sn sont autorisées."
            );
        }
        Utilisateur nouvelUtilisateur = Utilisateur.builder()
                .email(request.getEmail())
                .nom(request.getNom())
                .prenom(request.getPrenom())
                .password(passwordEncoder.encode(request.getPassword()))
                .photoProfil("default_avatar.png")
                .telephone(request.getTelephone())
                .role(Role.ROLE_USER)
                .statutCompte(true)
                .build();
        Utilisateur utilisateur = repository.save(nouvelUtilisateur);

        return RegisterResponse.builder()
                .id(utilisateur.getId())
                .nom(utilisateur.getNom())
                .prenom(utilisateur.getPrenom())
                .email(utilisateur.getEmail())
                .telephone(utilisateur.getTelephone())
                .role(utilisateur.getRole())
                .build();
    }

    public AuthResponse login(AuthRequest authRequest) {
        Utilisateur utilisateur = repository.findByEmail(authRequest.getEmail())
                .orElseThrow(() -> new IdentifiantsInvalidesException(
                        "Connexion impossible : email ou mot de passe incorrect."));

        if (!passwordEncoder.matches(authRequest.getPassword(), utilisateur.getPassword())) {
            throw new IdentifiantsInvalidesException(
                    "Connexion impossible : email ou mot de passe incorrect.");
        }

        if (!utilisateur.isStatutCompte()) {
            throw new CompteBloqueException("Connexion impossible : votre compte est bloqué.");
        }

        if (utilisateur.isTwoFactorEnabled()) {
            String code = generateSixDigitCode();
            utilisateur.setTwoFactorCode(code);
            utilisateur.setTwoFactorExpiry(System.currentTimeMillis() + TWO_FACTOR_EXPIRY_MILLIS);
            repository.save(utilisateur);

            String subject = "Code de connexion à deux facteurs";
            String message = "Votre code de vérification est : " + code + "\n" +
                    "Il est valide pendant 5 minutes.";
            mailService.sendEmail(utilisateur.getEmail(), subject, message);

            return AuthResponse.builder()
                    .email(utilisateur.getEmail())
                    .nom(utilisateur.getNom())
                    .prenom(utilisateur.getPrenom())
                    .id(utilisateur.getId())
                    .role(utilisateur.getRole())
                    .twoFactorRequired(true)
                    .message("Un code 2FA a été envoyé sur votre adresse email.")
                    .build();
        }

        String token = jwtService.generateToken(utilisateur);
        return AuthResponse.builder()
                .email(utilisateur.getEmail())
                .nom(utilisateur.getNom())
                .prenom(utilisateur.getPrenom())
                .id(utilisateur.getId())
                .role(utilisateur.getRole())
                .token(token)
                .twoFactorRequired(false)
                .message("Connexion réussie.")
                .build();
    }

    public AuthResponse verifyTwoFactor(TwoFactorRequest request) {
        Utilisateur utilisateur = repository.findByEmail(request.getEmail())
                .orElseThrow(() -> new IdentifiantsInvalidesException(
                        "Connexion impossible : email ou code incorrect."));

        if (utilisateur.getTwoFactorCode() == null || !utilisateur.getTwoFactorCode().equals(request.getCode())) {
            throw new TwoFactorCodeInvalidException("Le code 2FA est invalide.");
        }
        if (utilisateur.getTwoFactorExpiry() == null || utilisateur.getTwoFactorExpiry() < System.currentTimeMillis()) {
            throw new TwoFactorCodeExpiredException("Le code 2FA a expiré.");
        }

        utilisateur.setTwoFactorCode(null);
        utilisateur.setTwoFactorExpiry(null);
        repository.save(utilisateur);

        String token = jwtService.generateToken(utilisateur);
        return AuthResponse.builder()
                .email(utilisateur.getEmail())
                .nom(utilisateur.getNom())
                .prenom(utilisateur.getPrenom())
                .id(utilisateur.getId())
                .role(utilisateur.getRole())
                .token(token)
                .twoFactorRequired(false)
                .message("Connexion réussie.")
                .build();
    }

    public String forgotPassword(ForgotPasswordRequest request) {
        Optional<Utilisateur> utilisateurOptional = repository.findByEmail(request.getEmail());

        if (utilisateurOptional.isPresent()) {
            Utilisateur utilisateur = utilisateurOptional.get();
            String token = UUID.randomUUID().toString();
            utilisateur.setResetPasswordToken(token);
            utilisateur.setResetPasswordExpiry(System.currentTimeMillis() + RESET_PASSWORD_EXPIRY_MILLIS);
            repository.save(utilisateur);

            String subject = "Réinitialisation de votre mot de passe";
            String message = "Utilisez ce code pour réinitialiser votre mot de passe : " + token + "\n" +
                    "Il est valide pendant 15 minutes.";
            mailService.sendEmail(utilisateur.getEmail(), subject, message);
        }

        return "Si un compte existe avec cet email, un lien de réinitialisation a été envoyé.";
    }

    public String resetPassword(ResetPasswordRequest request) {
        Utilisateur utilisateur = repository.findByResetPasswordToken(request.getToken())
                .orElseThrow(() -> new ResetPasswordTokenInvalidException("Le jeton de réinitialisation est invalide."));

        if (utilisateur.getResetPasswordExpiry() == null || utilisateur.getResetPasswordExpiry() < System.currentTimeMillis()) {
            throw new ResetPasswordTokenExpiredException("Le jeton de réinitialisation a expiré.");
        }

        utilisateur.setPassword(passwordEncoder.encode(request.getNewPassword()));
        utilisateur.setResetPasswordToken(null);
        utilisateur.setResetPasswordExpiry(null);
        repository.save(utilisateur);

        return "Votre mot de passe a été réinitialisé avec succès.";
    }

    private String generateSixDigitCode() {
        int value = 100000 + (int) (Math.random() * 900000);
        return String.valueOf(value);
    }
}
