# Plateforme Covoiturage Universitaire

## Description

Ce dépôt contient le backend Spring Boot de l'application de covoiturage universitaire. Il expose une API REST sécurisée par JWT, avec:
- authentification par email/mot de passe
- validation 2FA par email
- mot de passe oublié / réinitialisation par email
- gestion des utilisateurs, trajets, véhicules et réservations

Ce fichier README est destiné aux développeurs frontend pour comprendre comment consommer l'API et démarrer le backend localement.

## Prérequis

- Java 17
- Maven
- PostgreSQL
- SMTP fonctionnel pour l'envoi d'emails (ou un service de test comme Mailtrap)

## Installation et démarrage

1. Ouvrir le dossier `backend_covoiturage/backend_covoiturage` dans votre IDE.
2. Créer la base de données PostgreSQL avec le nom : `Plateforme_Covoiturage` avant d'exécuter le projet.
3. Configurer PostgreSQL dans `src/main/resources/application.properties`:
   - `spring.datasource.url`
   - `spring.datasource.username`
   - `spring.datasource.password`
4. Configurer le SMTP dans `src/main/resources/application.properties`:
   - `spring.mail.host`
   - `spring.mail.port`
   - `spring.mail.username`
   - `spring.mail.password`
   - `spring.mail.properties.mail.smtp.auth=true`
   - `spring.mail.properties.mail.smtp.starttls.enable=true`
5. Construire le projet :
   ```bash
   ./mvnw clean package
   ```
6. Lancer le backend :
   ```bash
   ./mvnw spring-boot:run
   ```
7. Le serveur démarre par défaut sur `http://localhost:8080`

## Base URL

`http://localhost:8080`

## Authentification

### Inscription

- URL : `POST /api/auth/register`
- Body JSON :
  ```json
  {
    "nom": "Dupont",
    "prenom": "Jean",
    "email": "jean.dupont@example.com",
    "password": "Password@123",
    "telephone": "770123456"
  }
  ```

### Connexion

- URL : `POST /api/auth/login`
- Body JSON :
  ```json
  {
    "email": "jean.dupont@example.com",
    "password": "Password@123"
  }
  ```

- Si l'utilisateur a la 2FA activée, la réponse contiendra :
  - `twoFactorRequired: true`
  - `message: "Un code 2FA a été envoyé sur votre adresse email."`

### Validation 2FA

- URL : `POST /api/auth/login/2fa`
- Body JSON :
  ```json
  {
    "email": "jean.dupont@example.com",
    "code": "123456"
  }
  ```

- Réponse : JWT dans le champ `token`.

### Mot de passe oublié

- URL : `POST /api/auth/forgot-password`
- Body JSON :
  ```json
  {
    "email": "jean.dupont@example.com"
  }
  ```

- Le backend envoie un token de réinitialisation par email.

### Réinitialisation de mot de passe

- URL : `POST /api/auth/reset-password`
- Body JSON :
  ```json
  {
    "token": "le-token-recu-par-email",
    "newPassword": "NouveauPassword@123"
  }
  ```

## En-tête d'authentification

Pour toutes les routes privées, ajouter le header :

```
Authorization: Bearer <TOKEN>
```

## API principales

### Utilisateurs

- `GET /api/users/me` : récupérer le profil connecté
- `PUT /api/users/me` : mettre à jour le profil connecté
- `DELETE /api/users/me` : supprimer son propre compte
- `POST /api/users/me/photo` : envoyer une photo de profil (multipart)
- `GET /api/users` : liste de tous les utilisateurs (admin)
- `GET /api/users/{id}` : récupérer un utilisateur par id (admin)
- `PUT /api/users/{id}` : mettre à jour un utilisateur (admin ou propriétaire)
- `DELETE /api/users/{id}` : supprimer un utilisateur (admin ou propriétaire)
- `PUT /api/users/{id}/block` : bloquer un utilisateur (admin)
- `PUT /api/users/{id}/unblock` : débloquer un utilisateur (admin)

### Trajets

- `GET /api/trajets` : lister tous les trajets
- `GET /api/trajets/{id}` : récupérer un trajet par id
- `POST /api/trajets` : créer un trajet
- `PUT /api/trajets/{id}` : mettre à jour un trajet
- `DELETE /api/trajets/{id}` : supprimer un trajet
- `GET /api/trajets/conducteur/{conducteurId}` : lister les trajets d'un conducteur

### Véhicules

- `GET /api/vehicules` : lister tous les véhicules
- `GET /api/vehicules/{id}` : récupérer un véhicule par id
- `GET /api/vehicules/proprietaire/{utilisateurId}` : lister les véhicules d'un propriétaire
- `POST /api/vehicules` : créer un véhicule
- `PUT /api/vehicules/{id}` : mettre à jour un véhicule
- `DELETE /api/vehicules/{id}` : supprimer un véhicule

### Réservations

- `POST /api/reservations` : créer une réservation
- `GET /api/reservations` : récupérer les réservations de l'utilisateur connecté
- `GET /api/reservations/{id}` : récupérer une réservation par id
- `GET /api/reservations/trajet/{trajetId}` : récupérer les réservations d'un trajet
- `GET /api/reservations/statut/{statut}` : récupérer les réservations par statut
- `GET /api/reservations/admin/all` : récupérer toutes les réservations (admin)
- `PUT /api/reservations/{id}` : modifier une réservation
- `DELETE /api/reservations/{id}` : supprimer une réservation
- `PUT /api/reservations/{id}/cancel` : annuler une réservation
- `PUT /api/reservations/{id}/confirm` : confirmer une réservation
- `PUT /api/reservations/{id}/reject` : refuser une réservation

## Conseils pour l'intégration frontend

- Commencer par `POST /api/auth/login`.
- Si `twoFactorRequired` est `true`, rediriger l'utilisateur vers un écran de code 2FA.
- Stocker le token JWT seulement après validation 2FA.
- Utiliser le même token pour tous les appels privés via `Authorization: Bearer <TOKEN>`.
- En cas de mot de passe oublié, appeler d'abord `POST /api/auth/forgot-password`, puis `POST /api/auth/reset-password`.

## Fichiers importants

- `src/main/java/com/example/demo/auth/controller/AuthController.java`
- `src/main/java/com/example/demo/auth/service/AuthService.java`
- `src/main/java/com/example/demo/auth/service/MailService.java`
- `src/main/java/com/example/demo/config/SecurityConfig.java`
- `src/main/java/com/example/demo/utilisateur/controllers/UserController.java`
- `src/main/resources/application.properties`

## Tests

Le projet contient des tests unitaires dans `src/test/java`. Vous pouvez exécuter les tests avec :

```bash
./mvnw test
```

## Remarques

- Les mots de passe sont hachés avec BCrypt.
- Les tokens 2FA et de réinitialisation sont temporaires et stockés dans la table `utilisateurs`.
- Adapter la configuration SMTP selon votre environnement.

