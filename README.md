# Covoiturage universitaire — intégration Flutter / Spring Boot

Version harmonisée à partir des deux archives fournies. Aucun push effectué.

## Contrats modifiés
- PUT /api/users/me : nom, prenom, telephone uniquement; email et mot de passe conservés.
- GET /api/trajets?depart=...&arrivee=... : filtres insensibles à la casse (en mémoire, à optimiser).
- PATCH /api/trajets/{id}/statut : {"statutTrajet":"EN_COURS"} ou TERMINE/ANNULE selon transition; fonctionne à zéro place.
- POST /api/avis : reservationId, cibleId, note (1–5), commentaire (1000 caractères maximum). Passager confirmé, trajet terminé, conducteur cible, unicité par réservation/auteur.
- GET /api/avis/utilisateur/{id}/moyenne : moyenne et nombreAvis.
- GET /api/avis/reservation/{id}/existe : existe pour le compte connecté.
- Inscription : ROLE_USER, véhicule ajouté après connexion; collecte fictive de carte étudiante supprimée (vérification documentaire à concevoir).
- Réservation : trajet PLANIFIE requis; verrou pessimiste à la création, transaction.
- CORS : ports localhost/127.0.0.1 en développement; à limiter au domaine réel en production.
- JWT : refus des comptes désactivés; contrôle propriétaire pour mutations des trajets.

## Démarrer
Configurer PostgreSQL et copier application-local.properties.example vers application-local.properties dans backend_covoiturage/src/main/resources (valeurs privées). La clé JWT et SMTP ne sont pas fournis. Sauvegarder la base avant mise à jour du schéma (nouvelle table avis).

```sh
cd backend_covoiturage
mvn spring-boot:run
```

Dans un autre terminal :
```sh
cd frontend
flutter pub get
flutter run -d chrome --dart-define=API_BASE_URL=http://localhost:8080/api
```
Pour émulateur Android, utiliser 10.0.2.2 au lieu de localhost. Configurer les clés Maps et vérifier les règles Firebase avant publication.

## Validation requise
`mvn test`, `flutter analyze`, `flutter test`, `flutter build web`. Compilation Maven tentée mais téléchargement du wrapper impossible; Flutter absent. Aucun test d'intégration réel exécuté.
Scénarios manuels : inscription valide/invalide, 2FA, édition du profil, recherche départ/arrivée, création d'un trajet avec véhicule, réservation concurrente, confirmation, démarrage et fin à zéro place, avis et doublon, refus des mutations d'un autre conducteur et des JWT d'un compte bloqué.

## Limites restantes
Carte étudiante non vérifiée, coordonnées départ/arrivée non persistées, stockage photo Firebase et API backend non unifiés, sécurité Firebase à auditer, autorisations véhicules/messages/notifications et concurrence des autres mutations de réservation à approfondir. Les anciennes routes de modification de trajet restent disponibles; les clients Flutter utilisent désormais la route dédiée au statut. Les workflows existants du backend sont conservés, non exécutés. Vérifier les configurations locales avant Git.
