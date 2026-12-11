package com.h4h.employeeportal.absence.restapi.restservice;

import com.h4h.employeeportal.absence.core.model.AbsenceRequest;
import com.h4h.employeeportal.absence.core.service.AbsenceRequestService;
import com.h4h.employeeportal.absence.restapi.dto.AbsenceRecordDto;
import com.h4h.employeeportal.absence.restapi.dto.AbsenceRequestDto;
import com.h4h.employeeportal.absence.restapi.dto.CurrentlyAbsentCountDto;
import com.h4h.employeeportal.absence.restapi.dto.create.CreateAbsenceRequestDto;
import com.h4h.employeeportal.absence.restapi.dto.update.UpdateAbsenceRequestDto;
import com.h4h.employeeportal.absence.restapi.mapper.AbsenceRequestMapper;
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
class AbsenceRequestRestServiceTest {

    @Mock
    private AbsenceRequestService absenceRequestService;

    @Mock
    private AbsenceRequestMapper absenceRequestMapper;

    @InjectMocks
    private AbsenceRequestRestService restService;

    private UUID requestUuid;
    private AbsenceRequest absenceRequest;
    private AbsenceRequest mappedRequest;
    private AbsenceRequestDto requestDto;
    private CreateAbsenceRequestDto createDto;
    private UpdateAbsenceRequestDto updateDto;

    @BeforeEach
    void setUp() {
        requestUuid = UUID.randomUUID();

        absenceRequest = mock(AbsenceRequest.class);
        mappedRequest = mock(AbsenceRequest.class);
        requestDto = mock(AbsenceRequestDto.class);
        createDto = mock(CreateAbsenceRequestDto.class);
        updateDto = mock(UpdateAbsenceRequestDto.class);
    }

    @Test
    void createAbsenceRequest_shouldMapSaveAndReturnDto() {
        when(absenceRequestMapper.toEntityCreate(createDto))
                .thenReturn(mappedRequest);

        when(absenceRequestService.createAbsenceRequest(mappedRequest))
                .thenReturn(absenceRequest);

        when(absenceRequestMapper.toDto(absenceRequest))
                .thenReturn(requestDto);

        AbsenceRequestDto result = restService.createAbsenceRequest(createDto);

        assertSame(requestDto, result);

        verify(absenceRequestMapper).toEntityCreate(createDto);
        verify(absenceRequestService).createAbsenceRequest(mappedRequest);
        verify(absenceRequestMapper).toDto(absenceRequest);
    }

    @Test
    void createAbsenceRequest_shouldPropagateMapperException() {
        RuntimeException exception = new RuntimeException("Mapping failed");

        when(absenceRequestMapper.toEntityCreate(createDto))
                .thenThrow(exception);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> restService.createAbsenceRequest(createDto));

        assertSame(exception, thrown);

