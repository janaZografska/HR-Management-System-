package com.h4h.employeeportal.portal;

import com.h4h.employeeportal.absence.core.service.AbsenceService;
import com.h4h.employeeportal.employee.core.enumeration.EmployeeStatusEnum;
import com.h4h.employeeportal.employee.core.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class AnnualPlanScheduler {
    private final EmployeeRepository employees;
    private final AbsenceService plans;

    @Scheduled(cron = "0 0 2 * * *")
    public void ensureAnnualPlans() {
        int year = LocalDate.now().getYear();
        employees.findAllByStatus(EmployeeStatusEnum.ACTIVE).forEach(e -> {
            plans.ensurePlan(e.getUuid(), year);
            if (LocalDate.now().getMonthValue() == 12) plans.ensurePlan(e.getUuid(), year + 1);
        });
    }
}
