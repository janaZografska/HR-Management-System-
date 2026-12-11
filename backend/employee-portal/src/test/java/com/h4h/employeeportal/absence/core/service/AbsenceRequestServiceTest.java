package com.h4h.employeeportal.absence.core.service;

import com.h4h.employeeportal.absence.core.enumeration.AbsenceRequestStatusEnum;
import com.h4h.employeeportal.absence.core.enumeration.AbsenceStatusEnum;
import com.h4h.employeeportal.absence.core.enumeration.AbsenceTypeEnum;
import com.h4h.employeeportal.absence.core.model.Absence;
import com.h4h.employeeportal.absence.core.model.AbsenceRequest;
import com.h4h.employeeportal.absence.core.model.QAbsenceRequest;
import com.h4h.employeeportal.absence.core.repository.AbsenceRequestRepository;
import com.h4h.employeeportal.absence.core.service.request.AbsenceRequestFactory;
import com.h4h.employeeportal.absence.restapi.dto.AbsenceRecordDto;
import com.h4h.employeeportal.absence.restapi.mapper.AbsenceRecordMapper;
import com.h4h.employeeportal.employee.core.model.Employee;
import com.h4h.employeeportal.employee.core.service.EmployeeService;
import com.h4h.employeeportal.shared.exception.ResourceNotFoundException;
import com.querydsl.core.types.Expression;
import com.querydsl.core.types.Predicate;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbsenceRequestServiceTest {

    @Mock
    private AbsenceRequestRepository absenceRequestRepository;

    @Mock
    private AbsenceRequestFactory absenceRequestFactory;

    @Mock
    private AbsenceService absenceService;

    @Mock
    private EmployeeService employeeService;

    @Mock
    private AbsenceRecordMapper absenceRecordMapper;

    @Mock
    private JPAQueryFactory queryFactory;

    @InjectMocks
    private AbsenceRequestService absenceRequestService;

    private UUID requestUuid;
    private UUID absenceUuid;
    private UUID employeeUuid;
    private Absence absence;
    private AbsenceRequest absenceRequest;

    @BeforeEach
    void setUp() {
        requestUuid = UUID.randomUUID();
        absenceUuid = UUID.randomUUID();
        employeeUuid = UUID.randomUUID();

        absence = createAbsence(
                absenceUuid,
                employeeUuid,
                AbsenceStatusEnum.ACTIVE,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 6, 30));

        absenceRequest = createRequest(
                requestUuid,
                absenceUuid,
                LocalDate.of(2026, 9, 17),
                LocalDate.of(2026, 9, 21),
                LocalDate.of(2026, 9, 25),
                AbsenceTypeEnum.VACATION,
                AbsenceRequestStatusEnum.PENDING);
    }

    private Absence createAbsence(
            UUID uuid,
            UUID employeeUuid,
            AbsenceStatusEnum status,
            LocalDate validFrom,
            LocalDate validTo) {

        return Absence.builder()
                .uuid(uuid)
                .employeeUuid(employeeUuid)
                .maxDays(25)
                .usedDays(5)
                .absenceStatus(status)
                .validFrom(validFrom)
                .validTo(validTo)
                .build();
    }

    private AbsenceRequest createRequest(
            UUID uuid,
            UUID absenceUuid,
            LocalDate decisionDate,
            LocalDate fromDate,
            LocalDate toDate,
            AbsenceTypeEnum type,
            AbsenceRequestStatusEnum status) {

        return AbsenceRequest.builder()
                .uuid(uuid)
                .absenceUuid(absenceUuid)
                .decisionDate(decisionDate)
                .fromDate(fromDate)
                .toDate(toDate)
                .type(type)
                .absenceRequestStatus(status)
                .build();
    }

    private AbsenceRequest createGeneralRequest(
            AbsenceTypeEnum type,
            LocalDate fromDate,
            LocalDate toDate,
            String note) {

        return AbsenceRequest.builder()
                .uuid(requestUuid)
                .employeeUuid(employeeUuid)
                .decisionDate(LocalDate.of(2026, 9, 28))
                .fromDate(fromDate)
                .toDate(toDate)
                .type(type)
                .absenceRequestStatus(AbsenceRequestStatusEnum.APPROVED)
                .note(note)
                .build();
    }

    @SuppressWarnings("unchecked")
    private JPAQuery<AbsenceRequest> mockAbsenceRequestQuery() {
        return mock(JPAQuery.class, Answers.RETURNS_SELF);
    }

    @SuppressWarnings("unchecked")
    private JPAQuery<Long> mockCountQuery() {
        return mock(JPAQuery.class, Answers.RETURNS_SELF);
    }

    private void mockSearchQueries(JPAQuery<AbsenceRequest> query, JPAQuery<Long> countQuery) {
        when(queryFactory.selectFrom(QAbsenceRequest.absenceRequest)).thenReturn(query);

        doAnswer(invocation -> countQuery)
                .when(queryFactory)
                .select(ArgumentMatchers.<Expression<?>>any());
    }

    @Test
    void createAbsenceRequest_shouldCreatePendingVacationRequest() {
        absenceRequest.setAbsenceRequestStatus(null);

        when(absenceService.getAbsenceById(absenceUuid)).thenReturn(absence);
        when(absenceRequestRepository.getNextDecisionNumber()).thenReturn(1000L);
        when(absenceRequestRepository.save(any(AbsenceRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AbsenceRequest result = absenceRequestService.createAbsenceRequest(absenceRequest);

        assertAll(
                () -> assertNotSame(absenceRequest, result),
                () -> assertEquals(AbsenceRequestStatusEnum.PENDING, result.getAbsenceRequestStatus()),
                () -> assertEquals("VAC-2026/09-1000", result.getDecisionNumber()),
                () -> assertEquals(employeeUuid, result.getEmployeeUuid()),
                () -> assertEquals(absenceUuid, result.getAbsenceUuid()),
                () -> assertNull(result.getNote()),
                () -> assertEquals(0, result.getDaysUsedFromPreviousYear()),
                () -> assertEquals(0, result.getDaysUsedFromCurrentYear()));

        verify(absenceService).getAbsenceById(absenceUuid);
        verify(absenceRequestRepository).getNextDecisionNumber();
        verify(absenceRequestRepository).save(result);
    }

    @Test
    void createAbsenceRequest_shouldCreateOngoingMedicalLeave() {
        Employee employee = mock(Employee.class);

        AbsenceRequest request = createGeneralRequest(
                AbsenceTypeEnum.MEDICAL_LEAVE,
                LocalDate.of(2026, 9, 28),
                null,
                "Additional medical recovery time.");

        when(employeeService.getEmployeeById(employeeUuid)).thenReturn(employee);
        when(absenceRequestRepository.getNextDecisionNumber()).thenReturn(1001L);
        when(absenceRequestRepository.save(any(AbsenceRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AbsenceRequest result = absenceRequestService.createAbsenceRequest(request);

        assertAll(
                () -> assertNotSame(request, result),
                () -> assertEquals("MEDL-2026/09-1001", result.getDecisionNumber()),
                () -> assertEquals(AbsenceRequestStatusEnum.APPROVED, result.getAbsenceRequestStatus()),
                () -> assertEquals(employeeUuid, result.getEmployeeUuid()),
                () -> assertNull(result.getAbsenceUuid()),
                () -> assertNull(result.getToDate()),
                () -> assertEquals("Additional medical recovery time.", result.getNote()),
                () -> assertEquals(0, result.getDaysUsedFromPreviousYear()),
                () -> assertEquals(0, result.getDaysUsedFromCurrentYear()));

        verify(employeeService).getEmployeeById(employeeUuid);
        verifyNoInteractions(absenceService);
        verify(absenceRequestRepository).save(result);
    }

    @Test
    void createAbsenceRequest_shouldCreateOtherRecordWithNote() {
        Employee employee = mock(Employee.class);

        AbsenceRequest request = createGeneralRequest(
                AbsenceTypeEnum.OTHER,
                LocalDate.of(2026, 9, 20),
                LocalDate.of(2026, 9, 22),
                "Personal administrative absence.");

        when(employeeService.getEmployeeById(employeeUuid)).thenReturn(employee);
        when(absenceRequestRepository.getNextDecisionNumber()).thenReturn(1002L);
        when(absenceRequestRepository.save(any(AbsenceRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AbsenceRequest result = absenceRequestService.createAbsenceRequest(request);

        assertAll(
                () -> assertEquals("OTH-2026/09-1002", result.getDecisionNumber()),
                () -> assertEquals(AbsenceRequestStatusEnum.APPROVED, result.getAbsenceRequestStatus()),
                () -> assertNull(result.getAbsenceUuid()),
                () -> assertEquals(employeeUuid, result.getEmployeeUuid()),
                () -> assertEquals("Personal administrative absence.", result.getNote()));

        verify(employeeService).getEmployeeById(employeeUuid);
        verify(absenceRequestRepository).save(result);
    }

    @Test
    void createAbsenceRequest_shouldClearNoteForUnsupportedType() {
        Employee employee = mock(Employee.class);

        AbsenceRequest request = createGeneralRequest(
                AbsenceTypeEnum.MATERNITY_LEAVE,
                LocalDate.of(2026, 3, 15),
                null,
                "This note should not be saved.");

        when(employeeService.getEmployeeById(employeeUuid)).thenReturn(employee);
        when(absenceRequestRepository.getNextDecisionNumber()).thenReturn(1003L);
        when(absenceRequestRepository.save(any(AbsenceRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        AbsenceRequest result = absenceRequestService.createAbsenceRequest(request);

        assertAll(
                () -> assertEquals("MATL-2026/09-1003", result.getDecisionNumber()),
                () -> assertEquals(AbsenceRequestStatusEnum.APPROVED, result.getAbsenceRequestStatus()),
                () -> assertNull(result.getNote()));

        verify(employeeService).getEmployeeById(employeeUuid);
        verify(absenceRequestRepository).save(result);
    }

    @Test
    void createAbsenceRequest_shouldThrowWhenGeneralRecordHasNoEmployee() {
        AbsenceRequest request = createGeneralRequest(
                AbsenceTypeEnum.MEDICAL_LEAVE,
                LocalDate.of(2026, 9, 28),
                null,
                "Medical note");

        request.setEmployeeUuid(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> absenceRequestService.createAbsenceRequest(request));

        assertEquals("absenceRequest.employee.required", exception.getMessage());

        verifyNoInteractions(employeeService);
        verify(absenceRequestRepository, never()).getNextDecisionNumber();
        verify(absenceRequestRepository, never()).save(any());
    }

    @Test
    void createAbsenceRequest_shouldThrowWhenGeneralDateRangeIsInvalid() {
        Employee employee = mock(Employee.class);

        AbsenceRequest request = createGeneralRequest(
                AbsenceTypeEnum.OTHER,
                LocalDate.of(2026, 9, 25),
                LocalDate.of(2026, 9, 20),
                "Invalid range");

        when(employeeService.getEmployeeById(employeeUuid)).thenReturn(employee);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> absenceRequestService.createAbsenceRequest(request));

        assertEquals("absenceRequest.dates.invalidRange", exception.getMessage());

        verify(employeeService).getEmployeeById(employeeUuid);
        verify(absenceRequestRepository, never()).getNextDecisionNumber();
        verify(absenceRequestRepository, never()).save(any());
    }

    @Test
    void createAbsenceRequest_shouldThrowWhenAbsenceIsInactive() {
        absence.setAbsenceStatus(AbsenceStatusEnum.INACTIVE);

        when(absenceService.getAbsenceById(absenceUuid)).thenReturn(absence);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> absenceRequestService.createAbsenceRequest(absenceRequest));

        assertEquals("absence.inactive", exception.getMessage());

        verify(absenceRequestRepository, never()).getNextDecisionNumber();
        verify(absenceRequestRepository, never()).save(any());
    }

    @Test
    void createAbsenceRequest_shouldThrowWhenVacationDatesAreMissing() {
        absenceRequest.setFromDate(null);

        when(absenceService.getAbsenceById(absenceUuid)).thenReturn(absence);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> absenceRequestService.createAbsenceRequest(absenceRequest));

        assertEquals("absenceRequest.dates.required", exception.getMessage());

        verify(absenceRequestRepository, never()).save(any());
    }

    @Test
    void createAbsenceRequest_shouldThrowWhenVacationDateRangeIsInvalid() {
        absenceRequest.setFromDate(LocalDate.of(2026, 9, 30));
        absenceRequest.setToDate(LocalDate.of(2026, 9, 20));

        when(absenceService.getAbsenceById(absenceUuid)).thenReturn(absence);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> absenceRequestService.createAbsenceRequest(absenceRequest));

        assertEquals("absenceRequest.dates.invalidRange", exception.getMessage());

        verify(absenceRequestRepository, never()).save(any());
    }

    @Test
    void createAbsenceRequest_shouldThrowWhenFromDateIsBeforeValidity() {
        absenceRequest.setFromDate(LocalDate.of(2025, 12, 31));

        when(absenceService.getAbsenceById(absenceUuid)).thenReturn(absence);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> absenceRequestService.createAbsenceRequest(absenceRequest));

        assertEquals("absenceRequest.fromDate.beforeValidity", exception.getMessage());

        verify(absenceRequestRepository, never()).save(any());
    }

    @Test
    void createAbsenceRequest_shouldThrowWhenToDateIsAfterValidity() {
        absenceRequest.setToDate(LocalDate.of(2027, 7, 1));

        when(absenceService.getAbsenceById(absenceUuid)).thenReturn(absence);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> absenceRequestService.createAbsenceRequest(absenceRequest));

        assertEquals("absenceRequest.toDate.afterValidity", exception.getMessage());

        verify(absenceRequestRepository, never()).save(any());
    }

    @Test
    void createAbsenceRequest_shouldUseCurrentDateWhenDecisionDateIsMissing() {
        absenceRequest.setDecisionDate(null);

        when(absenceService.getAbsenceById(absenceUuid)).thenReturn(absence);
        when(absenceRequestRepository.getNextDecisionNumber()).thenReturn(1004L);
        when(absenceRequestRepository.save(any(AbsenceRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LocalDate beforeCreation = LocalDate.now();

        AbsenceRequest result = absenceRequestService.createAbsenceRequest(absenceRequest);

        LocalDate afterCreation = LocalDate.now();

        assertAll(
                () -> assertNotNull(result.getDecisionDate()),
                () -> assertFalse(result.getDecisionDate().isBefore(beforeCreation)),
                () -> assertFalse(result.getDecisionDate().isAfter(afterCreation)),
                () -> assertEquals(
                        String.format(
                                "VAC-%04d/%02d-1004",
                                result.getDecisionDate().getYear(),
                                result.getDecisionDate().getMonthValue()),
                        result.getDecisionNumber()));

        verify(absenceRequestRepository).getNextDecisionNumber();
        verify(absenceRequestRepository).save(result);
    }

    @Test
    void createAbsenceRequest_shouldThrowWhenTypeIsMissing() {
        absenceRequest.setType(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> absenceRequestService.createAbsenceRequest(absenceRequest));

        assertEquals("absenceRequest.type.required", exception.getMessage());

        verifyNoInteractions(absenceService);
        verifyNoInteractions(employeeService);
        verify(absenceRequestRepository, never()).getNextDecisionNumber();
        verify(absenceRequestRepository, never()).save(any());
    }

    @Test
    void getAllAbsenceRequests_shouldReturnVacationRequests() {
        AbsenceRequest secondVacationRequest = createRequest(
                UUID.randomUUID(),
                absenceUuid,
                LocalDate.of(2026, 9, 18),
                LocalDate.of(2026, 10, 5),
                LocalDate.of(2026, 10, 7),
                AbsenceTypeEnum.VACATION,
                AbsenceRequestStatusEnum.PENDING);

        List<AbsenceRequest> expectedRequests = List.of(absenceRequest, secondVacationRequest);

        when(absenceRequestRepository.findAllByType(AbsenceTypeEnum.VACATION))
                .thenReturn(expectedRequests);

        List<AbsenceRequest> result = absenceRequestService.getAllAbsenceRequests();

        assertAll(
                () -> assertSame(expectedRequests, result),
                () -> assertEquals(2, result.size()),
                () -> assertTrue(result.stream()
                        .allMatch(request -> request.getType() == AbsenceTypeEnum.VACATION)));

        verify(absenceRequestRepository).findAllByType(AbsenceTypeEnum.VACATION);
        verify(absenceRequestRepository, never()).findAll();
    }

    @Test
    void getAllAbsenceRequests_shouldReturnEmptyList() {
        when(absenceRequestRepository.findAllByType(AbsenceTypeEnum.VACATION))
                .thenReturn(Collections.emptyList());

        List<AbsenceRequest> result = absenceRequestService.getAllAbsenceRequests();

        assertTrue(result.isEmpty());

        verify(absenceRequestRepository).findAllByType(AbsenceTypeEnum.VACATION);
    }

    @Test
    void getAbsenceRequestById_shouldReturnRequest() {
        when(absenceRequestRepository.findById(requestUuid))
                .thenReturn(Optional.of(absenceRequest));

        AbsenceRequest result = absenceRequestService.getAbsenceRequestById(requestUuid);

        assertSame(absenceRequest, result);

        verify(absenceRequestRepository).findById(requestUuid);
    }

    @Test
    void getAbsenceRequestById_shouldThrowWhenRequestNotFound() {
        when(absenceRequestRepository.findById(requestUuid))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> absenceRequestService.getAbsenceRequestById(requestUuid));

        assertEquals("absenceRequest.notFound", exception.getMessage());
    }

    @Test
    void approveAbsenceRequest_shouldApprovePendingVacationRequest() {
        AbsenceRequest approvedRequest = createRequest(
                requestUuid,
                absenceUuid,
                absenceRequest.getDecisionDate(),
                absenceRequest.getFromDate(),
                absenceRequest.getToDate(),
                AbsenceTypeEnum.VACATION,
                AbsenceRequestStatusEnum.APPROVED);

        when(absenceRequestRepository.findById(requestUuid))
                .thenReturn(Optional.of(absenceRequest));

        when(absenceService.getAbsenceByIdForUpdate(absenceUuid))
                .thenReturn(absence);

        when(absenceRequestRepository.existsOverlappingRequest(
                employeeUuid,
                AbsenceRequestStatusEnum.APPROVED,
                absenceRequest.getFromDate(),
                absenceRequest.getToDate()))
                .thenReturn(false);

        when(absenceRequestFactory.approveAbsenceRequest(absenceRequest))
                .thenReturn(approvedRequest);

        when(absenceRequestRepository.save(approvedRequest))
                .thenReturn(approvedRequest);

        AbsenceRequest result = absenceRequestService.approveAbsenceRequest(requestUuid);

        assertAll(
                () -> assertSame(approvedRequest, result),
                () -> assertEquals(
                        AbsenceRequestStatusEnum.APPROVED,
                        result.getAbsenceRequestStatus()));

        verify(absenceService).getAbsenceByIdForUpdate(absenceUuid);
        verify(absenceRequestRepository).existsOverlappingRequest(
                employeeUuid,
                AbsenceRequestStatusEnum.APPROVED,
                absenceRequest.getFromDate(),
                absenceRequest.getToDate());
        verify(absenceRequestFactory).approveAbsenceRequest(absenceRequest);
        verify(absenceRequestRepository).save(approvedRequest);
    }

    @Test
    void approveAbsenceRequest_shouldThrowForGeneralAbsenceRecord() {
        AbsenceRequest generalRequest = createGeneralRequest(
                AbsenceTypeEnum.MEDICAL_LEAVE,
                LocalDate.of(2026, 9, 28),
                null,
                "Medical note");

        when(absenceRequestRepository.findById(requestUuid))
                .thenReturn(Optional.of(generalRequest));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> absenceRequestService.approveAbsenceRequest(requestUuid));

        assertEquals("absenceRequest.approval.notSupported", exception.getMessage());

        verifyNoInteractions(absenceService);
        verifyNoInteractions(absenceRequestFactory);
        verify(absenceRequestRepository, never()).save(any());
    }

    @Test
    void approveAbsenceRequest_shouldThrowWhenRequestIsNotPending() {
        absenceRequest.setAbsenceRequestStatus(AbsenceRequestStatusEnum.APPROVED);

        when(absenceRequestRepository.findById(requestUuid))
                .thenReturn(Optional.of(absenceRequest));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> absenceRequestService.approveAbsenceRequest(requestUuid));

        assertEquals("absenceRequest.notPending", exception.getMessage());

        verifyNoInteractions(absenceService);
        verifyNoInteractions(absenceRequestFactory);
        verify(absenceRequestRepository, never()).save(any());
    }

    @Test
    void approveAbsenceRequest_shouldThrowWhenAbsenceIsInactive() {
        absence.setAbsenceStatus(AbsenceStatusEnum.INACTIVE);

        when(absenceRequestRepository.findById(requestUuid))
                .thenReturn(Optional.of(absenceRequest));

        when(absenceService.getAbsenceByIdForUpdate(absenceUuid))
                .thenReturn(absence);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> absenceRequestService.approveAbsenceRequest(requestUuid));

        assertEquals("absence.inactive", exception.getMessage());

        verify(absenceRequestRepository, never())
                .existsOverlappingRequest(any(), any(), any(), any());
        verifyNoInteractions(absenceRequestFactory);
        verify(absenceRequestRepository, never()).save(any());
    }

    @Test
    void approveAbsenceRequest_shouldThrowWhenDatesOverlap() {
        when(absenceRequestRepository.findById(requestUuid))
                .thenReturn(Optional.of(absenceRequest));

        when(absenceService.getAbsenceByIdForUpdate(absenceUuid))
                .thenReturn(absence);

        when(absenceRequestRepository.existsOverlappingRequest(
                employeeUuid,
                AbsenceRequestStatusEnum.APPROVED,
                absenceRequest.getFromDate(),
                absenceRequest.getToDate()))
                .thenReturn(true);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> absenceRequestService.approveAbsenceRequest(requestUuid));

        assertEquals("absenceRequest.dates.overlap", exception.getMessage());

        verifyNoInteractions(absenceRequestFactory);
        verify(absenceRequestRepository, never()).save(any());
    }

    @Test
    void denyAbsenceRequest_shouldDenyPendingRequest() {
        when(absenceRequestRepository.findById(requestUuid))
                .thenReturn(Optional.of(absenceRequest));

        when(absenceRequestRepository.save(absenceRequest))
                .thenReturn(absenceRequest);

        AbsenceRequest result = absenceRequestService.denyAbsenceRequest(requestUuid);

        assertAll(
                () -> assertSame(absenceRequest, result),
                () -> assertEquals(
                        AbsenceRequestStatusEnum.DENIED,
                        result.getAbsenceRequestStatus()));

        verify(absenceRequestRepository).save(absenceRequest);
    }

    @Test
    void denyAbsenceRequest_shouldThrowWhenRequestIsNotPending() {
        absenceRequest.setAbsenceRequestStatus(AbsenceRequestStatusEnum.APPROVED);

        when(absenceRequestRepository.findById(requestUuid))
                .thenReturn(Optional.of(absenceRequest));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> absenceRequestService.denyAbsenceRequest(requestUuid));

        assertEquals("absenceRequest.notPending", exception.getMessage());

        verify(absenceRequestRepository, never()).save(any());
    }

    @Test
    void updateAbsenceRequest_shouldUpdateApprovedVacationDates() {
        absenceRequest.setUuid(requestUuid);
        absenceRequest.setType(AbsenceTypeEnum.VACATION);
        absenceRequest.setAbsenceUuid(absenceUuid);
        absenceRequest.setAbsenceRequestStatus(AbsenceRequestStatusEnum.APPROVED);
        absenceRequest.setDaysUsedFromPreviousYear(0);
        absenceRequest.setDaysUsedFromCurrentYear(3);

        absence.setUuid(absenceUuid);
        absence.setEmployeeUuid(employeeUuid);
        absence.setAbsenceStatus(AbsenceStatusEnum.ACTIVE);
        absence.setValidFrom(LocalDate.of(2026, 1, 1));
        absence.setValidTo(LocalDate.of(2027, 6, 30));

        AbsenceRequest updatedRequest = AbsenceRequest.builder()
                .fromDate(LocalDate.of(2026, 10, 5))
                .toDate(LocalDate.of(2026, 10, 9))
                .build();

        when(absenceRequestRepository.findById(requestUuid))
                .thenReturn(Optional.of(absenceRequest));

        when(absenceService.getAbsenceByIdForUpdate(absenceUuid))
                .thenReturn(absence);

        when(absenceService.getAbsenceById(absenceUuid))
                .thenReturn(absence);

        when(absenceRequestRepository.existsOverlappingRequestExcluding(
                employeeUuid,
                AbsenceRequestStatusEnum.APPROVED,
                updatedRequest.getFromDate(),
                updatedRequest.getToDate(),
                requestUuid))
                .thenReturn(false);

        when(absenceRequestRepository.save(absenceRequest))
                .thenReturn(absenceRequest);

        AbsenceRequest result = absenceRequestService.updateAbsenceRequest(
                requestUuid,
                updatedRequest);

        assertAll(
                () -> assertSame(absenceRequest, result),
                () -> assertEquals(
                        LocalDate.of(2026, 10, 5),
                        result.getFromDate()),
                () -> assertEquals(
                        LocalDate.of(2026, 10, 9),
                        result.getToDate())
        );

        verify(absenceService).getAbsenceByIdForUpdate(absenceUuid);
        verify(absenceRequestRepository).existsOverlappingRequestExcluding(
                employeeUuid,
                AbsenceRequestStatusEnum.APPROVED,
                updatedRequest.getFromDate(),
                updatedRequest.getToDate(),
                requestUuid);
        verify(absenceService).getAbsenceById(absenceUuid);
        verify(absenceService).reverseUsedDays(absenceUuid, 3);
        verify(absenceRequestFactory).approveAbsenceRequest(absenceRequest);
        verify(absenceRequestRepository).save(absenceRequest);
    }

    @Test
    void updateAbsenceRequest_shouldThrowWhenVacationIsNotApproved() {
        absenceRequest.setType(AbsenceTypeEnum.VACATION);
        absenceRequest.setAbsenceRequestStatus(AbsenceRequestStatusEnum.PENDING);

        AbsenceRequest updatedRequest = AbsenceRequest.builder()
                .fromDate(LocalDate.of(2026, 10, 5))
                .toDate(LocalDate.of(2026, 10, 9))
                .build();

        when(absenceRequestRepository.findById(requestUuid))
                .thenReturn(Optional.of(absenceRequest));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> absenceRequestService.updateAbsenceRequest(
                        requestUuid,
                        updatedRequest));

        assertEquals("absenceRequest.notApproved", exception.getMessage());

        verifyNoInteractions(absenceService, absenceRequestFactory);
        verify(absenceRequestRepository, never()).save(any());
    }

    @Test
    void updateAbsenceRequest_shouldCloseMedicalLeaveAndUpdateNote() {
        AbsenceRequest existingRequest = createGeneralRequest(
                AbsenceTypeEnum.MEDICAL_LEAVE,
                LocalDate.of(2026, 9, 24),
                null,
                "Initial note");

        AbsenceRequest updatedRequest = AbsenceRequest.builder()
                .fromDate(LocalDate.of(2026, 9, 24))
                .toDate(LocalDate.of(2026, 9, 30))
                .note("Updated note")
                .build();

        when(absenceRequestRepository.findById(requestUuid))
                .thenReturn(Optional.of(existingRequest));

        when(absenceRequestRepository.save(existingRequest))
                .thenReturn(existingRequest);

        AbsenceRequest result = absenceRequestService.updateAbsenceRequest(
                requestUuid,
                updatedRequest);

        assertAll(
                () -> assertSame(existingRequest, result),
                () -> assertEquals(
                        LocalDate.of(2026, 9, 24),
                        result.getFromDate()),
                () -> assertEquals(
                        LocalDate.of(2026, 9, 30),
                        result.getToDate()),
                () -> assertEquals("Updated note", result.getNote()),
                () -> assertEquals(
                        AbsenceRequestStatusEnum.APPROVED,
                        result.getAbsenceRequestStatus()));

        verifyNoInteractions(absenceService);
        verify(absenceRequestRepository).save(existingRequest);
    }

    @Test
    void updateAbsenceRequest_shouldClearNoteForUnsupportedType() {
        AbsenceRequest existingRequest = createGeneralRequest(
                AbsenceTypeEnum.PATERNITY_LEAVE,
                LocalDate.of(2026, 9, 24),
                null,
                null);

        AbsenceRequest updatedRequest = AbsenceRequest.builder()
                .fromDate(LocalDate.of(2026, 9, 24))
                .toDate(LocalDate.of(2026, 10, 5))
                .note("This note must not be saved")
                .build();

        when(absenceRequestRepository.findById(requestUuid))
                .thenReturn(Optional.of(existingRequest));

        when(absenceRequestRepository.save(existingRequest))
                .thenReturn(existingRequest);

        AbsenceRequest result = absenceRequestService.updateAbsenceRequest(
                requestUuid,
                updatedRequest);

        assertNull(result.getNote());

        verify(absenceRequestRepository).save(existingRequest);
    }

    @Test
    void updateAbsenceRequest_shouldThrowWhenGeneralRecordIsDenied() {
        AbsenceRequest existingRequest = createGeneralRequest(
                AbsenceTypeEnum.OTHER,
                LocalDate.of(2026, 9, 20),
                LocalDate.of(2026, 9, 22),
                "Note");

        existingRequest.setAbsenceRequestStatus(AbsenceRequestStatusEnum.DENIED);

        AbsenceRequest updatedRequest = AbsenceRequest.builder()
                .fromDate(LocalDate.of(2026, 9, 20))
                .toDate(LocalDate.of(2026, 9, 23))
                .note("Updated note")
                .build();

        when(absenceRequestRepository.findById(requestUuid))
                .thenReturn(Optional.of(existingRequest));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> absenceRequestService.updateAbsenceRequest(
                        requestUuid,
                        updatedRequest));

        assertEquals("absenceRequest.denied", exception.getMessage());

        verify(absenceRequestRepository, never()).save(any());
    }

    @Test
    void updateAbsenceRequest_shouldThrowWhenGeneralDateRangeIsInvalid() {
        AbsenceRequest existingRequest = createGeneralRequest(
                AbsenceTypeEnum.OTHER,
                LocalDate.of(2026, 9, 20),
                LocalDate.of(2026, 9, 22),
                "Note");

        AbsenceRequest updatedRequest = AbsenceRequest.builder()
                .fromDate(LocalDate.of(2026, 9, 25))
                .toDate(LocalDate.of(2026, 9, 20))
                .note("Updated note")
                .build();

        when(absenceRequestRepository.findById(requestUuid))
                .thenReturn(Optional.of(existingRequest));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> absenceRequestService.updateAbsenceRequest(
                        requestUuid,
                        updatedRequest));

        assertEquals("absenceRequest.dates.invalidRange", exception.getMessage());

        verify(absenceRequestRepository, never()).save(any());
    }

    @Test
    void deleteAbsenceRequest_shouldDenyPendingRequest() {
        when(absenceRequestRepository.findById(requestUuid))
                .thenReturn(Optional.of(absenceRequest));

        UUID result = absenceRequestService.deleteAbsenceRequest(requestUuid);

        assertAll(
                () -> assertEquals(requestUuid, result),
                () -> assertEquals(
                        AbsenceRequestStatusEnum.DENIED,
                        absenceRequest.getAbsenceRequestStatus()));

        verifyNoInteractions(absenceService);
        verify(absenceRequestRepository).save(absenceRequest);
    }

    @Test
    void deleteAbsenceRequest_shouldThrowWhenAlreadyDenied() {
        absenceRequest.setAbsenceRequestStatus(AbsenceRequestStatusEnum.DENIED);

        when(absenceRequestRepository.findById(requestUuid))
                .thenReturn(Optional.of(absenceRequest));

        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                () -> absenceRequestService.deleteAbsenceRequest(requestUuid));

        assertEquals("absenceRequest.alreadyDenied", exception.getMessage());

        verifyNoInteractions(absenceService);
        verify(absenceRequestRepository, never()).save(any());
    }

    @Test
    void deleteAbsenceRequest_shouldReverseVacationDays() {
        UUID previousAbsenceUuid = UUID.randomUUID();

        absenceRequest.setAbsenceRequestStatus(AbsenceRequestStatusEnum.APPROVED);
        absenceRequest.setDaysUsedFromPreviousYear(2);
        absenceRequest.setDaysUsedFromCurrentYear(3);

        Absence previousAbsence = createAbsence(
                previousAbsenceUuid,
                employeeUuid,
                AbsenceStatusEnum.ACTIVE,
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2026, 6, 30));

        when(absenceRequestRepository.findById(requestUuid))
                .thenReturn(Optional.of(absenceRequest));

        when(absenceService.getAbsenceById(absenceUuid))
                .thenReturn(absence);

        when(absenceService.getAbsenceByEmployeeAndYear(employeeUuid, 2025))
                .thenReturn(previousAbsence);

        UUID result = absenceRequestService.deleteAbsenceRequest(requestUuid);

        assertAll(
                () -> assertEquals(requestUuid, result),
                () -> assertEquals(
                        AbsenceRequestStatusEnum.DENIED,
                        absenceRequest.getAbsenceRequestStatus()));

        verify(absenceService).reverseUsedDays(previousAbsenceUuid, 2);
        verify(absenceService).reverseUsedDays(absenceUuid, 3);
        verify(absenceRequestRepository).save(absenceRequest);
    }

    @Test
    void deleteAbsenceRequest_shouldNotReverseGeneralAbsenceDays() {
        AbsenceRequest generalRequest = createGeneralRequest(
                AbsenceTypeEnum.SICK_LEAVE,
                LocalDate.of(2026, 9, 20),
                LocalDate.of(2026, 9, 22),
                null);

        when(absenceRequestRepository.findById(requestUuid))
                .thenReturn(Optional.of(generalRequest));

        UUID result = absenceRequestService.deleteAbsenceRequest(requestUuid);

        assertAll(
                () -> assertEquals(requestUuid, result),
                () -> assertEquals(
                        AbsenceRequestStatusEnum.DENIED,
                        generalRequest.getAbsenceRequestStatus()));

        verifyNoInteractions(absenceService);
        verify(absenceRequestRepository).save(generalRequest);
    }

    @Test
    void searchAbsenceRecords_shouldReturnMappedPage() {
        JPAQuery<AbsenceRequest> query = mockAbsenceRequestQuery();
        JPAQuery<Long> countQuery = mockCountQuery();

        Employee employee = mock(Employee.class);

        AbsenceRequest medicalLeave = createGeneralRequest(
                AbsenceTypeEnum.MEDICAL_LEAVE,
                LocalDate.of(2026, 9, 24),
                LocalDate.of(2026, 9, 24),
                "Medical note");

        medicalLeave.setEmployee(employee);

        AbsenceRecordDto recordDto = mock(AbsenceRecordDto.class);
        Predicate predicate = mock(Predicate.class);
        Pageable pageable = PageRequest.of(0, 10);

        when(query.fetch()).thenReturn(List.of(medicalLeave));
        when(countQuery.fetchOne()).thenReturn(1L);
        when(absenceRecordMapper.toDto(medicalLeave, employee))
                .thenReturn(recordDto);

        mockSearchQueries(query, countQuery);

        Page<AbsenceRecordDto> result = absenceRequestService.searchAbsenceRecords(
                predicate,
                2026,
                pageable);

        assertAll(
                () -> assertEquals(1, result.getContent().size()),
                () -> assertSame(recordDto, result.getContent().get(0)),
                () -> assertEquals(1, result.getTotalElements()),
                () -> assertEquals(0, result.getNumber()),
                () -> assertEquals(10, result.getSize()));

        verify(absenceRecordMapper).toDto(medicalLeave, employee);
        verify(query).offset(0L);
        verify(query).limit(10L);
    }

    @Test
    void searchAbsenceRecords_shouldReturnEmptyPage() {
        JPAQuery<AbsenceRequest> query = mockAbsenceRequestQuery();
        JPAQuery<Long> countQuery = mockCountQuery();

        when(query.fetch()).thenReturn(Collections.emptyList());
        when(countQuery.fetchOne()).thenReturn(0L);

        mockSearchQueries(query, countQuery);

        Page<AbsenceRecordDto> result = absenceRequestService.searchAbsenceRecords(
                null,
                2026,
                PageRequest.of(0, 10));

        assertAll(
                () -> assertTrue(result.getContent().isEmpty()),
                () -> assertEquals(0, result.getTotalElements()));

        verifyNoInteractions(absenceRecordMapper);
    }

    @Test
    void searchAbsenceRecords_shouldApplyPagination() {
        JPAQuery<AbsenceRequest> query = mockAbsenceRequestQuery();
        JPAQuery<Long> countQuery = mockCountQuery();

        Employee employee = mock(Employee.class);

        AbsenceRequest record = createGeneralRequest(
                AbsenceTypeEnum.OTHER,
                LocalDate.of(2026, 9, 20),
                LocalDate.of(2026, 9, 22),
                "Note");

        record.setEmployee(employee);

        AbsenceRecordDto recordDto = mock(AbsenceRecordDto.class);
        Pageable pageable = PageRequest.of(1, 2);

        when(query.fetch()).thenReturn(List.of(record));
        when(countQuery.fetchOne()).thenReturn(5L);
        when(absenceRecordMapper.toDto(record, employee)).thenReturn(recordDto);

        mockSearchQueries(query, countQuery);

        Page<AbsenceRecordDto> result = absenceRequestService.searchAbsenceRecords(
                null,
                null,
                pageable);

        assertAll(
                () -> assertEquals(1, result.getContent().size()),
                () -> assertEquals(5, result.getTotalElements()),
                () -> assertEquals(1, result.getNumber()),
                () -> assertEquals(2, result.getSize()));

        verify(query).offset(2L);
        verify(query).limit(2L);
    }

    @Test
    void searchAbsenceRecords_shouldHandleNullCount() {
        JPAQuery<AbsenceRequest> query = mockAbsenceRequestQuery();
        JPAQuery<Long> countQuery = mockCountQuery();

        when(query.fetch()).thenReturn(Collections.emptyList());
        when(countQuery.fetchOne()).thenReturn(null);

        mockSearchQueries(query, countQuery);

        Page<AbsenceRecordDto> result = absenceRequestService.searchAbsenceRecords(
                null,
                null,
                PageRequest.of(0, 10));

        assertEquals(0, result.getTotalElements());
    }

    @Test
    void countCurrentlyAbsent_shouldReturnRepositoryCount() {
        when(absenceRequestRepository.countCurrentlyAbsent(
                eq(AbsenceTypeEnum.VACATION),
                eq(AbsenceRequestStatusEnum.DENIED),
                any(LocalDate.class)))
                .thenReturn(2L);

        long result = absenceRequestService.countCurrentlyAbsent();

        assertEquals(2L, result);

        verify(absenceRequestRepository).countCurrentlyAbsent(
                eq(AbsenceTypeEnum.VACATION),
                eq(AbsenceRequestStatusEnum.DENIED),
                any(LocalDate.class));
    }
}