package com.example.demo.notifications.service;

import com.example.demo.auth.service.MailService;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.notifications.model.Notification;
import com.example.demo.notifications.model.NotificationType;
import com.example.demo.notifications.persistence.NotificationRepository;
import com.example.demo.reservation.model.Reservation;
import com.example.demo.reservation.persistence.ReservRepository;
import com.example.demo.trajet.model.Trajet;
import com.example.demo.utilisateur.model.Utilisateur;
import com.example.demo.utilisateur.persistence.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final MailService mailService;
    private final UserRepository userRepository;
    private final ReservRepository reservRepository;

    public Notification createAndSaveNotification(Utilisateur recipient,
                                                  String titre,
                                                  String contenu,
                                                  NotificationType type,
                                                  Long referenceId) {
        Notification notification = Notification.builder()
                .recipient(recipient)
                .titre(titre)
                .contenu(contenu)
                .type(type)
                .referenceId(referenceId)
                .build();

        Notification saved = notificationRepository.save(notification);

        if (recipient != null && recipient.getEmail() != null && mailService != null) {
            try {
                mailService.sendEmail(recipient.getEmail(), titre, contenu);
            } catch (Exception ignored) {
            }
        }

        return saved;
    }

    public void notifyReservationEvent(Reservation reservation,
                                       NotificationType type,
                                       String title,
                                       String content) {
        if (reservation == null || reservation.getTrajet() == null) {
            return;
        }

        createAndSaveNotification(
                reservation.getTrajet().getConducteur(),
                title,
                content,
                type,
                reservation.getId()
        );

        createAndSaveNotification(
                reservation.getPassager(),
                title,
                content,
                type,
                reservation.getId()
        );

    }

    public void notifyTrajetChange(Trajet trajet,
                                   NotificationType type,
                                   String title,
                                   String content) {
        if (trajet == null || trajet.getId() == null) {
            return;
        }

        List<Reservation> reservations = reservRepository != null
                ? reservRepository.findByTrajet(trajet)
                : List.of();

        for (Reservation reservation : reservations) {
            if (reservation.getPassager() != null) {
                createAndSaveNotification(reservation.getPassager(), title, content, type, trajet.getId());

            }
        }
    }

    public List<Notification> getNotificationsForUser(Long userId) {
        Utilisateur user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur introuvable"));
        return notificationRepository.findByRecipientOrderByDateCreationDesc(user);
    }

    public Notification markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification introuvable"));
        notification.setEstLu(true);
        return notificationRepository.save(notification);
    }
}
