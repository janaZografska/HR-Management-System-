package com.h4h.employeeportal.absence.restapi.api;

import com.h4h.employeeportal.absence.core.model.QAbsence;
import com.h4h.employeeportal.absence.restapi.dto.AbsenceDto;
import com.h4h.employeeportal.absence.restapi.dto.VacationBalanceDto;
import com.h4h.employeeportal.absence.restapi.dto.VacationPlanDto;
import com.h4h.employeeportal.absence.restapi.dto.create.CreateAbsenceDto;
import com.h4h.employeeportal.absence.restapi.dto.update.UpdateAbsenceDto;
import com.h4h.employeeportal.absence.restapi.restservice.AbsenceRestService;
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
import org.springframework.data.querydsl.binding.QuerydslBindings;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbsenceRestControllerTest {

    @Mock
    private AbsenceRestService absenceRestService;

    @InjectMocks
    private AbsenceRestController absenceRestController;

    private UUID absenceUuid;
    private UUID employeeUuid;
    private AbsenceDto absenceDto;
    private CreateAbsenceDto createDto;
    private UpdateAbsenceDto updateDto;
    private final AbsenceQueryDslBinder binder = new AbsenceQueryDslBinder();

    @BeforeEach
    void setUp() {
        absenceUuid = UUID.randomUUID();
        employeeUuid = UUID.randomUUID();
        absenceDto = mock(AbsenceDto.class);
        createDto = mock(CreateAbsenceDto.class);
        updateDto = mock(UpdateAbsenceDto.class);
    }

    @Test
    void createAbsence_shouldReturnCreatedAbsence() {
        when(absenceRestService.createAbsence(createDto)).thenReturn(absenceDto);

        AbsenceDto result = absenceRestController.createAbsence(createDto);

        assertSame(absenceDto, result);

        verify(absenceRestService).createAbsence(createDto);
    }

    @Test
    void createAbsence_shouldPropagateServiceException() {
        RuntimeException exception = new RuntimeException("Create failed");

        when(absenceRestService.createAbsence(createDto)).thenThrow(exception);

        RuntimeException thrown =
                assertThrows(RuntimeException.class, () -> absenceRestController.createAbsence(createDto));

        assertSame(exception, thrown);

        verify(absenceRestService).createAbsence(createDto);
    }

    @Test
    void getAllAbsences_shouldReturnAbsences() {
        List<AbsenceDto> expectedAbsences = List.of(absenceDto, mock(AbsenceDto.class));

        when(absenceRestService.getAllAbsences()).thenReturn(expectedAbsences);

        List<AbsenceDto> result = absenceRestController.getAllAbsences();

        assertSame(expectedAbsences, result);

        verify(absenceRestService).getAllAbsences();
    }

    @Test
    void getAllAbsences_shouldPropagateServiceException() {
        RuntimeException exception = new RuntimeException("Database error");

        when(absenceRestService.getAllAbsences()).thenThrow(exception);

        RuntimeException thrown = assertThrows(RuntimeException.class, () -> absenceRestController.getAllAbsences());

        assertSame(exception, thrown);

        verify(absenceRestService).getAllAbsences();
    }

    @Test
    void getAbsenceById_shouldReturnAbsence() {
        when(absenceRestService.getAbsenceById(absenceUuid)).thenReturn(absenceDto);

        AbsenceDto result = absenceRestController.getAbsenceById(absenceUuid);

        assertSame(absenceDto, result);

        verify(absenceRestService).getAbsenceById(absenceUuid);
    }

    @Test
    void getAbsenceById_shouldPropagateNotFoundException() {
        ResourceNotFoundException exception = new ResourceNotFoundException("absence.notFound");

        when(absenceRestService.getAbsenceById(absenceUuid)).thenThrow(exception);

        ResourceNotFoundException thrown =
                assertThrows(ResourceNotFoundException.class, () -> absenceRestController.getAbsenceById(absenceUuid));

        assertSame(exception, thrown);

        verify(absenceRestService).getAbsenceById(absenceUuid);
    }

    @Test
    void getVacationPlans_shouldReturnVacationPlans() {
        Predicate predicate = mock(Predicate.class);
        Pageable pageable = PageRequest.of(0, 10);

        VacationPlanDto vacationPlan = VacationPlanDto.builder()
                .absenceId(absenceUuid)
                .employeeId(employeeUuid)
                .employeeName("John Doe")
                .employeeNumber(1001L)
                .year(2026)
                .maxDays(20)
                .usedDays(5)
                .remainingDays(15)
                .build();

        Page<VacationPlanDto> expectedPage = new PageImpl<>(List.of(vacationPlan), pageable, 1);

        when(absenceRestService.searchVacationPlans(predicate, 2026, pageable)).thenReturn(expectedPage);

        Page<VacationPlanDto> result = absenceRestController.getVacationPlans(predicate, 2026, pageable);

        assertSame(expectedPage, result);

        verify(absenceRestService).searchVacationPlans(predicate, 2026, pageable);
    }

    @Test
    void getVacationPlans_shouldReturnEmptyPage() {
        Predicate predicate = mock(Predicate.class);
        Pageable pageable = PageRequest.of(0, 10);

        Page<VacationPlanDto> expectedPage = new PageImpl<>(List.of(), pageable, 0);

        when(absenceRestService.searchVacationPlans(predicate, null, pageable)).thenReturn(expectedPage);

        Page<VacationPlanDto> result = absenceRestController.getVacationPlans(predicate, null, pageable);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());

        verify(absenceRestService).searchVacationPlans(predicate, null, pageable);
    }

    @Test
    void getVacationPlans_shouldPropagateServiceException() {
        Predicate predicate = mock(Predicate.class);
        Pageable pageable = PageRequest.of(0, 10);

        RuntimeException exception = new RuntimeException("Search failed");

        when(absenceRestService.searchVacationPlans(predicate, 2026, pageable)).thenThrow(exception);

        RuntimeException thrown = assertThrows(
                RuntimeException.class, () -> absenceRestController.getVacationPlans(predicate, 2026, pageable));

        assertSame(exception, thrown);

        verify(absenceRestService).searchVacationPlans(predicate, 2026, pageable);
    }

    @Test
    void getVacationBalance_shouldReturnVacationBalance() {
        int year = 2026;

        VacationBalanceDto expectedBalance = VacationBalanceDto.builder()
                .employeeId(employeeUuid)
                .employeeName("John Doe")
                .employeeNumber(1001L)
                .build();

        when(absenceRestService.getVacationBalance(employeeUuid, year)).thenReturn(expectedBalance);

        VacationBalanceDto result = absenceRestController.getVacationBalance(employeeUuid, year);

        assertSame(expectedBalance, result);

        verify(absenceRestService).getVacationBalance(employeeUuid, year);
    }

    @Test
    void getVacationBalance_shouldPropagateNotFoundException() {
        int year = 2026;

        ResourceNotFoundException exception = new ResourceNotFoundException("absence.notFound");

        when(absenceRestService.getVacationBalance(employeeUuid, year)).thenThrow(exception);

        ResourceNotFoundException thrown = assertThrows(
                ResourceNotFoundException.class, () -> absenceRestController.getVacationBalance(employeeUuid, year));

        assertSame(exception, thrown);

        verify(absenceRestService).getVacationBalance(employeeUuid, year);
    }

    @Test
    void getVacationBalance_shouldPropagateServiceException() {
        int year = 2025;

        RuntimeException exception = new RuntimeException("Failed to retrieve vacation balance");

        when(absenceRestService.getVacationBalance(employeeUuid, year)).thenThrow(exception);

        RuntimeException thrown = assertThrows(
                RuntimeException.class, () -> absenceRestController.getVacationBalance(employeeUuid, year));

        assertSame(exception, thrown);

        verify(absenceRestService).getVacationBalance(employeeUuid, year);
    }

    @Test
    void getVacationBalance_shouldPassRequestedYearToService() {
        int year = 2030;

        VacationBalanceDto expectedBalance = VacationBalanceDto.builder()
                .employeeId(employeeUuid)
                .employeeName("John Doe")
                .employeeNumber(1001L)
                .build();

        when(absenceRestService.getVacationBalance(employeeUuid, year)).thenReturn(expectedBalance);

        VacationBalanceDto result = absenceRestController.getVacationBalance(employeeUuid, year);

        assertSame(expectedBalance, result);

        verify(absenceRestService).getVacationBalance(employeeUuid, year);
        verifyNoMoreInteractions(absenceRestService);
    }

    @Test
    void updateAbsenceStatus_shouldReturnUpdatedAbsence() {
        when(absenceRestService.updateAbsenceStatus(absenceUuid, updateDto)).thenReturn(absenceDto);

        AbsenceDto result = absenceRestController.updateAbsenceStatus(absenceUuid, updateDto);

        assertSame(absenceDto, result);

        verify(absenceRestService).updateAbsenceStatus(absenceUuid, updateDto);
    }

    @Test
    void updateAbsenceStatus_shouldPropagateServiceException() {
        RuntimeException exception = new RuntimeException("Update failed");

        when(absenceRestService.updateAbsenceStatus(absenceUuid, updateDto)).thenThrow(exception);

        RuntimeException thrown = assertThrows(
                RuntimeException.class, () -> absenceRestController.updateAbsenceStatus(absenceUuid, updateDto));

        assertSame(exception, thrown);

        verify(absenceRestService).updateAbsenceStatus(absenceUuid, updateDto);
    }

    @Test
    void deleteAbsence_shouldReturnDeleteDto() {
        DeleteDto deleteDto = mock(DeleteDto.class);

        when(absenceRestService.deleteAbsence(absenceUuid)).thenReturn(deleteDto);

        DeleteDto result = absenceRestController.deleteAbsence(absenceUuid);

        assertSame(deleteDto, result);

        verify(absenceRestService).deleteAbsence(absenceUuid);
    }

    @Test
    void deleteAbsence_shouldPropagateServiceException() {
        IllegalStateException exception = new IllegalStateException("absence.alreadyInactive");

        when(absenceRestService.deleteAbsence(absenceUuid)).thenThrow(exception);

        IllegalStateException thrown =
                assertThrows(IllegalStateException.class, () -> absenceRestController.deleteAbsence(absenceUuid));

        assertSame(exception, thrown);

        verify(absenceRestService).deleteAbsence(absenceUuid);
    }

    @Test
    void customize_shouldConfigureBindings() {
        QuerydslBindings bindings = new QuerydslBindings();

        assertDoesNotThrow(() -> binder.customize(bindings, QAbsence.absence));
    }

    @Test
    void updateMaxDays_shouldReturnUpdatedAbsenceUuid() {
        int maxDays = 30;

        when(absenceRestService.updateMaxDays(absenceUuid, maxDays))
                .thenReturn(absenceUuid);

        UUID result = absenceRestController.updateMaxDays(absenceUuid, maxDays);

        assertEquals(absenceUuid, result);

        verify(absenceRestService).updateMaxDays(absenceUuid, maxDays);
    }

    @Test
    void updateMaxDays_shouldPropagateServiceException() {
        int maxDays = 30;
        RuntimeException exception = new RuntimeException("Update max days failed");

        when(absenceRestService.updateMaxDays(absenceUuid, maxDays))
                .thenThrow(exception);

        RuntimeException thrown = assertThrows(
                RuntimeException.class,
                () -> absenceRestController.updateMaxDays(absenceUuid, maxDays));

        assertSame(exception, thrown);

        verify(absenceRestService).updateMaxDays(absenceUuid, maxDays);
    }
}
