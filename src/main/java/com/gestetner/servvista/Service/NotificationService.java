package com.gestetner.servvista.Service;

import com.gestetner.servvista.Dto.notifications.NotificationResponse;
import com.gestetner.servvista.Models.Enums.Organization.Company;
import com.gestetner.servvista.Models.Enums.Organization.Division;
import com.gestetner.servvista.Models.entity.identity.Coordinator;
import com.gestetner.servvista.Models.entity.notifications.UserNotification;
import com.gestetner.servvista.Repositories.identity.CoordinatorRepository;
import com.gestetner.servvista.Repositories.notifications.UserNotificationRepository;
import com.gestetner.servvista.Repositories.organization.UserCompanyRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service @Transactional
public class NotificationService {
    private static final String STORES_DISPATCH = "STORES_DISPATCH";
    private final UserNotificationRepository notifications;
    private final CoordinatorRepository coordinators;
    private final UserCompanyRepository userCompanies;

    public NotificationService(UserNotificationRepository notifications, CoordinatorRepository coordinators,
            UserCompanyRepository userCompanies) {
        this.notifications = notifications; this.coordinators = coordinators; this.userCompanies = userCompanies;
    }

    public void notifyStoresDispatch(Long workflowId, String reference, String serialNumber, Company company, Division division) {
        Set<Long> companyUserIds = userCompanies.findAllByCompany(company).stream()
                .map(assignment -> assignment.getUserId()).collect(Collectors.toSet());
        List<Coordinator> recipients = coordinators.findAllWithUser().stream()
                .filter(coordinator -> Boolean.TRUE.equals(coordinator.getUser().getIsActive()))
                .filter(coordinator -> division == coordinator.getDivision())
                .filter(coordinator -> companyUserIds.contains(coordinator.getUserId())).toList();
        LocalDateTime now = LocalDateTime.now();
        for (Coordinator coordinator : recipients) {
            if (notifications.existsByRecipientUserIdAndWorkflowIdAndNotificationType(coordinator.getUserId(), workflowId, STORES_DISPATCH)) continue;
            UserNotification notification = new UserNotification();
            notification.setRecipientUserId(coordinator.getUserId()); notification.setWorkflowId(workflowId);
            notification.setNotificationType(STORES_DISPATCH); notification.setTitle("Machine dispatched from Stores");
            notification.setMessage(reference + " · " + serialNumber + " is ready for coordinator allocation.");
            notification.setCompany(company); notification.setDivision(division); notification.setCreatedAt(now);
            notifications.save(notification);
        }
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getForUser(Long userId) {
        return notifications.findTop50ByRecipientUserIdOrderByCreatedAtDesc(userId).stream().map(this::response).toList();
    }

    public NotificationResponse markRead(Long notificationId, Long userId) {
        UserNotification notification = notifications.findByNotificationIdAndRecipientUserId(notificationId, userId)
                .orElseThrow(() -> new EntityNotFoundException("Notification was not found"));
        if (notification.getReadAt() == null) notification.setReadAt(LocalDateTime.now());
        return response(notifications.save(notification));
    }

    public void markAllRead(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        List<UserNotification> unread = notifications.findAllByRecipientUserIdAndReadAtIsNull(userId);
        unread.forEach(notification -> notification.setReadAt(now)); notifications.saveAll(unread);
    }

    private NotificationResponse response(UserNotification n) {
        return new NotificationResponse(n.getNotificationId(), n.getWorkflowId(), n.getNotificationType(),
                n.getTitle(), n.getMessage(), n.getCompany(), n.getDivision(), n.getReadAt() != null, n.getCreatedAt());
    }
}
