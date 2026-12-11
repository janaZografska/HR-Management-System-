package com.h4h.employeeportal.absence.core.service.helper;

import com.h4h.employeeportal.employee.core.enumeration.EmployeeDegreeEnum;
import com.h4h.employeeportal.employee.core.model.EmployeeInfo;
import com.h4h.employeeportal.portal.PolicyService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.*;
import java.time.temporal.ChronoUnit;

@Component
@RequiredArgsConstructor
public class AbsenceBonusDaysCalculator {
    private final PolicyService policy;

    public int calculateBonusDays(EmployeeInfo info, Integer year) {
        return educationBonus(info) + experienceBonus(info, year);
    }

    public int educationBonus(EmployeeInfo info) {
        if (info.getBachelorCompleted() == null && info.getMasterCompleted() == null && info.getPhdCompleted() == null)
            return info.getDegree() == null ? 0 : info.getDegree().getId();
        return (Boolean.TRUE.equals(info.getBachelorCompleted()) ? 1 : 0)
                + (Boolean.TRUE.equals(info.getMasterCompleted()) ? 1 : 0)
                + (Boolean.TRUE.equals(info.getPhdCompleted()) ? 1 : 0);
    }

    public int experienceBonus(EmployeeInfo info, int year) {
        if (info.getStartDate() == null) throw new IllegalStateException("employee.startDate.required");
        LocalDate date = LocalDate.of(year, 1, 1);
        long months = info.getStartDate().isAfter(date) ? 0 : ChronoUnit.MONTHS.between(info.getStartDate(), date);
        Period prior = info.getPriorExperience();
        if (prior != null) months += Math.max(0, prior.getYears() * 12L + prior.getMonths());
        return (int) (months / (policy.get().getExperienceYears() * 12L));
    }

    public void normalize(EmployeeInfo info) {
        if (info.getBachelorCompleted() == null
                && info.getMasterCompleted() == null
                && info.getPhdCompleted() == null) {
            int d = info.getDegree() == null ? 0 : info.getDegree().getId();
            info.setBachelorCompleted(d >= 1);
            info.setMasterCompleted(d >= 2);
            info.setPhdCompleted(d >= 3);
        }
        info.setBachelorCompleted(Boolean.TRUE.equals(info.getBachelorCompleted()));
        info.setMasterCompleted(Boolean.TRUE.equals(info.getMasterCompleted()));
        info.setPhdCompleted(Boolean.TRUE.equals(info.getPhdCompleted()));
        info.setDegree(
                info.getPhdCompleted()
                        ? EmployeeDegreeEnum.PHD
                        : info.getMasterCompleted()
                                ? EmployeeDegreeEnum.MASTERS
                                : info.getBachelorCompleted() ? EmployeeDegreeEnum.BACHELORS : EmployeeDegreeEnum.NONE);
    }
}
