package com.h4h.employeeportal.absence.core.model;

import com.h4h.employeeportal.absence.core.enumeration.AbsenceStatusEnum;
import com.h4h.employeeportal.employee.core.model.Employee;
import com.h4h.employeeportal.shared.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Builder
@Table(
        name = "abs_absence",
        uniqueConstraints = {
            @UniqueConstraint(
                    name = "uk_absence_employee_year",
                    columnNames = {"employee_uuid", "valid_from"})
        })
public class Absence extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID uuid;

    @Column(nullable = false)
    private Integer maxDays;

    @Column(nullable = false)
    private Integer usedDays;

    private boolean manualOverride;
    private String adjustmentReason;
    private Integer baseDays;
    private Integer educationBonus;
    private Integer experienceBonus;

    @Column(nullable = false)
    private AbsenceStatusEnum absenceStatus;

    @Column(nullable = false)
    private LocalDate validFrom;

    @Column(nullable = false)
    private LocalDate validTo;

    @Column(name = "employee_uuid", nullable = false)
    private UUID employeeUuid;

    @Transient
    public Integer getYear() {
        return validFrom != null ? validFrom.getYear() : null;
    }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    private Employee employee;
}
