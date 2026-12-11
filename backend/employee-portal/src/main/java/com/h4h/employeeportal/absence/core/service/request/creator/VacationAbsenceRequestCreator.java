package com.h4h.employeeportal.absence.core.service.request.creator;

import com.h4h.employeeportal.absence.core.enumeration.*;
import com.h4h.employeeportal.absence.core.model.*;
import com.h4h.employeeportal.absence.core.service.AbsenceService;
import com.h4h.employeeportal.absence.core.service.request.AbsenceRequestCreator;
import com.h4h.employeeportal.portal.WorkingDayService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Component
@RequiredArgsConstructor
public class VacationAbsenceRequestCreator implements AbsenceRequestCreator {
    private final AbsenceService absenceService;
    private final WorkingDayService workingDays;

    @Override
    @Transactional
    public AbsenceRequest approveAbsenceRequest(AbsenceRequest request) {
        var days = workingDays.dates(request.getFromDate(), request.getToDate());
        if (days.isEmpty()) throw new IllegalArgumentException("Select at least one working day.");
        var plans = new HashMap<Integer, Absence>();
        for (int year = request.getFromDate().getYear();
                year <= request.getToDate().getYear();
                year++) {
            var plan = absenceService.ensurePlan(request.getEmployeeUuid(), year);
            if (plan.getAbsenceStatus() != AbsenceStatusEnum.ACTIVE)
                throw new IllegalStateException("Vacation plan is inactive.");
            plans.put(year, absenceService.getAbsenceByIdForUpdate(plan.getUuid()));
            absenceService
                    .findAbsenceByEmployeeAndYearForUpdate(request.getEmployeeUuid(), year - 1)
                    .ifPresent(p -> plans.putIfAbsent(p.getYear(), p));
        }
        var allocations = new HashMap<UUID, Integer>();
        for (LocalDate date : days) {
            Absence current = plans.get(date.getYear()), previous = plans.get(date.getYear() - 1);
            Absence selected = current;
            if (previous != null
                    && previous.getAbsenceStatus() == AbsenceStatusEnum.ACTIVE
                    && !date.isAfter(previous.getValidTo())
                    && available(previous, allocations) > 0) selected = previous;
            if (available(selected, allocations) <= 0)
                throw new IllegalArgumentException("Insufficient vacation days for " + date.getYear() + ".");
            allocations.merge(selected.getUuid(), 1, Integer::sum);
        }
        allocations.forEach(absenceService::updateUsedDays);
        request.getAllocations().clear();
        request.getAllocations().putAll(allocations);
        int firstYear = request.getFromDate().getYear();
        request.setDaysUsed(days.size());
        request.setDaysUsedFromPreviousYear(
                plans.containsKey(firstYear - 1)
                        ? allocations.getOrDefault(plans.get(firstYear - 1).getUuid(), 0)
                        : 0);
        request.setDaysUsedFromCurrentYear(days.size() - request.getDaysUsedFromPreviousYear());
        request.setAbsenceRequestStatus(AbsenceRequestStatusEnum.APPROVED);
        return request;
    }

    private int available(Absence plan, Map<UUID, Integer> allocations) {
        return Math.max(0, plan.getMaxDays() - plan.getUsedDays() - allocations.getOrDefault(plan.getUuid(), 0));
    }
}
