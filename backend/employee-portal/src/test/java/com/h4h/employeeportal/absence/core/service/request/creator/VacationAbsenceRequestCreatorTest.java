package com.h4h.employeeportal.absence.core.service.request.creator;

import com.h4h.employeeportal.absence.core.enumeration.AbsenceRequestStatusEnum;
import com.h4h.employeeportal.absence.core.enumeration.AbsenceStatusEnum;
import com.h4h.employeeportal.absence.core.enumeration.AbsenceTypeEnum;
import com.h4h.employeeportal.absence.core.model.Absence;
import com.h4h.employeeportal.absence.core.model.AbsenceRequest;
import com.h4h.employeeportal.absence.core.service.AbsenceService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VacationAbsenceRequestCreatorTest {

    @Mock
    private AbsenceService absenceService;

    @InjectMocks
    private VacationAbsenceRequestCreator creator;

    private UUID currentAbsenceUuid;
    private UUID previousAbsenceUuid;
    private UUID employeeUuid;
    private Absence currentAbsence;
    private Absence previousAbsence;

    @BeforeEach
    void setUp() {
        currentAbsenceUuid = UUID.randomUUID();
        previousAbsenceUuid = UUID.randomUUID();
        employeeUuid = UUID.randomUUID();

        currentAbsence = createAbsence(
                currentAbsenceUuid,
                employeeUuid,
                25,
                5,
                AbsenceStatusEnum.ACTIVE,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 6, 30));

        previousAbsence = createAbsence(
                previousAbsenceUuid,
                employeeUuid,
                22,
                10,
                AbsenceStatusEnum.ACTIVE,
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2026, 6, 30));
    }

    private Absence createAbsence(
            UUID uuid,
            UUID employeeUuid,
            Integer maxDays,
            Integer usedDays,
            AbsenceStatusEnum status,
            LocalDate validFrom,
            LocalDate validTo) {
        return Absence.builder()
                .uuid(uuid)
                .employeeUuid(employeeUuid)
                .maxDays(maxDays)
                .usedDays(usedDays)
                .absenceStatus(status)
                .validFrom(validFrom)
                .validTo(validTo)
                .build();
    }

    private AbsenceRequest createRequest(LocalDate fromDate, LocalDate toDate) {
        return AbsenceRequest.builder()
                .uuid(UUID.randomUUID())
                .absenceUuid(currentAbsenceUuid)
                .decisionDate(LocalDate.of(2026, 9, 17))
                .fromDate(fromDate)
                .toDate(toDate)
                .type(AbsenceTypeEnum.VACATION)
                .absenceRequestStatus(AbsenceRequestStatusEnum.PENDING)
                .build();
    }

    @Test
    void approveAbsenceRequest_shouldUseOnlyCurrentYearDays() {
        AbsenceRequest request = createRequest(LocalDate.of(2026, 9, 21), LocalDate.of(2026, 9, 25));

        when(absenceService.getAbsenceByIdForUpdate(currentAbsenceUuid)).thenReturn(currentAbsence);

        when(absenceService.findAbsenceByEmployeeAndYearForUpdate(employeeUuid, 2025))
                .thenReturn(Optional.empty());

        AbsenceRequest result = creator.approveAbsenceRequest(request);

        assertAll(
                () -> assertSame(request, result),
                () -> assertEquals(5, result.getDaysUsed()),
                () -> assertEquals(0, result.getDaysUsedFromPreviousYear()),
                () -> assertEquals(5, result.getDaysUsedFromCurrentYear()),
                () -> assertEquals(AbsenceRequestStatusEnum.APPROVED, result.getAbsenceRequestStatus()));

        verify(absenceService).updateUsedDays(currentAbsenceUuid, 5);
        verify(absenceService, never()).updateUsedDays(eq(previousAbsenceUuid), anyInt());
    }

    @Test
    void approveAbsenceRequest_shouldSplitDaysBetweenPreviousAndCurrentYear() {
        AbsenceRequest request = createRequest(LocalDate.of(2026, 6, 25), LocalDate.of(2026, 7, 3));

        when(absenceService.getAbsenceByIdForUpdate(currentAbsenceUuid)).thenReturn(currentAbsence);

        when(absenceService.findAbsenceByEmployeeAndYearForUpdate(employeeUuid, 2025))
                .thenReturn(Optional.of(previousAbsence));

        AbsenceRequest result = creator.approveAbsenceRequest(request);

        assertAll(
                () -> assertEquals(7, result.getDaysUsed()),
                () -> assertEquals(4, result.getDaysUsedFromPreviousYear()),
                () -> assertEquals(3, result.getDaysUsedFromCurrentYear()),
                () -> assertEquals(AbsenceRequestStatusEnum.APPROVED, result.getAbsenceRequestStatus()));

        verify(absenceService).updateUsedDays(previousAbsenceUuid, 4);
        verify(absenceService).updateUsedDays(currentAbsenceUuid, 3);
    }

    @Test
    void approveAbsenceRequest_shouldUseAvailablePreviousYearDays() {
        previousAbsence.setMaxDays(12);
        previousAbsence.setUsedDays(10);

        AbsenceRequest request = createRequest(LocalDate.of(2026, 6, 25), LocalDate.of(2026, 7, 3));

        when(absenceService.getAbsenceByIdForUpdate(currentAbsenceUuid)).thenReturn(currentAbsence);

        when(absenceService.findAbsenceByEmployeeAndYearForUpdate(employeeUuid, 2025))
                .thenReturn(Optional.of(previousAbsence));

        AbsenceRequest result = creator.approveAbsenceRequest(request);

        assertAll(
                () -> assertEquals(7, result.getDaysUsed()),
                () -> assertEquals(2, result.getDaysUsedFromPreviousYear()),
                () -> assertEquals(5, result.getDaysUsedFromCurrentYear()));

        verify(absenceService).updateUsedDays(previousAbsenceUuid, 2);
        verify(absenceService).updateUsedDays(currentAbsenceUuid, 5);
    }

    @Test
    void approveAbsenceRequest_shouldIgnoreInactivePreviousAbsence() {
        previousAbsence.setAbsenceStatus(AbsenceStatusEnum.INACTIVE);

        AbsenceRequest request = createRequest(LocalDate.of(2026, 6, 25), LocalDate.of(2026, 7, 3));

        when(absenceService.getAbsenceByIdForUpdate(currentAbsenceUuid)).thenReturn(currentAbsence);

        when(absenceService.findAbsenceByEmployeeAndYearForUpdate(employeeUuid, 2025))
                .thenReturn(Optional.of(previousAbsence));

        AbsenceRequest result = creator.approveAbsenceRequest(request);

        assertAll(
                () -> assertEquals(7, result.getDaysUsed()),
                () -> assertEquals(0, result.getDaysUsedFromPreviousYear()),
                () -> assertEquals(7, result.getDaysUsedFromCurrentYear()));

        verify(absenceService, never()).updateUsedDays(eq(previousAbsenceUuid), anyInt());
        verify(absenceService).updateUsedDays(currentAbsenceUuid, 7);
    }

    @Test
    void approveAbsenceRequest_shouldExcludeWeekends() {
        AbsenceRequest request = createRequest(LocalDate.of(2026, 9, 18), LocalDate.of(2026, 9, 21));

        when(absenceService.getAbsenceByIdForUpdate(currentAbsenceUuid)).thenReturn(currentAbsence);

        when(absenceService.findAbsenceByEmployeeAndYearForUpdate(employeeUuid, 2025))
                .thenReturn(Optional.empty());

        AbsenceRequest result = creator.approveAbsenceRequest(request);

        assertAll(
                () -> assertEquals(2, result.getDaysUsed()),
                () -> assertEquals(0, result.getDaysUsedFromPreviousYear()),
                () -> assertEquals(2, result.getDaysUsedFromCurrentYear()));

        verify(absenceService).updateUsedDays(currentAbsenceUuid, 2);
    }

    @Test
    void approveAbsenceRequest_shouldThrowWhenDatesAreMissing() {
        AbsenceRequest request = createRequest(null, LocalDate.of(2026, 9, 25));

        when(absenceService.getAbsenceByIdForUpdate(currentAbsenceUuid)).thenReturn(currentAbsence);

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> creator.approveAbsenceRequest(request));

        assertEquals("absenceRequest.dates.required", exception.getMessage());

        verify(absenceService).getAbsenceByIdForUpdate(currentAbsenceUuid);

        verifyNoMoreInteractions(absenceService);
    }

    @Test
    void approveAbsenceRequest_shouldThrowWhenDateRangeIsInvalid() {
        AbsenceRequest request = createRequest(LocalDate.of(2026, 9, 30), LocalDate.of(2026, 9, 20));

        when(absenceService.getAbsenceByIdForUpdate(currentAbsenceUuid)).thenReturn(currentAbsence);

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> creator.approveAbsenceRequest(request));

        assertEquals("absenceRequest.dates.invalidRange", exception.getMessage());

        verify(absenceService).getAbsenceByIdForUpdate(currentAbsenceUuid);

        verifyNoMoreInteractions(absenceService);
    }

    @Test
    void approveAbsenceRequest_shouldThrowWhenFromDateIsBeforeValidity() {
        AbsenceRequest request = createRequest(LocalDate.of(2025, 12, 31), LocalDate.of(2026, 1, 5));

        when(absenceService.getAbsenceByIdForUpdate(currentAbsenceUuid)).thenReturn(currentAbsence);

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> creator.approveAbsenceRequest(request));

        assertEquals("absenceRequest.fromDate.beforeValidity", exception.getMessage());

        verify(absenceService, never()).updateUsedDays(any(), anyInt());
    }

    @Test
    void approveAbsenceRequest_shouldThrowWhenToDateIsAfterValidity() {
        AbsenceRequest request = createRequest(LocalDate.of(2027, 6, 28), LocalDate.of(2027, 7, 2));

        when(absenceService.getAbsenceByIdForUpdate(currentAbsenceUuid)).thenReturn(currentAbsence);

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> creator.approveAbsenceRequest(request));

        assertEquals("absenceRequest.toDate.afterValidity", exception.getMessage());

        verify(absenceService, never()).updateUsedDays(any(), anyInt());
    }

    @Test
    void approveAbsenceRequest_shouldThrowWhenPeriodContainsOnlyWeekend() {
        AbsenceRequest request = createRequest(LocalDate.of(2026, 9, 19), LocalDate.of(2026, 9, 20));

        when(absenceService.getAbsenceByIdForUpdate(currentAbsenceUuid)).thenReturn(currentAbsence);

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> creator.approveAbsenceRequest(request));

        assertEquals("absenceRequest.workingDays.required", exception.getMessage());

        verify(absenceService, never()).findAbsenceByEmployeeAndYearForUpdate(any(), anyInt());
        verify(absenceService, never()).updateUsedDays(any(), anyInt());
    }

    @Test
    void approveAbsenceRequest_shouldThrowWhenCurrentYearHasInsufficientDays() {
        currentAbsence.setMaxDays(8);
        currentAbsence.setUsedDays(5);

        AbsenceRequest request = createRequest(LocalDate.of(2026, 9, 21), LocalDate.of(2026, 9, 25));

        when(absenceService.getAbsenceByIdForUpdate(currentAbsenceUuid)).thenReturn(currentAbsence);

        when(absenceService.findAbsenceByEmployeeAndYearForUpdate(employeeUuid, 2025))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> creator.approveAbsenceRequest(request));

        assertEquals("absence.insufficientDays", exception.getMessage());

        verify(absenceService, never()).updateUsedDays(any(), anyInt());
    }
}
