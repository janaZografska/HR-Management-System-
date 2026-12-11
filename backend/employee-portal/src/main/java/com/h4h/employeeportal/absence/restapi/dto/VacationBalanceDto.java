package com.h4h.employeeportal.absence.restapi.dto;

import com.h4h.employeeportal.employee.core.enumeration.EmployeePositionEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class VacationBalanceDto {

    private UUID employeeId;
    private String employeeName;
    private Long employeeNumber;
    private EmployeePositionEnum position;
    private AbsenceBalanceDto previousYear;
    private AbsenceBalanceDto currentYear;
    private Integer totalAvailableDays;
}
