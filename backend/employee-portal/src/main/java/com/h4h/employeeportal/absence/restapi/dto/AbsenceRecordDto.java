package com.h4h.employeeportal.absence.restapi.dto;

import com.h4h.employeeportal.absence.core.enumeration.AbsenceRecordStatusEnum;
import com.h4h.employeeportal.absence.core.enumeration.AbsenceTypeEnum;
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
public class AbsenceRecordDto {

    private UUID id;
    private UUID employeeId;
    private String employeeName;
    private Long employeeNumber;
    private AbsenceTypeEnum type;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long days;
    private AbsenceRecordStatusEnum status;
}