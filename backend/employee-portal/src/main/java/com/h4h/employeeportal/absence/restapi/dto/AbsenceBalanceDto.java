package com.h4h.employeeportal.absence.restapi.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AbsenceBalanceDto {

    private UUID absenceId;
    private Integer year;
    private Integer maxDays;
    private boolean manualOverride;
    private String adjustmentReason;
    private Integer baseDays;
    private Integer educationBonus;
    private Integer experienceBonus;
    private Integer usedDays;
    private Integer remainingDays;
    private LocalDate validFrom;
    private LocalDate validTo;
}
