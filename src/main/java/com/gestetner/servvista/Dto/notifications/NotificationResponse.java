package com.gestetner.servvista.Dto.notifications;

import com.gestetner.servvista.Models.Enums.Organization.Company;
import com.gestetner.servvista.Models.Enums.Organization.Division;
import java.time.LocalDateTime;

public record NotificationResponse(Long notificationId, Long workflowId, String notificationType,
        String title, String message, Company company, Division division, boolean read,
        LocalDateTime createdAt) {}