        verify(absenceRequestMapper).toEntityCreate(createDto);
        verifyNoInteractions(absenceRequestService);
    }

    @Test
    void createAbsenceRequest_shouldPropagateServiceException() {
        RuntimeException exception = new RuntimeException("Create failed");

        when(absenceRequestMapper.toEntityCreate(createDto))
                .thenReturn(mappedRequest);

        when(absenceRequestService.createAbsenceRequest(mappedRequest))
                .thenThrow(exception);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> restService.createAbsenceRequest(createDto));

        assertSame(exception, thrown);

        verify(absenceRequestService).createAbsenceRequest(mappedRequest);
        verify(absenceRequestMapper, never()).toDto(any());
    }

    @Test
    void getAllAbsenceRequests_shouldReturnMappedList() {
        AbsenceRequest secondRequest = mock(AbsenceRequest.class);
        AbsenceRequestDto secondDto = mock(AbsenceRequestDto.class);

        List<AbsenceRequest> requests = List.of(
                absenceRequest,
                secondRequest);

        List<AbsenceRequestDto> expectedDtos = List.of(
                requestDto,
                secondDto);

        when(absenceRequestService.getAllAbsenceRequests())
                .thenReturn(requests);

        when(absenceRequestMapper.toDtoList(requests))
                .thenReturn(expectedDtos);

        List<AbsenceRequestDto> result = restService.getAllAbsenceRequests();

        assertSame(expectedDtos, result);

        verify(absenceRequestService).getAllAbsenceRequests();
        verify(absenceRequestMapper).toDtoList(requests);
    }

    @Test
    void getAllAbsenceRequests_shouldReturnEmptyList() {
        List<AbsenceRequest> requests = List.of();
        List<AbsenceRequestDto> expectedDtos = List.of();

        when(absenceRequestService.getAllAbsenceRequests())
                .thenReturn(requests);

        when(absenceRequestMapper.toDtoList(requests))
                .thenReturn(expectedDtos);

        List<AbsenceRequestDto> result = restService.getAllAbsenceRequests();

        assertAll(
                () -> assertNotNull(result),
                () -> assertTrue(result.isEmpty()));

        verify(absenceRequestService).getAllAbsenceRequests();
        verify(absenceRequestMapper).toDtoList(requests);
    }

    @Test
    void getAllAbsenceRequests_shouldPropagateServiceException() {
        RuntimeException exception = new RuntimeException("Database error");

        when(absenceRequestService.getAllAbsenceRequests())
                .thenThrow(exception);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> restService.getAllAbsenceRequests());

        assertSame(exception, thrown);

        verify(absenceRequestService).getAllAbsenceRequests();
        verifyNoInteractions(absenceRequestMapper);
    }

    @Test
    void getAbsenceRequestById_shouldReturnMappedDto() {
        when(absenceRequestService.getAbsenceRequestById(requestUuid))
                .thenReturn(absenceRequest);

        when(absenceRequestMapper.toDto(absenceRequest))
                .thenReturn(requestDto);

        AbsenceRequestDto result = restService.getAbsenceRequestById(requestUuid);

        assertSame(requestDto, result);

        verify(absenceRequestService).getAbsenceRequestById(requestUuid);
        verify(absenceRequestMapper).toDto(absenceRequest);
    }

    @Test
    void getAbsenceRequestById_shouldPropagateNotFoundException() {
        ResourceNotFoundException exception =
                new ResourceNotFoundException("absenceRequest.notFound");

        when(absenceRequestService.getAbsenceRequestById(requestUuid))
                .thenThrow(exception);

        ResourceNotFoundException thrown = assertThrows(
                ResourceNotFoundException.class,
                () -> restService.getAbsenceRequestById(requestUuid));

        assertSame(exception, thrown);

        verify(absenceRequestService).getAbsenceRequestById(requestUuid);
        verifyNoInteractions(absenceRequestMapper);
    }

    @Test
    void updateAbsenceRequest_shouldMapUpdateAndReturnDto() {
        when(absenceRequestMapper.toEntityUpdate(updateDto))
                .thenReturn(mappedRequest);

        when(absenceRequestService.updateAbsenceRequest(
                requestUuid,
                mappedRequest))
                .thenReturn(absenceRequest);

        when(absenceRequestMapper.toDto(absenceRequest))
                .thenReturn(requestDto);

        AbsenceRequestDto result = restService.updateAbsenceRequest(
                requestUuid,
                updateDto);

        assertSame(requestDto, result);

        verify(absenceRequestMapper).toEntityUpdate(updateDto);
        verify(absenceRequestService).updateAbsenceRequest(
                requestUuid,
                mappedRequest);
        verify(absenceRequestMapper).toDto(absenceRequest);
    }

    @Test
    void updateAbsenceRequest_shouldPropagateMapperException() {
        RuntimeException exception = new RuntimeException("Mapping failed");

        when(absenceRequestMapper.toEntityUpdate(updateDto))
                .thenThrow(exception);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> restService.updateAbsenceRequest(
                        requestUuid,
                        updateDto));

        assertSame(exception, thrown);

        verify(absenceRequestMapper).toEntityUpdate(updateDto);
        verifyNoInteractions(absenceRequestService);
    }

    @Test
    void updateAbsenceRequest_shouldPropagateServiceException() {
        RuntimeException exception = new RuntimeException("Update failed");

        when(absenceRequestMapper.toEntityUpdate(updateDto))
                .thenReturn(mappedRequest);

        when(absenceRequestService.updateAbsenceRequest(
                requestUuid,
                mappedRequest))
                .thenThrow(exception);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> restService.updateAbsenceRequest(
                        requestUuid,
                        updateDto));

        assertSame(exception, thrown);

        verify(absenceRequestService).updateAbsenceRequest(
                requestUuid,
                mappedRequest);
        verify(absenceRequestMapper, never()).toDto(any());
    }

    @Test
    void deleteAbsenceRequest_shouldDeleteAndReturnDeleteDto() {
        DeleteDto deleteDto = mock(DeleteDto.class);

        when(absenceRequestService.deleteAbsenceRequest(requestUuid))
                .thenReturn(requestUuid);

        when(absenceRequestMapper.toDeletedDto(requestUuid))
                .thenReturn(deleteDto);

        DeleteDto result = restService.deleteAbsenceRequest(requestUuid);

        assertSame(deleteDto, result);

        verify(absenceRequestService).deleteAbsenceRequest(requestUuid);
        verify(absenceRequestMapper).toDeletedDto(requestUuid);
    }

    @Test
    void deleteAbsenceRequest_shouldPropagateServiceException() {
        RuntimeException exception = new RuntimeException("Delete failed");

        when(absenceRequestService.deleteAbsenceRequest(requestUuid))
                .thenThrow(exception);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> restService.deleteAbsenceRequest(requestUuid));

        assertSame(exception, thrown);

        verify(absenceRequestService).deleteAbsenceRequest(requestUuid);
        verifyNoInteractions(absenceRequestMapper);
    }

    @Test
    void approveAbsenceRequest_shouldApproveAndReturnDto() {
        when(absenceRequestService.approveAbsenceRequest(requestUuid))
                .thenReturn(absenceRequest);

        when(absenceRequestMapper.toDto(absenceRequest))
                .thenReturn(requestDto);

        AbsenceRequestDto result = restService.approveAbsenceRequest(requestUuid);

        assertSame(requestDto, result);

        verify(absenceRequestService).approveAbsenceRequest(requestUuid);
        verify(absenceRequestMapper).toDto(absenceRequest);
    }

    @Test
    void approveAbsenceRequest_shouldPropagateServiceException() {
        IllegalStateException exception =
                new IllegalStateException("absenceRequest.notPending");

        when(absenceRequestService.approveAbsenceRequest(requestUuid))
                .thenThrow(exception);

        IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> restService.approveAbsenceRequest(requestUuid));

        assertSame(exception, thrown);

        verify(absenceRequestService).approveAbsenceRequest(requestUuid);
        verifyNoInteractions(absenceRequestMapper);
    }

    @Test
    void denyAbsenceRequest_shouldDenyAndReturnDto() {
        when(absenceRequestService.denyAbsenceRequest(requestUuid))
                .thenReturn(absenceRequest);

        when(absenceRequestMapper.toDto(absenceRequest))
                .thenReturn(requestDto);

        AbsenceRequestDto result = restService.denyAbsenceRequest(requestUuid);

        assertSame(requestDto, result);

        verify(absenceRequestService).denyAbsenceRequest(requestUuid);
        verify(absenceRequestMapper).toDto(absenceRequest);
    }

    @Test
    void denyAbsenceRequest_shouldPropagateServiceException() {
        IllegalStateException exception =
                new IllegalStateException("absenceRequest.notPending");

        when(absenceRequestService.denyAbsenceRequest(requestUuid))
                .thenThrow(exception);

        IllegalStateException thrown = assertThrows(
                IllegalStateException.class,
                () -> restService.denyAbsenceRequest(requestUuid));

        assertSame(exception, thrown);

        verify(absenceRequestService).denyAbsenceRequest(requestUuid);
        verifyNoInteractions(absenceRequestMapper);
    }

    @Test
    void searchAbsenceRecords_shouldReturnPageFromService() {
        Predicate predicate = mock(Predicate.class);
        Pageable pageable = PageRequest.of(0, 10);

        AbsenceRecordDto firstRecord = mock(AbsenceRecordDto.class);
        AbsenceRecordDto secondRecord = mock(AbsenceRecordDto.class);

        Page<AbsenceRecordDto> expectedPage = new PageImpl<>(
                List.of(firstRecord, secondRecord),
                pageable,
                2);

        when(absenceRequestService.searchAbsenceRecords(
                predicate,
                2026,
                pageable))
                .thenReturn(expectedPage);

        Page<AbsenceRecordDto> result = restService.searchAbsenceRecords(
                predicate,
                2026,
                pageable);

        assertAll(
                () -> assertSame(expectedPage, result),
                () -> assertEquals(2, result.getContent().size()),
                () -> assertEquals(2, result.getTotalElements()));

        verify(absenceRequestService).searchAbsenceRecords(
                predicate,
                2026,
                pageable);
        verifyNoInteractions(absenceRequestMapper);
    }

    @Test
    void searchAbsenceRecords_shouldReturnEmptyPage() {
        Predicate predicate = mock(Predicate.class);
        Pageable pageable = PageRequest.of(0, 10);

        Page<AbsenceRecordDto> expectedPage = Page.empty(pageable);

        when(absenceRequestService.searchAbsenceRecords(
                predicate,
                null,
                pageable))
                .thenReturn(expectedPage);

        Page<AbsenceRecordDto> result = restService.searchAbsenceRecords(
                predicate,
                null,
                pageable);

        assertAll(
                () -> assertSame(expectedPage, result),
                () -> assertTrue(result.isEmpty()),
                () -> assertEquals(0, result.getTotalElements()));

        verify(absenceRequestService).searchAbsenceRecords(
                predicate,
                null,
                pageable);
    }

    @Test
    void searchAbsenceRecords_shouldPropagateServiceException() {
        Predicate predicate = mock(Predicate.class);
        Pageable pageable = PageRequest.of(0, 10);
        RuntimeException exception = new RuntimeException("Search failed");

        when(absenceRequestService.searchAbsenceRecords(
                predicate,
                2026,
                pageable))
                .thenThrow(exception);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> restService.searchAbsenceRecords(
                        predicate,
                        2026,
                        pageable));

        assertSame(exception, thrown);

        verify(absenceRequestService).searchAbsenceRecords(
                predicate,
                2026,
                pageable);
    }

    @Test
    void getCurrentlyAbsentCount_shouldReturnCountDto() {
        when(absenceRequestService.countCurrentlyAbsent())
                .thenReturn(3L);

        CurrentlyAbsentCountDto result =
                restService.getCurrentlyAbsentCount();

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(3L, result.getCount()));

        verify(absenceRequestService).countCurrentlyAbsent();
        verifyNoInteractions(absenceRequestMapper);
    }

    @Test
    void getCurrentlyAbsentCount_shouldReturnZero() {
        when(absenceRequestService.countCurrentlyAbsent())
                .thenReturn(0L);

        CurrentlyAbsentCountDto result =
                restService.getCurrentlyAbsentCount();

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(0L, result.getCount()));

        verify(absenceRequestService).countCurrentlyAbsent();
    }

    @Test
    void getCurrentlyAbsentCount_shouldPropagateServiceException() {
        RuntimeException exception =
                new RuntimeException("Count failed");

        when(absenceRequestService.countCurrentlyAbsent())
                .thenThrow(exception);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> restService.getCurrentlyAbsentCount());

        assertSame(exception, thrown);

        verify(absenceRequestService).countCurrentlyAbsent();
    }
}