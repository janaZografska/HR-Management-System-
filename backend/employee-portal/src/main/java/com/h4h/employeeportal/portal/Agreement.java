package com.h4h.employeeportal.portal;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

@Entity
@Table(name = "portal_agreement")
@Getter
@Setter
@NoArgsConstructor
public class Agreement {
    @Id
    private UUID id = UUID.randomUUID();

    private UUID employeeUuid;
    private String title;
    private BigDecimal salary;
    private String currency;
    private LocalDate startDate;
    private LocalDate endDate;

    @Column(columnDefinition = "text")
    private String content;

    private OffsetDateTime createdAt = OffsetDateTime.now();
}
