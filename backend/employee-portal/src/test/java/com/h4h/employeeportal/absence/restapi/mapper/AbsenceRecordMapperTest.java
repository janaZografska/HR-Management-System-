package com.h4h.employeeportal.absence.restapi.mapper;

import com.h4h.employeeportal.absence.core.enumeration.AbsenceRecordStatusEnum;
import com.h4h.employeeportal.absence.core.enumeration.AbsenceTypeEnum;
import com.h4h.employeeportal.absence.core.model.AbsenceRequest;
import com.h4h.employeeportal.absence.restapi.dto.AbsenceRecordDto;
import com.h4h.employeeportal.employee.core.model.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class AbsenceRecordMapperTest {

    private AbsenceRecordMapper mapper;
    private Employee employee;
    private UUID requestUuid;
    private UUID employeeUuid;

    @BeforeEach
    void setUp() {
        mapper = new AbsenceRecordMapperImpl();

        requestUuid = UUID.randomUUID();
        employeeUuid = UUID.randomUUID();

        employee = mock(Employee.class);

        when(employee.getUuid()).thenReturn(employeeUuid);
        when(employee.getFirstName()).thenReturn("Sanja");
        when(employee.getLastName()).thenReturn("Naumcevska");
        when(employee.getEmployeeNumber()).thenReturn(10003L);
    }

    @Test
    void toDto_shouldMapClosedAbsenceRecord() {
        AbsenceRequest absenceRequest = AbsenceRequest.builder()
                .uuid(requestUuid)
                .employeeUuid(employeeUuid)
                .type(AbsenceTypeEnum.OTHER)
                .fromDate(LocalDate.of(2026, 9, 20))
                .toDate(LocalDate.of(2026, 9, 22))
                .build();

        AbsenceRecordDto result = mapper.toDto(absenceRequest, employee);

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(requestUuid, result.getId()),
                () -> assertEquals(employeeUuid, result.getEmployeeId()),
                () -> assertEquals("Sanja Naumcevska", result.getEmployeeName()),
                () -> assertEquals(10003L, result.getEmployeeNumber()),
                () -> assertEquals(AbsenceTypeEnum.OTHER, result.getType()),
                () -> assertEquals(LocalDate.of(2026, 9, 20), result.getStartDate()),
                () -> assertEquals(LocalDate.of(2026, 9, 22), result.getEndDate()),
                () -> assertEquals(3L, result.getDays()),
                () -> assertEquals(AbsenceRecordStatusEnum.CLOSED, result.getStatus()));
    }

    @Test
    void toDto_shouldMapOngoingAbsenceRecord() {
        AbsenceRequest absenceRequest = AbsenceRequest.builder()
                .uuid(requestUuid)
                .employeeUuid(employeeUuid)
                .type(AbsenceTypeEnum.MEDICAL_LEAVE)
                .fromDate(LocalDate.of(2026, 9, 24))
                .toDate(null)
                .build();

        AbsenceRecordDto result = mapper.toDto(absenceRequest, employee);

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(requestUuid, result.getId()),
                () -> assertEquals(employeeUuid, result.getEmployeeId()),
                () -> assertEquals("Sanja Naumcevska", result.getEmployeeName()),
                () -> assertEquals(AbsenceTypeEnum.MEDICAL_LEAVE, result.getType()),
                () -> assertEquals(LocalDate.of(2026, 9, 24), result.getStartDate()),
                () -> assertNull(result.getEndDate()),
                () -> assertNull(result.getDays()),
                () -> assertEquals(AbsenceRecordStatusEnum.ONGOING, result.getStatus()));
    }

    @Test
    void toDto_shouldCalculateOneDayForSameStartAndEndDate() {
        AbsenceRequest absenceRequest = AbsenceRequest.builder()
                .uuid(requestUuid)
                .employeeUuid(employeeUuid)
                .type(AbsenceTypeEnum.SICK_LEAVE)
                .fromDate(LocalDate.of(2026, 9, 24))
                .toDate(LocalDate.of(2026, 9, 24))
                .build();

        AbsenceRecordDto result = mapper.toDto(absenceRequest, employee);

        assertAll(
                () -> assertEquals(1L, result.getDays()),
                () -> assertEquals(AbsenceRecordStatusEnum.CLOSED, result.getStatus()));
    }

    @Test
    void toDto_shouldCalculateCalendarDaysIncludingWeekend() {
        AbsenceRequest absenceRequest = AbsenceRequest.builder()
                .uuid(requestUuid)
                .employeeUuid(employeeUuid)
                .type(AbsenceTypeEnum.SICK_LEAVE)
                .fromDate(LocalDate.of(2026, 9, 25))
                .toDate(LocalDate.of(2026, 9, 27))
                .build();

        AbsenceRecordDto result = mapper.toDto(absenceRequest, employee);

        assertAll(
                () -> assertEquals(3L, result.getDays()),
                () -> assertEquals(AbsenceRecordStatusEnum.CLOSED, result.getStatus()));
    }

    @Test
    void calculateDays_shouldReturnNullForOpenRecord() {
        AbsenceRequest absenceRequest = AbsenceRequest.builder()
                .fromDate(LocalDate.of(2026, 9, 24))
                .toDate(null)
                .build();

        Long result = mapper.calculateDays(absenceRequest);

        assertNull(result);
    }

    @Test
    void calculateStatus_shouldReturnOngoingWhenEndDateIsNull() {
        AbsenceRequest absenceRequest = AbsenceRequest.builder()
                .fromDate(LocalDate.of(2026, 9, 24))
                .toDate(null)
                .build();

        AbsenceRecordStatusEnum result = mapper.calculateStatus(absenceRequest);

        assertEquals(AbsenceRecordStatusEnum.ONGOING, result);
    }

    @Test
    void calculateStatus_shouldReturnClosedWhenEndDateExists() {
        AbsenceRequest absenceRequest = AbsenceRequest.builder()
                .fromDate(LocalDate.of(2026, 9, 24))
                .toDate(LocalDate.of(2026, 9, 30))
                .build();

        AbsenceRecordStatusEnum result = mapper.calculateStatus(absenceRequest);

        assertEquals(AbsenceRecordStatusEnum.CLOSED, result);
    }
}