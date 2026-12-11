package com.h4h.employeeportal.absence.core.service.request.creator;

import com.h4h.employeeportal.absence.core.enumeration.AbsenceRequestStatusEnum;
import com.h4h.employeeportal.absence.core.enumeration.AbsenceTypeEnum;
import com.h4h.employeeportal.absence.core.model.AbsenceRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CommonAbsenceRequestCreatorTest {

    private CommonAbsenceRequestCreator creator;
    private AbsenceRequest absenceRequest;

    @BeforeEach
    void setUp() {
        creator = new CommonAbsenceRequestCreator();

        absenceRequest = AbsenceRequest.builder()
                .uuid(UUID.randomUUID())
                .absenceUuid(UUID.randomUUID())
                .decisionNumber("SICL-2026/09-1000")
                .decisionDate(LocalDate.of(2026, 9, 17))
                .fromDate(LocalDate.of(2026, 9, 21))
                .toDate(LocalDate.of(2026, 9, 25))
                .type(AbsenceTypeEnum.SICK_LEAVE)
                .absenceRequestStatus(AbsenceRequestStatusEnum.PENDING)
                .build();
    }

    @Test
    void approveAbsenceRequest_shouldApproveRequestWithoutUsingVacationDays() {
        AbsenceRequest result = creator.approveAbsenceRequest(absenceRequest);

        assertAll(
                () -> assertSame(absenceRequest, result),
                () -> assertEquals(AbsenceRequestStatusEnum.APPROVED, result.getAbsenceRequestStatus()),
                () -> assertEquals(0, result.getDaysUsed()),
                () -> assertEquals(0, result.getDaysUsedFromPreviousYear()),
                () -> assertEquals(0, result.getDaysUsedFromCurrentYear()));
    }
}
