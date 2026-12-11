package com.h4h.employeeportal.absence.restapi.restservice;

import com.h4h.employeeportal.absence.core.model.Absence;
import com.h4h.employeeportal.absence.core.service.AbsenceService;
import com.h4h.employeeportal.absence.restapi.dto.*;
import com.h4h.employeeportal.absence.restapi.dto.create.CreateAbsenceDto;
import com.h4h.employeeportal.absence.restapi.dto.update.UpdateAbsenceDto;
import com.h4h.employeeportal.absence.restapi.mapper.AbsenceMapper;
import com.h4h.employeeportal.employee.core.model.Employee;
import com.h4h.employeeportal.employee.core.model.EmployeeInfo;
import com.h4h.employeeportal.employee.core.service.EmployeeInfoService;
import com.h4h.employeeportal.employee.core.service.EmployeeService;
import com.h4h.employeeportal.shared.dto.DeleteDto;
import com.querydsl.core.types.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AbsenceRestService {

    private final AbsenceService absenceService;
    private final com.h4h.employeeportal.portal.AccessService access;
    private final AbsenceMapper absenceMapper;
    private final EmployeeService employeeService;
    private final EmployeeInfoService employeeInfoService;

    @Transactional
    public AbsenceDto createAbsence(CreateAbsenceDto createAbsenceDto) {
        Absence savedAbsence =
                absenceService.createAbsence(createAbsenceDto.getEmployeeId(), createAbsenceDto.getYear());
        return absenceMapper.toDto(savedAbsence);
    }

    public List<AbsenceDto> getAllAbsences() {
        return absenceMapper.toDtoList(absenceService.getAllAbsences());
    }

    public AbsenceDto getAbsenceById(UUID absenceUuid) {
        return absenceMapper.toDto(absenceService.getActiveAbsenceById(absenceUuid));
    }

    @Transactional
    public AbsenceDto updateAbsenceStatus(UUID absenceUuid, UpdateAbsenceDto updateAbsenceDto) {
        Absence updated =
                absenceService.updateAbsenceStatus(absenceUuid, absenceMapper.toEntityUpdate(updateAbsenceDto));
        return absenceMapper.toDto(updated);
    }

    public DeleteDto deleteAbsence(UUID absenceUuid) {
        return absenceMapper.toDeletedDto(absenceService.deleteAbsence(absenceUuid));
    }

    @Transactional(readOnly = true)
    public Page<VacationPlanDto> searchVacationPlans(Predicate predicate, Integer year, Pageable pageable) {
        return absenceService.searchVacationPlans(predicate, year, pageable);
    }

    @Transactional(readOnly = true)
    public VacationBalanceDto getVacationBalance(UUID employeeUuid, Integer year) {
        Employee employee = employeeService.getEmployeeById(employeeUuid);
        EmployeeInfo employeeInfo = employeeInfoService.getEmployeeInfoByEmployeeUuid(employeeUuid);

        Absence currentYearAbsence = absenceService.getActiveAbsenceByEmployeeAndYear(employeeUuid, year);

        Absence previousYearAbsence = absenceService
                .findActiveAbsenceByEmployeeAndYear(employeeUuid, year - 1)
                .orElse(null);

        AbsenceBalanceDto currentYear = toAbsenceBalanceDto(currentYearAbsence);
        AbsenceBalanceDto previousYear = toAbsenceBalanceDto(previousYearAbsence);

        boolean expired =
                previousYearAbsence != null && previousYearAbsence.getValidTo().isBefore(java.time.LocalDate.now());
        if (expired && previousYear != null) previousYear.setRemainingDays(0);
        int previousRemaining = previousYear == null ? 0 : previousYear.getRemainingDays();

        return VacationBalanceDto.builder()
                .employeeId(employee.getUuid())
                .employeeName(employee.getFirstName() + " " + employee.getLastName())
                .employeeNumber(employee.getEmployeeNumber())
                .position(employeeInfo.getPosition())
                .previousYear(previousYear)
                .currentYear(currentYear)
                .totalAvailableDays(previousRemaining + currentYear.getRemainingDays())
                .build();
    }

    @Transactional
    public UUID updateMaxDays(UUID absenceUuid, int maxDays) {
        access.requireAdmin();
        return absenceService.updateMaxDays(absenceUuid, maxDays);
    }

    private AbsenceBalanceDto toAbsenceBalanceDto(Absence absence) {
        if (absence == null) {
            return null;
        }

        return AbsenceBalanceDto.builder()
                .absenceId(absence.getUuid())
                .year(absence.getYear())
                .maxDays(absence.getMaxDays())
                .manualOverride(absence.isManualOverride())
                .adjustmentReason(absence.getAdjustmentReason())
                .baseDays(absence.getBaseDays())
                .educationBonus(absence.getEducationBonus())
                .experienceBonus(absence.getExperienceBonus())
                .usedDays(absence.getUsedDays())
                .remainingDays(absenceService.calculateRemainingDays(absence.getMaxDays(), absence.getUsedDays()))
                .validFrom(absence.getValidFrom())
                .validTo(absence.getValidTo())
                .build();
    }
}
