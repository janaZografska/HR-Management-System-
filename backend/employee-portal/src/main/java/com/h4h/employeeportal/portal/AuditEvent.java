package com.h4h.employeeportal.portal;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "portal_audit")
@Getter
@Setter
@NoArgsConstructor
public class AuditEvent {
    @Id
    private UUID id = UUID.randomUUID();

    private String actor;
    private String action;
    private UUID employeeUuid;

    @Column(columnDefinition = "text")
    private String details;

    private OffsetDateTime occurredAt = OffsetDateTime.now();
}
