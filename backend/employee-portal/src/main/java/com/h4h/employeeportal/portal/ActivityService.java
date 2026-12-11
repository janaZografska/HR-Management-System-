package com.h4h.employeeportal.portal;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ActivityService {
    private final AuditRepository audit;
    private final NotificationRepository notifications;

    @Transactional
    public void record(String action, UUID employee, String details) {
        var auth = SecurityContextHolder.getContext().getAuthentication();
        var event = new AuditEvent();
        event.setActor(auth == null ? "system" : auth.getName());
        event.setAction(action);
        event.setEmployeeUuid(employee);
        event.setDetails(details);
        audit.save(event);
    }

    @Transactional
    public void notify(UUID user, String message) {
        if (user == null) return;
        var notification = new Notification();
        notification.setUserUuid(user);
        notification.setMessage(message);
        notifications.save(notification);
    }
}
