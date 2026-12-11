package com.h4h.employeeportal.absence.restapi.mapper;

import com.h4h.employeeportal.absence.core.enumeration.AbsenceRequestStatusEnum;
import com.h4h.employeeportal.absence.core.enumeration.AbsenceTypeEnum;
import com.h4h.employeeportal.absence.core.model.AbsenceRequest;
import com.h4h.employeeportal.absence.restapi.dto.AbsenceRequestDto;
import com.h4h.employeeportal.absence.restapi.dto.create.CreateAbsenceRequestDto;
import com.h4h.employeeportal.absence.restapi.dto.update.UpdateAbsenceRequestDto;
import com.h4h.employeeportal.shared.dto.DeleteDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AbsenceRequestMapperTest {

    private AbsenceRequestMapper mapper;
    private UUID requestUuid;
    private UUID absenceUuid;
    private UUID employeeUuid;
    private AbsenceRequest absenceRequest;

    @BeforeEach
    void setUp() {
        mapper = new AbsenceRequestMapperImpl();

        requestUuid = UUID.randomUUID();
        absenceUuid = UUID.randomUUID();
        employeeUuid = UUID.randomUUID();

        absenceRequest = createAbsenceRequest(
                requestUuid,
                "VAC-2026/09-1000",
                LocalDate.of(2026, 9, 17),
                LocalDate.of(2026, 9, 21),
                LocalDate.of(2026, 9, 25),
                AbsenceTypeEnum.VACATION,
                AbsenceRequestStatusEnum.APPROVED,
                2,
                3,
                absenceUuid,
                employeeUuid,
                null);
    }

    private AbsenceRequest createAbsenceRequest(
            UUID uuid,
            String decisionNumber,
            LocalDate decisionDate,
            LocalDate fromDate,
            LocalDate toDate,
            AbsenceTypeEnum type,
            AbsenceRequestStatusEnum status,
            Integer previousYearDays,
            Integer currentYearDays,
            UUID absenceUuid,
            UUID employeeUuid,
            String note) {

        return AbsenceRequest.builder()
                .uuid(uuid)
                .decisionNumber(decisionNumber)
                .decisionDate(decisionDate)
                .fromDate(fromDate)
                .toDate(toDate)
                .type(type)
                .absenceRequestStatus(status)
                .daysUsedFromPreviousYear(previousYearDays)
                .daysUsedFromCurrentYear(currentYearDays)
                .absenceUuid(absenceUuid)
                .employeeUuid(employeeUuid)
                .note(note)
                .build();
    }

    @Test
    void toDto_shouldMapAllVacationFields() {
        AbsenceRequestDto result = mapper.toDto(absenceRequest);

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(requestUuid, result.getId()),
                () -> assertEquals("VAC-2026/09-1000", result.getDecisionNumber()),
                () -> assertEquals(LocalDate.of(2026, 9, 17), result.getDecisionDate()),
                () -> assertEquals(LocalDate.of(2026, 9, 21), result.getFromDate()),
                () -> assertEquals(LocalDate.of(2026, 9, 25), result.getToDate()),
                () -> assertEquals(5, result.getDaysUsed()),
                () -> assertEquals(AbsenceTypeEnum.VACATION, result.getType()),
                () -> assertEquals(AbsenceRequestStatusEnum.APPROVED, result.getAbsenceRequestStatus()),
                () -> assertEquals(2, result.getDaysUsedFromPreviousYear()),
                () -> assertEquals(3, result.getDaysUsedFromCurrentYear()),
                () -> assertEquals(absenceUuid, result.getAbsenceId()),
                () -> assertEquals(employeeUuid, result.getEmployeeId()),
                () -> assertNull(result.getNote()));
    }

    @Test
    void toDto_shouldMapGeneralAbsenceFields() {
        AbsenceRequest generalRequest = createAbsenceRequest(
                requestUuid,
                "MEDL-2026/09-1001",
                LocalDate.of(2026, 9, 28),
                LocalDate.of(2026, 9, 24),
                null,
                AbsenceTypeEnum.MEDICAL_LEAVE,
                AbsenceRequestStatusEnum.APPROVED,
                0,
                0,
                null,
                employeeUuid,
                "Additional medical recovery time.");

        AbsenceRequestDto result = mapper.toDto(generalRequest);

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(requestUuid, result.getId()),
                () -> assertEquals("MEDL-2026/09-1001", result.getDecisionNumber()),
                () -> assertEquals(AbsenceTypeEnum.MEDICAL_LEAVE, result.getType()),
                () -> assertEquals(AbsenceRequestStatusEnum.APPROVED, result.getAbsenceRequestStatus()),
                () -> assertEquals(employeeUuid, result.getEmployeeId()),
                () -> assertNull(result.getAbsenceId()),
                () -> assertNull(result.getToDate()),
                () -> assertEquals(0, result.getDaysUsed()),
                () -> assertEquals(
                        "Additional medical recovery time.",
                        result.getNote()));
    }

    @Test
    void toDto_shouldCalculateZeroDaysWhenDaysAreNull() {
        absenceRequest.setDaysUsedFromPreviousYear(null);
        absenceRequest.setDaysUsedFromCurrentYear(null);

        AbsenceRequestDto result = mapper.toDto(absenceRequest);

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(0, result.getDaysUsed()),
                () -> assertNull(result.getDaysUsedFromPreviousYear()),
                () -> assertNull(result.getDaysUsedFromCurrentYear()));
    }

    @Test
    void toDto_shouldCalculateDaysWhenPreviousYearDaysAreNull() {
        absenceRequest.setDaysUsedFromPreviousYear(null);
        absenceRequest.setDaysUsedFromCurrentYear(4);

        AbsenceRequestDto result = mapper.toDto(absenceRequest);

        assertEquals(4, result.getDaysUsed());
    }

    @Test
    void toDto_shouldCalculateDaysWhenCurrentYearDaysAreNull() {
        absenceRequest.setDaysUsedFromPreviousYear(3);
        absenceRequest.setDaysUsedFromCurrentYear(null);

        AbsenceRequestDto result = mapper.toDto(absenceRequest);

        assertEquals(3, result.getDaysUsed());
    }

    @Test
    void toDto_shouldReturnNullWhenEntityIsNull() {
        assertNull(mapper.toDto(null));
    }

    @Test
    void toEntityCreate_shouldMapAllFields() {
        CreateAbsenceRequestDto dto = CreateAbsenceRequestDto.builder()
                .decisionDate(LocalDate.of(2026, 9, 28))
                .fromDate(LocalDate.of(2026, 9, 20))
                .toDate(LocalDate.of(2026, 9, 22))
                .type(AbsenceTypeEnum.OTHER)
                .absenceId(absenceUuid)
                .employeeId(employeeUuid)
                .note("Personal administrative absence.")
                .build();

        AbsenceRequest result = mapper.toEntityCreate(dto);

        assertNotNull(result);

        assertAll(
                () -> assertNull(result.getUuid()),
                () -> assertNull(result.getDecisionNumber()),
                () -> assertNull(result.getDecisionDate()),
                () -> assertEquals(LocalDate.of(2026, 9, 20), result.getFromDate()),
                () -> assertEquals(LocalDate.of(2026, 9, 22), result.getToDate()),
                () -> assertEquals(AbsenceTypeEnum.OTHER, result.getType()),
                () -> assertEquals(absenceUuid, result.getAbsenceUuid()),
                () -> assertEquals(employeeUuid, result.getEmployeeUuid()),
                () -> assertEquals("Personal administrative absence.", result.getNote()),
                () -> assertNull(result.getAbsenceRequestStatus()),
                () -> assertNull(result.getDaysUsed()),
                () -> assertNull(result.getDaysUsedFromPreviousYear()),
                () -> assertNull(result.getDaysUsedFromCurrentYear()),
                () -> assertNull(result.getAbsence()),
                () -> assertNull(result.getEmployee())
        );
    }

    @Test
    void toEntityCreate_shouldMapOngoingRecord() {
        CreateAbsenceRequestDto dto = CreateAbsenceRequestDto.builder()
                .fromDate(LocalDate.of(2026, 9, 24))
                .toDate(null)
                .type(AbsenceTypeEnum.MEDICAL_LEAVE)
                .employeeId(employeeUuid)
                .note("Medical recovery")
                .build();

        AbsenceRequest result = mapper.toEntityCreate(dto);

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(LocalDate.of(2026, 9, 24), result.getFromDate()),
                () -> assertNull(result.getToDate()),
                () -> assertEquals(AbsenceTypeEnum.MEDICAL_LEAVE, result.getType()),
                () -> assertNull(result.getAbsenceUuid()),
                () -> assertEquals(employeeUuid, result.getEmployeeUuid()),
                () -> assertEquals("Medical recovery", result.getNote()));
    }

    @Test
    void toEntityCreate_shouldMapNullValues() {
        CreateAbsenceRequestDto dto = CreateAbsenceRequestDto.builder().build();

        AbsenceRequest result = mapper.toEntityCreate(dto);

        assertAll(
                () -> assertNotNull(result),
                () -> assertNull(result.getDecisionDate()),
                () -> assertNull(result.getFromDate()),
                () -> assertNull(result.getToDate()),
                () -> assertNull(result.getType()),
                () -> assertNull(result.getAbsenceUuid()),
                () -> assertNull(result.getEmployeeUuid()),
                () -> assertNull(result.getNote()),
                () -> assertNull(result.getAbsence()),
                () -> assertNull(result.getEmployee()));
    }

    @Test
    void toEntityCreate_shouldReturnNullWhenDtoIsNull() {
        assertNull(mapper.toEntityCreate(null));
    }

    @Test
    void toEntityUpdate_shouldMapDatesAndNote() {
        UpdateAbsenceRequestDto dto = UpdateAbsenceRequestDto.builder()
                .fromDate(LocalDate.of(2026, 10, 5))
                .toDate(LocalDate.of(2026, 10, 9))
                .note("Updated note")
                .build();

        AbsenceRequest result = mapper.toEntityUpdate(dto);

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(LocalDate.of(2026, 10, 5), result.getFromDate()),
                () -> assertEquals(LocalDate.of(2026, 10, 9), result.getToDate()),
                () -> assertEquals("Updated note", result.getNote()),
                () -> assertNull(result.getUuid()),
                () -> assertNull(result.getDecisionNumber()),
                () -> assertNull(result.getDecisionDate()),
                () -> assertNull(result.getType()),
                () -> assertNull(result.getAbsenceRequestStatus()),
                () -> assertNull(result.getAbsenceUuid()),
                () -> assertNull(result.getEmployeeUuid()),
                () -> assertNull(result.getAbsence()),
                () -> assertNull(result.getEmployee()));
    }

    @Test
    void toEntityUpdate_shouldMapNullEndDateForOngoingRecord() {
        UpdateAbsenceRequestDto dto = UpdateAbsenceRequestDto.builder()
                .fromDate(LocalDate.of(2026, 10, 5))
                .toDate(null)
                .note("Ongoing record")
                .build();

        AbsenceRequest result = mapper.toEntityUpdate(dto);

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(LocalDate.of(2026, 10, 5), result.getFromDate()),
                () -> assertNull(result.getToDate()),
                () -> assertEquals("Ongoing record", result.getNote()));
    }

    @Test
    void toEntityUpdate_shouldMapNullValues() {
        UpdateAbsenceRequestDto dto = UpdateAbsenceRequestDto.builder().build();

        AbsenceRequest result = mapper.toEntityUpdate(dto);

        assertAll(
                () -> assertNotNull(result),
                () -> assertNull(result.getFromDate()),
                () -> assertNull(result.getToDate()),
                () -> assertNull(result.getNote()));
    }

    @Test
    void toEntityUpdate_shouldReturnNullWhenDtoIsNull() {
        assertNull(mapper.toEntityUpdate(null));
    }

    @Test
    void toDeletedDto_shouldMapUuid() {
        DeleteDto result = mapper.toDeletedDto(requestUuid);

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(requestUuid, result.getUuid()));
    }

    @Test
    void toDeletedDto_shouldReturnNullWhenUuidIsNull() {
        assertNull(mapper.toDeletedDto(null));
    }

    @Test
    void toDtoList_shouldMapAllRequests() {
        UUID secondRequestUuid = UUID.randomUUID();

        AbsenceRequest secondRequest = createAbsenceRequest(
                secondRequestUuid,
                "OTH-2026/09-1001",
                LocalDate.of(2026, 9, 28),
                LocalDate.of(2026, 9, 20),
                LocalDate.of(2026, 9, 22),
                AbsenceTypeEnum.OTHER,
                AbsenceRequestStatusEnum.APPROVED,
                0,
                0,
                null,
                employeeUuid,
                "Personal absence");

        List<AbsenceRequestDto> result = mapper.toDtoList(
                List.of(absenceRequest, secondRequest));

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(2, result.size()),
                () -> assertEquals(requestUuid, result.get(0).getId()),
                () -> assertEquals(5, result.get(0).getDaysUsed()),
                () -> assertEquals(secondRequestUuid, result.get(1).getId()),
                () -> assertEquals(AbsenceTypeEnum.OTHER, result.get(1).getType()),
                () -> assertEquals(employeeUuid, result.get(1).getEmployeeId()),
                () -> assertEquals("Personal absence", result.get(1).getNote()),
                () -> assertEquals(0, result.get(1).getDaysUsed()));
    }

    @Test
    void toDtoList_shouldReturnEmptyListWhenInputIsEmpty() {
        List<AbsenceRequestDto> result = mapper.toDtoList(List.of());

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void toDtoList_shouldReturnNullWhenInputIsNull() {
        assertNull(mapper.toDtoList(null));
    }
}