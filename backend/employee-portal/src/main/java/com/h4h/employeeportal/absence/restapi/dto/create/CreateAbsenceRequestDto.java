package com.h4h.employeeportal.absence.restapi.dto.create;

import com.h4h.employeeportal.absence.core.enumeration.AbsenceTypeEnum;
import jakarta.validation.constraints.NotNull;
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
public class CreateAbsenceRequestDto {

    private LocalDate decisionDate;

    @NotNull
    private LocalDate fromDate;

    private LocalDate toDate;

    @NotNull
    private AbsenceTypeEnum type;

    private UUID absenceId;

    private UUID employeeId;

    private String note;
}
