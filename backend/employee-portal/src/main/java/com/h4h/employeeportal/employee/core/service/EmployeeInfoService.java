package com.h4h.employeeportal.employee.core.service;

import com.h4h.employeeportal.employee.core.enumeration.EmployeeInfoStatusEnum;
import com.h4h.employeeportal.employee.core.model.EmployeeInfo;
import com.h4h.employeeportal.employee.core.model.QEmployeeInfo;
import com.h4h.employeeportal.employee.core.repository.EmployeeInfoRepository;
import com.h4h.employeeportal.shared.exception.ResourceNotFoundException;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmployeeInfoService {

    private final EmployeeInfoRepository employeeInfoRepository;
    private final com.h4h.employeeportal.employee.core.repository.EmployeeRepository employees;
    private final com.h4h.employeeportal.absence.core.service.helper.AbsenceBonusDaysCalculator calculator;
    private final com.h4h.employeeportal.absence.core.repository.AbsenceRepository absences;
    private final com.h4h.employeeportal.portal.PolicyService policy;
    private final com.h4h.employeeportal.portal.ActivityService activity;
    private final JPAQueryFactory queryFactory;

    @Transactional
    public EmployeeInfo createEmployeeInfo(EmployeeInfo employeeInfo) {

        calculator.normalize(employeeInfo);
        return employeeInfoRepository.save(employeeInfo);
    }

    @Transactional(readOnly = true)
    public EmployeeInfo getEmployeeInfoById(UUID infoUuid) {

        return employeeInfoRepository
                .findById(infoUuid)
                .orElseThrow(() -> new ResourceNotFoundException("employee.info.notFound"));
    }

    @Transactional(readOnly = true)
    public List<EmployeeInfo> getAllEmployeeInfo() {
        return employeeInfoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public EmployeeInfo getEmployeeInfoByEmployeeUuid(UUID employeeUuid) {
        return employeeInfoRepository
                .findEmployeeInfoByEmployeeUuid(employeeUuid)
                .orElseThrow(() -> new ResourceNotFoundException("employee.info.notFound"));
    }

    @Transactional
    public EmployeeInfo updateEmployeeInfo(UUID infoUuid, EmployeeInfo employeeInfo) {
        EmployeeInfo existinfEmployeeInfo = getEmployeeInfoById(infoUuid);
        employees.lockById(existinfEmployeeInfo.getEmployeeUuid()).orElseThrow();
        calculator.normalize(employeeInfo);
        BeanUtils.copyProperties(
                employeeInfo, existinfEmployeeInfo, "uuid", "employeeUuid", "infoStatus", "createdOn", "createdBy");
        absences.findByEmployeeUuidAndValidFrom(
                        existinfEmployeeInfo.getEmployeeUuid(),
                        java.time.LocalDate.of(java.time.LocalDate.now().getYear(), 1, 1))
                .ifPresent(plan -> {
                    if (!plan.isManualOverride()) {
                        plan.setBaseDays(policy.get().getBaseDays());
                        plan.setEducationBonus(calculator.educationBonus(existinfEmployeeInfo));
                        plan.setExperienceBonus(calculator.experienceBonus(existinfEmployeeInfo, plan.getYear()));
                        plan.setMaxDays(plan.getBaseDays() + plan.getEducationBonus() + plan.getExperienceBonus());
                        absences.save(plan);
                    }
                });
        activity.record(
                "EMPLOYEE_EDUCATION_UPDATED",
                existinfEmployeeInfo.getEmployeeUuid(),
                "Completed levels: bachelor=" + existinfEmployeeInfo.getBachelorCompleted() + ", master="
                        + existinfEmployeeInfo.getMasterCompleted() + ", PhD="
                        + existinfEmployeeInfo.getPhdCompleted());
        return employeeInfoRepository.save(existinfEmployeeInfo);
    }

    @Transactional
    public UUID deleteEmployeeInfoById(UUID infoUuid) {
        QEmployeeInfo employeeInfo = QEmployeeInfo.employeeInfo;

        long rowsUpdated = queryFactory
                .update(employeeInfo)
                .where(employeeInfo.uuid.eq(infoUuid))
                .set(employeeInfo.infoStatus, EmployeeInfoStatusEnum.INACTIVE)
                .execute();

        if (rowsUpdated == 0) {
            throw new ResourceNotFoundException("employee.info.notFound");
        }

        return infoUuid;
    }
}
