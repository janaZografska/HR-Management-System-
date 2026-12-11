package com.h4h.employeeportal.portal;

import com.h4h.employeeportal.absence.core.enumeration.AbsenceTypeEnum;
import com.h4h.employeeportal.absence.core.repository.AbsenceRequestRepository;
import com.h4h.employeeportal.employee.core.enumeration.EmployeeStatusEnum;
import com.h4h.employeeportal.employee.core.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/portal/reports")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReportController {
    private final AccessService access;
    private final EmployeeRepository employees;
    private final AbsenceRequestRepository requests;

    @GetMapping
    public Object report(@RequestParam int year) {
        access.requireHr();
        if (year < 2000 || year > 2100) throw new IllegalArgumentException("Invalid year.");
        var all = employees.findAll();
        var rows = requests.findAllByType(AbsenceTypeEnum.VACATION).stream()
                .filter(r -> r.getFromDate().getYear() <= year && r.getToDate().getYear() >= year)
                .map(r -> {
                    var v = new LinkedHashMap<String, Object>();
                    v.put(
                            "employeeName",
                            employees
                                    .findById(r.getEmployeeUuid())
                                    .map(e -> e.getFirstName() + " " + e.getLastName())
                                    .orElse("Employee"));
                    v.put("reference", r.getDecisionNumber());
                    v.put("fromDate", r.getFromDate());
                    v.put("toDate", r.getToDate());
                    v.put(
                            "days",
                            Objects.requireNonNullElse(r.getDaysUsedFromPreviousYear(), 0)
                                    + Objects.requireNonNullElse(r.getDaysUsedFromCurrentYear(), 0));
                    v.put(
                            "status",
                            r.isRevisionPending()
                                    ? "EDIT_PENDING"
                                    : r.getAbsenceRequestStatus().name());
                    return v;
                })
                .toList();
        return Map.of(
                "totalEmployees",
                all.size(),
                "activeEmployees",
                all.stream()
                        .filter(e -> e.getStatus() == EmployeeStatusEnum.ACTIVE)
                        .count(),
                "requests",
                rows,
                "year",
                year);
    }
}
