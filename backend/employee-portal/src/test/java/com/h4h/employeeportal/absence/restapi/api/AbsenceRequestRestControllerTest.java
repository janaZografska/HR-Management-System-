package com.h4h.employeeportal.absence.restapi.api;

import com.h4h.employeeportal.absence.restapi.dto.AbsenceRecordDto;
import com.h4h.employeeportal.absence.restapi.dto.AbsenceRequestDto;
import com.h4h.employeeportal.absence.restapi.dto.CurrentlyAbsentCountDto;
import com.h4h.employeeportal.absence.restapi.dto.create.CreateAbsenceRequestDto;
import com.h4h.employeeportal.absence.restapi.dto.update.UpdateAbsenceRequestDto;
import com.h4h.employeeportal.absence.restapi.restservice.AbsenceRequestRestService;
import com.h4h.employeeportal.shared.dto.DeleteDto;
import com.h4h.employeeportal.shared.exception.ResourceNotFoundException;
import com.querydsl.core.types.Predicate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbsenceRequestRestControllerTest {

    @Mock
    private AbsenceRequestRestService restService;

    @InjectMocks
    private AbsenceRequestRestController controller;

    private UUID requestUuid;
    private UUID absenceUuid;
    private AbsenceRequestDto requestDto;
    private CreateAbsenceRequestDto createDto;
    private UpdateAbsenceRequestDto updateDto;

    @BeforeEach
    void setUp() {
        requestUuid = UUID.randomUUID();
        absenceUuid = UUID.randomUUID();

        requestDto = mock(AbsenceRequestDto.class);
        createDto = mock(CreateAbsenceRequestDto.class);
        updateDto = mock(UpdateAbsenceRequestDto.class);
    }

    @Test
    void createAbsenceRequest_shouldReturnCreatedRequest() {
        when(restService.createAbsenceRequest(createDto))
                .thenReturn(requestDto);

        AbsenceRequestDto result =
                controller.createAbsenceRequest(createDto);

        assertSame(requestDto, result);

        verify(restService).createAbsenceRequest(createDto);
    }

    @Test
    void createAbsenceRequest_shouldPropagateServiceException() {
        RuntimeException exception = new RuntimeException("Create failed");

        when(restService.createAbsenceRequest(createDto))
                .thenThrow(exception);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> controller.createAbsenceRequest(createDto));

        assertSame(exception, thrown);

        verify(restService).createAbsenceRequest(createDto);
    }

    @Test
    void getAllAbsenceRequests_shouldReturnRequests() {
        List<AbsenceRequestDto> expectedRequests = List.of(
                requestDto,
                mock(AbsenceRequestDto.class));

        when(restService.getAllAbsenceRequests())
                .thenReturn(expectedRequests);

        List<AbsenceRequestDto> result =
                controller.getAllAbsenceRequests();

        assertSame(expectedRequests, result);

        verify(restService).getAllAbsenceRequests();
    }

    @Test
    void getAllAbsenceRequests_shouldPropagateServiceException() {
        RuntimeException exception = new RuntimeException("Database error");

        when(restService.getAllAbsenceRequests())
                .thenThrow(exception);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> controller.getAllAbsenceRequests());

        assertSame(exception, thrown);

        verify(restService).getAllAbsenceRequests();
    }

    @Test
    void getAbsenceRecords_shouldReturnPage() {
        Predicate predicate = mock(Predicate.class);
        Pageable pageable = PageRequest.of(0, 10);

        AbsenceRecordDto firstRecord = mock(AbsenceRecordDto.class);
        AbsenceRecordDto secondRecord = mock(AbsenceRecordDto.class);

        Page<AbsenceRecordDto> expectedPage = new PageImpl<>(
                List.of(firstRecord, secondRecord),
                pageable,
                2);

        when(restService.searchAbsenceRecords(
                predicate,
                2026,
                pageable))
                .thenReturn(expectedPage);

        Page<AbsenceRecordDto> result = controller.getAbsenceRecords(
                predicate,
                2026,
                pageable);

        assertAll(
                () -> assertSame(expectedPage, result),
                () -> assertEquals(2, result.getContent().size()),
                () -> assertEquals(2, result.getTotalElements()),
                () -> assertEquals(0, result.getNumber()),
                () -> assertEquals(10, result.getSize()));

        verify(restService).searchAbsenceRecords(
                predicate,
                2026,
                pageable);
    }

    @Test
    void getAbsenceRecords_shouldPassNullYearToService() {
        Predicate predicate = mock(Predicate.class);
        Pageable pageable = PageRequest.of(0, 10);
        Page<AbsenceRecordDto> expectedPage = Page.empty(pageable);

        when(restService.searchAbsenceRecords(
                predicate,
                null,
                pageable))
                .thenReturn(expectedPage);

        Page<AbsenceRecordDto> result = controller.getAbsenceRecords(
                predicate,
                null,
                pageable);

        assertAll(
                () -> assertSame(expectedPage, result),
                () -> assertTrue(result.isEmpty()));

        verify(restService).searchAbsenceRecords(
                predicate,
                null,
                pageable);
    }

    @Test
    void getAbsenceRecords_shouldPassPaginationToService() {
        Predicate predicate = mock(Predicate.class);
        Pageable pageable = PageRequest.of(2, 5);
        Page<AbsenceRecordDto> expectedPage = Page.empty(pageable);

        when(restService.searchAbsenceRecords(
                predicate,
                2026,
                pageable))
                .thenReturn(expectedPage);

        Page<AbsenceRecordDto> result = controller.getAbsenceRecords(
                predicate,
                2026,
                pageable);

        assertAll(
                () -> assertEquals(2, result.getNumber()),
                () -> assertEquals(5, result.getSize()));

        verify(restService).searchAbsenceRecords(
                predicate,
                2026,
                pageable);
    }

    @Test
    void getAbsenceRecords_shouldPropagateServiceException() {
        Predicate predicate = mock(Predicate.class);
        Pageable pageable = PageRequest.of(0, 10);
        RuntimeException exception = new RuntimeException("Search failed");

        when(restService.searchAbsenceRecords(
                predicate,
                2026,
                pageable))
                .thenThrow(exception);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> controller.getAbsenceRecords(
                        predicate,
                        2026,
                        pageable));

        assertSame(exception, thrown);

        verify(restService).searchAbsenceRecords(
                predicate,
                2026,
                pageable);
    }

    @Test
    void getCurrentlyAbsentCount_shouldReturnCountDto() {
        CurrentlyAbsentCountDto expectedDto =
                CurrentlyAbsentCountDto.builder()
                        .count(3L)
                        .build();

        when(restService.getCurrentlyAbsentCount())
                .thenReturn(expectedDto);

        CurrentlyAbsentCountDto result =
                controller.getCurrentlyAbsentCount();

        assertAll(
                () -> assertSame(expectedDto, result),
                () -> assertEquals(3L, result.getCount()));

        verify(restService).getCurrentlyAbsentCount();
    }

    @Test
    void getCurrentlyAbsentCount_shouldReturnZero() {
        CurrentlyAbsentCountDto expectedDto =
                CurrentlyAbsentCountDto.builder()
                        .count(0L)
                        .build();

        when(restService.getCurrentlyAbsentCount())
                .thenReturn(expectedDto);

        CurrentlyAbsentCountDto result =
                controller.getCurrentlyAbsentCount();

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(0L, result.getCount()));

        verify(restService).getCurrentlyAbsentCount();
    }

    @Test
    void getCurrentlyAbsentCount_shouldPropagateServiceException() {
        RuntimeException exception = new RuntimeException("Count failed");

        when(restService.getCurrentlyAbsentCount())
                .thenThrow(exception);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> controller.getCurrentlyAbsentCount());

        assertSame(exception, thrown);

        verify(restService).getCurrentlyAbsentCount();
    }

    @Test
    void getAbsenceRequestById_shouldReturnRequest() {
        when(restService.getAbsenceRequestById(requestUuid))
                .thenReturn(requestDto);

        AbsenceRequestDto result =
                controller.getAbsenceRequestById(requestUuid);

        assertSame(requestDto, result);

        verify(restService).getAbsenceRequestById(requestUuid);
    }

    @Test
    void getAbsenceRequestById_shouldPropagateNotFoundException() {
        ResourceNotFoundException exception =
                new ResourceNotFoundException("absenceRequest.notFound");

        when(restService.getAbsenceRequestById(requestUuid))
                .thenThrow(exception);

        ResourceNotFoundException thrown = assertThrows(
                ResourceNotFoundException.class,
                () -> controller.getAbsenceRequestById(requestUuid));

        assertSame(exception, thrown);

        verify(restService).getAbsenceRequestById(requestUuid);
    }

    @Test
    void updateAbsenceRequest_shouldReturnUpdatedRequest() {
        when(restService.updateAbsenceRequest(
                requestUuid,
                updateDto))
                .thenReturn(requestDto);

        AbsenceRequestDto result = controller.updateAbsenceRequest(
                requestUuid,
                updateDto);

        assertSame(requestDto, result);

        verify(restService).updateAbsenceRequest(
                requestUuid,
                updateDto);
    }

    @Test
    void updateAbsenceRequest_shouldPropagateServiceException() {
        RuntimeException exception = new RuntimeException("Update failed");

        when(restService.updateAbsenceRequest(
                requestUuid,
                updateDto))
                .thenThrow(exception);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> controller.updateAbsenceRequest(
                        requestUuid,
                        updateDto));

        assertSame(exception, thrown);

        verify(restService).updateAbsenceRequest(
                requestUuid,
                updateDto);
    }

    @Test
    void deleteAbsenceRequest_shouldReturnDeleteDto() {
        DeleteDto deleteDto = mock(DeleteDto.class);

        when(restService.deleteAbsenceRequest(requestUuid))
                .thenReturn(deleteDto);

        DeleteDto result =
                controller.deleteAbsenceRequest(requestUuid);

        assertSame(deleteDto, result);

        verify(restService).deleteAbsenceRequest(requestUuid);
    }

    @Test
    void deleteAbsenceRequest_shouldPropagateServiceException() {
        IllegalStateException exception =
                new IllegalStateException("absenceRequest.alreadyDenied");

        when(restService.deleteAbsenceRequest(requestUuid))
                .thenThrow(exception);

        IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> controller.deleteAbsenceRequest(requestUuid));

        assertSame(exception, thrown);

        verify(restService).deleteAbsenceRequest(requestUuid);
    }

    @Test
    void approveAbsenceRequest_shouldReturnApprovedRequest() {
        when(restService.approveAbsenceRequest(requestUuid))
                .thenReturn(requestDto);

        AbsenceRequestDto result =
                controller.approveAbsenceRequest(requestUuid);

        assertSame(requestDto, result);

        verify(restService).approveAbsenceRequest(requestUuid);
    }

    @Test
    void approveAbsenceRequest_shouldPropagateServiceException() {
        IllegalStateException exception =
                new IllegalStateException("absenceRequest.notPending");

        when(restService.approveAbsenceRequest(requestUuid))
                .thenThrow(exception);

        IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> controller.approveAbsenceRequest(requestUuid));

        assertSame(exception, thrown);

        verify(restService).approveAbsenceRequest(requestUuid);
    }

    @Test
    void denyAbsenceRequest_shouldReturnDeniedRequest() {
        when(restService.denyAbsenceRequest(requestUuid))
                .thenReturn(requestDto);

        AbsenceRequestDto result =
                controller.denyAbsenceRequest(requestUuid);

        assertSame(requestDto, result);

        verify(restService).denyAbsenceRequest(requestUuid);
    }

    @Test
    void denyAbsenceRequest_shouldPropagateServiceException() {
        IllegalStateException exception =
                new IllegalStateException("absenceRequest.notPending");

        when(restService.denyAbsenceRequest(requestUuid))
                .thenThrow(exception);

        IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> controller.denyAbsenceRequest(requestUuid));

        assertSame(exception, thrown);

        verify(restService).denyAbsenceRequest(requestUuid);
    }
}