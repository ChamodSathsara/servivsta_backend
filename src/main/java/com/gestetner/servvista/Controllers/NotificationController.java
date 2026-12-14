package com.gestetner.servvista.Controllers;

import com.gestetner.servvista.Dto.notifications.NotificationResponse;
import com.gestetner.servvista.Service.NotificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.access.prepost.PreAuthorize;
import java.util.List;

@RestController @RequestMapping("/api/notifications") @PreAuthorize("hasRole('COORDINATOR')")
public class NotificationController {
    private final NotificationService service;
    public NotificationController(NotificationService service) { this.service = service; }
    @GetMapping public List<NotificationResponse> get(@AuthenticationPrincipal Jwt jwt) { return service.getForUser(userId(jwt)); }
    @PatchMapping("/{id}/read") public NotificationResponse read(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) { return service.markRead(id, userId(jwt)); }
    @PatchMapping("/read-all") public ResponseEntity<Void> readAll(@AuthenticationPrincipal Jwt jwt) { service.markAllRead(userId(jwt)); return ResponseEntity.noContent().build(); }
    private Long userId(Jwt jwt) { return ((Number) jwt.getClaim("userId")).longValue(); }
}
