package com.h4h.employeeportal.portal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {
    List<Notification> findTop100ByUserUuidOrderByOccurredAtDesc(UUID userUuid);
}
