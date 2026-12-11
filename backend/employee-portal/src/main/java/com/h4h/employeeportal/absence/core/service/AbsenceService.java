package com.h4h.employeeportal.absence.core.service;

import com.h4h.employeeportal.absence.core.enumeration.AbsenceStatusEnum;
import com.h4h.employeeportal.absence.core.model.Absence;
import com.h4h.employeeportal.absence.core.model.QAbsence;
import com.h4h.employeeportal.absence.core.repository.AbsenceRepository;
import com.h4h.employeeportal.absence.core.service.helper.AbsenceBonusDaysCalculator;
import com.h4h.employeeportal.absence.restapi.dto.VacationPlanDto;
import com.h4h.employeeportal.employee.core.enumeration.EmployeeStatusEnum;
import com.h4h.employeeportal.employee.core.model.EmployeeInfo;
import com.h4h.employeeportal.employee.core.model.QEmployee;
import com.h4h.employeeportal.employee.core.service.EmployeeInfoService;
import com.h4h.employeeportal.shared.exception.ResourceAlreadyExistsException;
import com.h4h.employeeportal.shared.exception.ResourceNotFoundException;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.Projections;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AbsenceService {

    private static final int BASE_MAX_DAYS = 20;
    private static final int VALID_FROM_MONTH = 1;
    private static final int VALID_FROM_DAY = 1;
    private static final int VALID_TO_MONTH = 6;
    private static final int VALID_TO_DAY = 30;

    private final AbsenceRepository absenceRepository;
    private final com.h4h.employeeportal.portal.PolicyService policy;
    private final com.h4h.employeeportal.portal.ActivityService activity;
    private final com.h4h.employeeportal.employee.core.repository.EmployeeRepository employees;
    private final EmployeeInfoService employeeInfoService;
    private final AbsenceBonusDaysCalculator absenceBonusDaysCalculator;
    private final JPAQueryFactory queryFactory;

    @Transactional
    public Absence createAbsence(UUID employeeUuid, Integer year) {
        LocalDate validFrom = LocalDate.of(year, VALID_FROM_MONTH, VALID_FROM_DAY);

        if (absenceRepository.existsByEmployeeUuidAndValidFrom(employeeUuid, validFrom)) {
            throw new ResourceAlreadyExistsException("absence.alreadyExists");
        }
        EmployeeInfo employeeInfo = employeeInfoService.getEmployeeInfoByEmployeeUuid(employeeUuid);

        // CRON implementation needs to be added

        int maxDays = policy.get().getBaseDays() + absenceBonusDaysCalculator.calculateBonusDays(employeeInfo, year);

        Absence absence = Absence.builder()
                .maxDays(maxDays)
                .usedDays(0)
                .absenceStatus(AbsenceStatusEnum.ACTIVE)
                .validFrom(validFrom)
                .validTo(policy.expiry(year + 1))
                .baseDays(policy.get().getBaseDays())
                .educationBonus(absenceBonusDaysCalculator.educationBonus(employeeInfo))
                .experienceBonus(absenceBonusDaysCalculator.experienceBonus(employeeInfo, year))
                .employeeUuid(employeeUuid)
                .build();

        return absenceRepository.save(absence);
    }

    @Transactional(readOnly = true)
    public List<Absence> getAllAbsences() {
        return absenceRepository.findAllByAbsenceStatus(AbsenceStatusEnum.ACTIVE);
    }

    @Transactional(readOnly = true)
    public Absence getActiveAbsenceById(UUID absenceUuid) {
        return absenceRepository
                .findByUuidAndAbsenceStatus(absenceUuid, AbsenceStatusEnum.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("absence.notFound"));
    }

    @Transactional(readOnly = true)
    public Absence getAbsenceById(UUID absenceUuid) {
        return absenceRepository
                .findById(absenceUuid)
                .orElseThrow(() -> new ResourceNotFoundException("absence.notFound"));
    }

    @Transactional
    public Absence updateAbsenceStatus(UUID absenceUuid, Absence updatedAbsence) {
        Absence existingAbsence = getAbsenceById(absenceUuid);

        existingAbsence.setAbsenceStatus(updatedAbsence.getAbsenceStatus());

        return absenceRepository.save(existingAbsence);
    }

    @Transactional
    public Absence updateUsedDays(UUID absenceUuid, int additionalDays) {
        Absence absence = getAbsenceByIdForUpdate(absenceUuid);

        validateUsedDaysUpdate(absence, additionalDays);

        int newUsedDays = absence.getUsedDays() + additionalDays;

        absence.setUsedDays(newUsedDays);

        return absenceRepository.save(absence);
    }

    private void validateUsedDaysUpdate(Absence absence, int additionalDays) {
        if (absence.getAbsenceStatus() != AbsenceStatusEnum.ACTIVE) {
            throw new IllegalStateException("absence.inactive");
        }

        if (additionalDays <= 0) {
            throw new IllegalArgumentException("absence.additionalDays.invalid");
        }

        int newUsedDays = absence.getUsedDays() + additionalDays;

        if (newUsedDays > absence.getMaxDays()) {
            throw new IllegalArgumentException("absence.insufficientDays");
        }
    }

    @Transactional
    public UUID deleteAbsence(UUID absenceUuid) {
        Absence absence = getAbsenceById(absenceUuid);

        if (absence.getAbsenceStatus() == AbsenceStatusEnum.INACTIVE) {
            throw new IllegalStateException("absence.alreadyInactive");
        }

        absence.setAbsenceStatus(AbsenceStatusEnum.INACTIVE);

        absenceRepository.save(absence);

        return absenceUuid;
    }

    @Transactional(readOnly = true)
    public Page<VacationPlanDto> searchVacationPlans(Predicate predicate, Integer year, Pageable pageable) {

        QAbsence absence = QAbsence.absence;
        QEmployee employee = QEmployee.employee;

        Predicate[] conditions = {
            predicate,
            hasYear(year),
            absence.absenceStatus.eq(AbsenceStatusEnum.ACTIVE),
            employee.status.eq(EmployeeStatusEnum.ACTIVE)
        };

        List<VacationPlanDto> results = queryFactory
                .select(Projections.bean(
                        VacationPlanDto.class,
                        absence.uuid.as("absenceId"),
                        employee.uuid.as("employeeId"),
                        employee.firstName.concat(" ").concat(employee.lastName).as("employeeName"),
                        employee.employeeNumber.as("employeeNumber"),
                        absence.validFrom.year().as("year"),
                        absence.maxDays.as("maxDays"),
                        absence.manualOverride.as("manualOverride"),
                        absence.adjustmentReason.as("adjustmentReason"),
                        absence.baseDays.as("baseDays"),
                        absence.educationBonus.as("educationBonus"),
                        absence.experienceBonus.as("experienceBonus"),
                        absence.usedDays.as("usedDays"),
                        absence.validFrom.as("validFrom"),
                        absence.validTo.as("validTo"),
                        absence.absenceStatus.as("absenceStatus")))
                .from(absence)
                .innerJoin(absence.employee, employee)
                .where(conditions)
                .orderBy(employee.employeeNumber.asc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        results.forEach(
                result -> result.setRemainingDays(calculateRemainingDays(result.getMaxDays(), result.getUsedDays())));

        Long total = queryFactory
                .select(absence.count())
                .from(absence)
                .innerJoin(absence.employee, employee)
                .where(conditions)
                .fetchOne();

        return new PageImpl<>(results, pageable, total != null ? total : 0L);
    }

    @Transactional(readOnly = true)
    public Absence getAbsenceByEmployeeAndYear(UUID employeeUuid, Integer year) {
        LocalDate validFrom = LocalDate.of(year, VALID_FROM_MONTH, VALID_FROM_DAY);
        return absenceRepository
                .findByEmployeeUuidAndValidFrom(employeeUuid, validFrom)
                .orElseThrow(() -> new ResourceNotFoundException("absence.notFound"));
    }

    @Transactional
    public void reverseUsedDays(UUID absenceUuid, int days) {
        Absence absence = getAbsenceByIdForUpdate(absenceUuid);

        if (days <= 0) {
            throw new IllegalArgumentException("absence.days.invalid");
        }

        if (days > absence.getUsedDays()) {
            throw new IllegalStateException("absence.reverseDays.exceedsUsedDays");
        }

        int newUsedDays = absence.getUsedDays() - days;

        absence.setUsedDays(newUsedDays);
        absenceRepository.save(absence);
    }

    @Transactional
    public Absence getAbsenceByIdForUpdate(UUID absenceUuid) {
        return absenceRepository
                .findByUuidForUpdate(absenceUuid)
                .orElseThrow(() -> new ResourceNotFoundException("absence.notFound"));
    }

    @Transactional
    public Optional<Absence> findAbsenceByEmployeeAndYearForUpdate(UUID employeeUuid, Integer year) {
        LocalDate validFrom = LocalDate.of(year, VALID_FROM_MONTH, VALID_FROM_DAY);
        return absenceRepository.findByEmployeeUuidAndValidFromForUpdate(employeeUuid, validFrom);
    }

    @Transactional(readOnly = true)
    public Absence getActiveAbsenceByEmployeeAndYear(UUID employeeUuid, Integer year) {
        LocalDate validFrom = LocalDate.of(year, VALID_FROM_MONTH, VALID_FROM_DAY);

        return absenceRepository
                .findByEmployeeUuidAndValidFrom(employeeUuid, validFrom)
                .filter(absence -> absence.getAbsenceStatus() == AbsenceStatusEnum.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("absence.notFound"));
    }

    @Transactional(readOnly = true)
    public Optional<Absence> findActiveAbsenceByEmployeeAndYear(UUID employeeUuid, Integer year) {
        LocalDate validFrom = LocalDate.of(year, VALID_FROM_MONTH, VALID_FROM_DAY);

        return absenceRepository
                .findByEmployeeUuidAndValidFrom(employeeUuid, validFrom)
                .filter(absence -> absence.getAbsenceStatus() == AbsenceStatusEnum.ACTIVE);
    }

    @Transactional
    public UUID updateMaxDays(UUID absenceUuid, int maxDays) {

        if (maxDays < 0) {
            throw new IllegalArgumentException("absence.maxDays.invalid");
        }

        Absence existingAbsence = getAbsenceByIdForUpdate(absenceUuid);

        existingAbsence.setMaxDays(maxDays);
        existingAbsence.setManualOverride(true);
        activity.record(
                "ENTITLEMENT_OVERRIDDEN",
                existingAbsence.getEmployeeUuid(),
                "Year " + existingAbsence.getYear() + ", total days " + maxDays);

        return absenceUuid;
    }

    @Transactional
    public Absence ensurePlan(UUID employeeUuid, int year) {
        employees.lockById(employeeUuid).orElseThrow(() -> new ResourceNotFoundException("employee.notFound"));
        return absenceRepository
                .findByEmployeeUuidAndValidFrom(employeeUuid, LocalDate.of(year, 1, 1))
                .orElseGet(() -> createAbsence(employeeUuid, year));
    }

    @Transactional
    public Absence useCalculatedAllowance(UUID id) {
        Absence plan=getAbsenceByIdForUpdate(id);
        EmployeeInfo info=employeeInfoService.getEmployeeInfoByEmployeeUuid(plan.getEmployeeUuid());
        plan.setBaseDays(policy.get().getBaseDays());
        plan.setEducationBonus(absenceBonusDaysCalculator.educationBonus(info));
        plan.setExperienceBonus(absenceBonusDaysCalculator.experienceBonus(info,plan.getYear()));
        plan.setMaxDays(plan.getBaseDays()+plan.getEducationBonus()+plan.getExperienceBonus());
        plan.setManualOverride(false);plan.setAdjustmentReason(null);
        activity.record("ENTITLEMENT_CALCULATION_RESTORED",plan.getEmployeeUuid(),"Year "+plan.getYear()+", total "+plan.getMaxDays());
        return plan;
    }

    private BooleanExpression hasYear(Integer year) {
        if (year == null) {
            return null;
        }
        return QAbsence.absence.validFrom.year().eq(year);
    }

    public int calculateRemainingDays(int maxDays, int usedDays) {
        return Math.max(maxDays - usedDays, 0);
    }
}
