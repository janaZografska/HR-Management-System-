package com.h4h.employeeportal.portal;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "portal_notification")
@Getter
@Setter
@NoArgsConstructor
public class Notification {
    @Id
    private UUID id = UUID.randomUUID();

    private UUID userUuid;
    private String message;

    @Column(name = "is_read")
    private boolean read;

    private OffsetDateTime occurredAt = OffsetDateTime.now();
}
