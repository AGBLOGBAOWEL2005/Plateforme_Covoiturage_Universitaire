package com.example.demo.notifications.persistence;

import com.example.demo.notifications.model.Notification;
import com.example.demo.utilisateur.model.Utilisateur;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByRecipientOrderByDateCreationDesc(Utilisateur recipient);
}
