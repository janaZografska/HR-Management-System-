package com.h4h.employeeportal.holiday.core.model;

import com.h4h.employeeportal.shared.BaseEntity;
import com.h4h.employeeportal.holiday.core.enumeration.PublicHolidaySourceEnum;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
@Table(name = "abs_public_holiday")
public class PublicHoliday extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID uuid;

    @Column(name = "country_code", nullable = false, length = 2)
    private String countryCode;

    @Column(name = "holiday_date", nullable = false)
    private LocalDate date;

    @Column(name = "name", nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "source", nullable = false)
    private PublicHolidaySourceEnum source;
}