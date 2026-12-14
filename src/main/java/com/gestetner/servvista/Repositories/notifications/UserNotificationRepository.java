package com.gestetner.servvista.Repositories.notifications;

import com.gestetner.servvista.Models.entity.notifications.UserNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserNotificationRepository extends JpaRepository<UserNotification, Long> {
    List<UserNotification> findTop50ByRecipientUserIdOrderByCreatedAtDesc(Long recipientUserId);
    Optional<UserNotification> findByNotificationIdAndRecipientUserId(Long notificationId, Long recipientUserId);
    List<UserNotification> findAllByRecipientUserIdAndReadAtIsNull(Long recipientUserId);
    boolean existsByRecipientUserIdAndWorkflowIdAndNotificationType(Long recipientUserId, Long workflowId, String notificationType);
}
