package com.gestetner.servvista.Models.entity.notifications;

import com.gestetner.servvista.Models.Enums.Organization.Company;
import com.gestetner.servvista.Models.Enums.Organization.Division;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter @Setter @Entity
@Table(name = "user_notification", uniqueConstraints = @UniqueConstraint(name = "uk_notification_recipient_workflow_type", columnNames = {"recipient_user_id", "workflow_id", "notification_type"}))
public class UserNotification {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "notification_id", nullable = false, updatable = false) private Long notificationId;
    @Column(name = "recipient_user_id", nullable = false) private Long recipientUserId;
    @Column(name = "workflow_id", nullable = false) private Long workflowId;
    @Column(name = "notification_type", nullable = false, length = 50) private String notificationType;
    @Column(name = "title", nullable = false, length = 150) private String title;
    @Column(name = "message", nullable = false, length = 500) private String message;
    @Enumerated(EnumType.STRING) @Column(name = "company", nullable = false, length = 20) private Company company;
    @Enumerated(EnumType.STRING) @Column(name = "division", nullable = false, length = 20) private Division division;
    @Column(name = "read_at") private LocalDateTime readAt;
    @Column(name = "created_at", nullable = false) private LocalDateTime createdAt;
}
