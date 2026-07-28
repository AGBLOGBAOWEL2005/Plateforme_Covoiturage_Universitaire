package com.example.demo.notifications.service;

import com.example.demo.auth.service.MailService;
import com.example.demo.message.service.MessageService;
import com.example.demo.notifications.model.Notification;
import com.example.demo.notifications.model.NotificationType;
import com.example.demo.notifications.persistence.NotificationRepository;
import com.example.demo.utilisateur.model.Utilisateur;
import com.example.demo.utilisateur.persistence.UserRepository;
import com.example.demo.reservation.persistence.ReservRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;


    @Mock
    private MailService mailService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ReservRepository reservRepository;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void shouldPersistNotificationWhenSendingToRecipient() {
        Utilisateur recipient = Utilisateur.builder()
                .id(1L)
                .email("passager@test.com")
                .build();

        when(notificationRepository.save(any(Notification.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Notification notification = notificationService.createAndSaveNotification(
                recipient,
                "Nouvelle réservation",
                "Une réservation a été créée pour votre trajet.",
                NotificationType.RESERVATION_CREATED,
                42L
        );

        assertNotNull(notification);
        assertEquals("Nouvelle réservation", notification.getTitre());
        assertEquals(recipient, notification.getRecipient());
        verify(notificationRepository).save(any(Notification.class));
    }
}
