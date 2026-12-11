package com.h4h.employeeportal.absence.restapi.dto;

import com.h4h.employeeportal.absence.core.enumeration.AbsenceStatusEnum;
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
public class VacationPlanDto {

    private UUID absenceId;
    private UUID employeeId;
    private String employeeName;
    private Long employeeNumber;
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
    private AbsenceStatusEnum absenceStatus;
}
