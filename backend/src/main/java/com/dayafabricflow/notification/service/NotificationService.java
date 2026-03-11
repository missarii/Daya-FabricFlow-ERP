package com.dayafabricflow.notification.service;

import com.dayafabricflow.notification.entity.Notification;
import com.dayafabricflow.notification.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;

    @Transactional
    public Notification notifyRole(String roleCode, String category, String severity, String title, String message, String entityType, Long entityId) {
        return notificationRepository.save(Notification.builder()
                .roleCode(roleCode)
                .category(category)
                .severity(severity)
                .title(title)
                .message(message)
                .entityType(entityType)
                .entityId(entityId)
                .build());
    }

    public List<Notification> getForUser(Long userId, List<String> roles) {
        List<String> safeRoles = (roles == null || roles.isEmpty()) ? List.of("NONE") : roles;
        return notificationRepository.findForUserOrRoles(userId, safeRoles);
    }

    @Transactional
    public void markRead(Long id) {
        notificationRepository.findById(id).ifPresent(n -> {
            n.setRead(true);
            notificationRepository.save(n);
        });
    }

    @Transactional
    public void markAllRead(Long userId, List<String> roles) {
        List<Notification> items = getForUser(userId, roles);
        items.forEach(n -> n.setRead(true));
        notificationRepository.saveAll(items);
    }
}
