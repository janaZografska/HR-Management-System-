package com.h4h.employeeportal.absence.core.model;

import com.h4h.employeeportal.absence.core.enumeration.AbsenceRequestStatusEnum;
import com.h4h.employeeportal.absence.core.enumeration.AbsenceTypeEnum;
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
@Table(name = "abs_absence_request")
public class AbsenceRequest extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID uuid;

    @Column(nullable = false, unique = true)
    private String decisionNumber;

    @Column(nullable = false)
    private LocalDate decisionDate;

    @Column(nullable = false)
    private LocalDate fromDate;

    @Column
    private LocalDate toDate;

    @Transient
    private Integer daysUsed;

    @Column(nullable = false)
    private AbsenceTypeEnum type;

    @Column(nullable = false)
    private AbsenceRequestStatusEnum absenceRequestStatus;

    private Integer daysUsedFromPreviousYear;

    private Integer daysUsedFromCurrentYear;

    @Column(name = "absence_uuid")
    private UUID absenceUuid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "absence_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    private Absence absence;

    @Column(name = "employee_uuid", nullable = false)
    private UUID employeeUuid;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employee_uuid", referencedColumnName = "uuid", insertable = false, updatable = false)
    private Employee employee;

    @Column
    private String note;

    private boolean revisionPending;
    private LocalDate proposedFromDate;
    private LocalDate proposedToDate;
    private String decisionComment;

    @ElementCollection
    @CollectionTable(name = "abs_request_allocation", joinColumns = @JoinColumn(name = "request_uuid"))
    @MapKeyColumn(name = "absence_uuid")
    @Column(name = "days")
    @Builder.Default
    private java.util.Map<UUID, Integer> allocations = new java.util.HashMap<>();
}
