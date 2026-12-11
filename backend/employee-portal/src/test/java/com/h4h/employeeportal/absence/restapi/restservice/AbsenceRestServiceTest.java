package com.h4h.employeeportal.absence.restapi.restservice;

import com.h4h.employeeportal.absence.core.model.Absence;
import com.h4h.employeeportal.absence.core.service.AbsenceService;
import com.h4h.employeeportal.absence.restapi.dto.AbsenceDto;
import com.h4h.employeeportal.absence.restapi.dto.VacationBalanceDto;
import com.h4h.employeeportal.absence.restapi.dto.VacationPlanDto;
import com.h4h.employeeportal.absence.restapi.dto.create.CreateAbsenceDto;
import com.h4h.employeeportal.absence.restapi.dto.update.UpdateAbsenceDto;
import com.h4h.employeeportal.absence.restapi.mapper.AbsenceMapper;
import com.h4h.employeeportal.employee.core.enumeration.EmployeePositionEnum;
import com.h4h.employeeportal.employee.core.model.Employee;
import com.h4h.employeeportal.employee.core.model.EmployeeInfo;
import com.h4h.employeeportal.employee.core.service.EmployeeInfoService;
import com.h4h.employeeportal.employee.core.service.EmployeeService;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbsenceRestServiceTest {

    @Mock
    private AbsenceService absenceService;

    @Mock
    private AbsenceMapper absenceMapper;

    @Mock
    private EmployeeService employeeService;

    @Mock
    private EmployeeInfoService employeeInfoService;

    @InjectMocks
    private AbsenceRestService absenceRestService;

    private UUID absenceUuid;
    private UUID employeeUuid;

    private Absence absence;
    private Absence mappedAbsence;
    private AbsenceDto absenceDto;
    private CreateAbsenceDto createDto;
    private UpdateAbsenceDto updateDto;

    @BeforeEach
    void setUp() {
        absenceUuid = UUID.randomUUID();
        employeeUuid = UUID.randomUUID();

        absence = Absence.builder()
                .uuid(absenceUuid)
                .employeeUuid(employeeUuid)
                .maxDays(20)
                .usedDays(5)
                .validFrom(LocalDate.of(2026, 1, 1))
                .validTo(LocalDate.of(2027, 6, 30))
                .build();

        mappedAbsence = Absence.builder()
                .uuid(absenceUuid)
                .employeeUuid(employeeUuid)
                .maxDays(20)
                .usedDays(5)
                .validFrom(LocalDate.of(2026, 1, 1))
                .validTo(LocalDate.of(2027, 6, 30))
                .build();

        absenceDto = new AbsenceDto();
        createDto = new CreateAbsenceDto();
        updateDto = new UpdateAbsenceDto();
    }

    @Test
    void createAbsence_shouldCreateAndReturnDto() {
        createDto.setEmployeeId(employeeUuid);
        createDto.setYear(2026);

        when(absenceService.createAbsence(employeeUuid, 2026)).thenReturn(absence);
        when(absenceMapper.toDto(absence)).thenReturn(absenceDto);

        AbsenceDto result = absenceRestService.createAbsence(createDto);

        assertSame(absenceDto, result);

        verify(absenceService).createAbsence(employeeUuid, 2026);
        verify(absenceMapper).toDto(absence);
    }

    @Test
    void getAllAbsences_shouldReturnMappedDtos() {
        List<Absence> absences = List.of(absence);
        List<AbsenceDto> dtos = List.of(absenceDto);

        when(absenceService.getAllAbsences()).thenReturn(absences);
        when(absenceMapper.toDtoList(absences)).thenReturn(dtos);

        List<AbsenceDto> result = absenceRestService.getAllAbsences();

        assertSame(dtos, result);

        verify(absenceService).getAllAbsences();
        verify(absenceMapper).toDtoList(absences);
    }

    @Test
    void getAbsenceById_shouldReturnMappedDto() {
        when(absenceService.getActiveAbsenceById(absenceUuid)).thenReturn(absence);
        when(absenceMapper.toDto(absence)).thenReturn(absenceDto);

        AbsenceDto result = absenceRestService.getAbsenceById(absenceUuid);

        assertSame(absenceDto, result);

        verify(absenceService).getActiveAbsenceById(absenceUuid);
        verify(absenceMapper).toDto(absence);
    }

    @Test
    void updateAbsenceStatus_shouldUpdateAndReturnDto() {
        when(absenceMapper.toEntityUpdate(updateDto)).thenReturn(mappedAbsence);
        when(absenceService.updateAbsenceStatus(absenceUuid, mappedAbsence)).thenReturn(absence);
        when(absenceMapper.toDto(absence)).thenReturn(absenceDto);

        AbsenceDto result = absenceRestService.updateAbsenceStatus(absenceUuid, updateDto);

        assertSame(absenceDto, result);

        verify(absenceMapper).toEntityUpdate(updateDto);
        verify(absenceService).updateAbsenceStatus(absenceUuid, mappedAbsence);
        verify(absenceMapper).toDto(absence);
    }

    @Test
    void deleteAbsence_shouldReturnDeletedDto() {
        DeleteDto deleteDto = new DeleteDto();

        when(absenceService.deleteAbsence(absenceUuid)).thenReturn(absenceUuid);
        when(absenceMapper.toDeletedDto(absenceUuid)).thenReturn(deleteDto);

        DeleteDto result = absenceRestService.deleteAbsence(absenceUuid);

        assertSame(deleteDto, result);

        verify(absenceService).deleteAbsence(absenceUuid);
        verify(absenceMapper).toDeletedDto(absenceUuid);
    }

    @Test
    void searchVacationPlans_shouldReturnPageFromService() {
        Predicate predicate = mock(Predicate.class);
        Pageable pageable = PageRequest.of(0, 10);

        VacationPlanDto vacationPlan = VacationPlanDto.builder()
                .absenceId(absenceUuid)
                .employeeId(employeeUuid)
                .employeeName("John Doe")
                .employeeNumber(1001L)
                .year(2026)
                .maxDays(25)
                .usedDays(5)
                .remainingDays(20)
                .build();

        Page<VacationPlanDto> expectedPage = new PageImpl<>(List.of(vacationPlan), pageable, 1);

        when(absenceService.searchVacationPlans(predicate, 2026, pageable)).thenReturn(expectedPage);

        Page<VacationPlanDto> result = absenceRestService.searchVacationPlans(predicate, 2026, pageable);

        assertSame(expectedPage, result);

        verify(absenceService).searchVacationPlans(predicate, 2026, pageable);
    }

    @Test
    void searchVacationPlans_shouldReturnEmptyPage() {
        Predicate predicate = mock(Predicate.class);
        Pageable pageable = PageRequest.of(0, 10);

        Page<VacationPlanDto> expectedPage = new PageImpl<>(List.of(), pageable, 0);

        when(absenceService.searchVacationPlans(predicate, null, pageable)).thenReturn(expectedPage);

        Page<VacationPlanDto> result = absenceRestService.searchVacationPlans(predicate, null, pageable);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(0, result.getTotalElements());

        verify(absenceService).searchVacationPlans(predicate, null, pageable);
    }

    @Test
    void searchVacationPlans_shouldPropagateServiceException() {
        Predicate predicate = mock(Predicate.class);
        Pageable pageable = PageRequest.of(0, 10);

        RuntimeException exception = new RuntimeException("Search failed");

        when(absenceService.searchVacationPlans(predicate, 2026, pageable)).thenThrow(exception);

        RuntimeException result = assertThrows(
                RuntimeException.class, () -> absenceRestService.searchVacationPlans(predicate, 2026, pageable));

        assertSame(exception, result);

        verify(absenceService).searchVacationPlans(predicate, 2026, pageable);
    }

    @Test
    void getVacationBalance_shouldReturnBalanceWithCurrentAndPreviousYear() {
        Employee employee = mock(Employee.class);
        EmployeeInfo employeeInfo = mock(EmployeeInfo.class);

        Absence currentYearAbsence = Absence.builder()
                .uuid(UUID.randomUUID())
                .maxDays(25)
                .usedDays(5)
                .validFrom(LocalDate.of(2026, 1, 1))
                .validTo(LocalDate.of(2027, 6, 30))
                .build();

        Absence previousYearAbsence = Absence.builder()
                .uuid(UUID.randomUUID())
                .maxDays(20)
                .usedDays(8)
                .validFrom(LocalDate.of(2025, 1, 1))
                .validTo(LocalDate.of(2026, 6, 30))
                .build();

        when(employeeService.getEmployeeById(employeeUuid)).thenReturn(employee);
        when(employeeInfoService.getEmployeeInfoByEmployeeUuid(employeeUuid)).thenReturn(employeeInfo);

        when(employee.getUuid()).thenReturn(employeeUuid);
        when(employee.getFirstName()).thenReturn("John");
        when(employee.getLastName()).thenReturn("Doe");
        when(employee.getEmployeeNumber()).thenReturn(1001L);

        when(employeeInfo.getPosition()).thenReturn(EmployeePositionEnum.BE_DEV);

        when(absenceService.getActiveAbsenceByEmployeeAndYear(employeeUuid, 2026))
                .thenReturn(currentYearAbsence);

        when(absenceService.findActiveAbsenceByEmployeeAndYear(employeeUuid, 2025))
                .thenReturn(Optional.of(previousYearAbsence));

        when(absenceService.calculateRemainingDays(25, 5)).thenReturn(20);
        when(absenceService.calculateRemainingDays(20, 8)).thenReturn(12);

        VacationBalanceDto result = absenceRestService.getVacationBalance(employeeUuid, 2026);

        assertEquals(employeeUuid, result.getEmployeeId());
        assertEquals("John Doe", result.getEmployeeName());
        assertEquals(1001L, result.getEmployeeNumber());
        assertEquals(EmployeePositionEnum.BE_DEV, result.getPosition());

        assertNotNull(result.getCurrentYear());
        assertEquals(2026, result.getCurrentYear().getYear());
        assertEquals(25, result.getCurrentYear().getMaxDays());
        assertEquals(5, result.getCurrentYear().getUsedDays());
        assertEquals(20, result.getCurrentYear().getRemainingDays());

        assertNotNull(result.getPreviousYear());
        assertEquals(2025, result.getPreviousYear().getYear());
        assertEquals(20, result.getPreviousYear().getMaxDays());
        assertEquals(8, result.getPreviousYear().getUsedDays());
        assertEquals(12, result.getPreviousYear().getRemainingDays());

        assertEquals(32, result.getTotalAvailableDays());

        verify(employeeService).getEmployeeById(employeeUuid);
        verify(employeeInfoService).getEmployeeInfoByEmployeeUuid(employeeUuid);
        verify(absenceService).getActiveAbsenceByEmployeeAndYear(employeeUuid, 2026);
        verify(absenceService).findActiveAbsenceByEmployeeAndYear(employeeUuid, 2025);
        verify(absenceService).calculateRemainingDays(25, 5);
        verify(absenceService).calculateRemainingDays(20, 8);
    }

    @Test
    void getVacationBalance_shouldHandleMissingPreviousYear() {
        Employee employee = mock(Employee.class);
        EmployeeInfo employeeInfo = mock(EmployeeInfo.class);

        Absence currentYearAbsence = Absence.builder()
                .uuid(UUID.randomUUID())
                .maxDays(20)
                .usedDays(5)
                .validFrom(LocalDate.of(2026, 1, 1))
                .validTo(LocalDate.of(2027, 6, 30))
                .build();

        when(employeeService.getEmployeeById(employeeUuid)).thenReturn(employee);
        when(employeeInfoService.getEmployeeInfoByEmployeeUuid(employeeUuid)).thenReturn(employeeInfo);

        when(employee.getUuid()).thenReturn(employeeUuid);
        when(employee.getFirstName()).thenReturn("John");
        when(employee.getLastName()).thenReturn("Doe");
        when(employee.getEmployeeNumber()).thenReturn(1001L);

        when(employeeInfo.getPosition()).thenReturn(EmployeePositionEnum.BE_DEV);

        when(absenceService.getActiveAbsenceByEmployeeAndYear(employeeUuid, 2026))
                .thenReturn(currentYearAbsence);

        when(absenceService.findActiveAbsenceByEmployeeAndYear(employeeUuid, 2025))
                .thenReturn(Optional.empty());

        when(absenceService.calculateRemainingDays(20, 5)).thenReturn(15);

        VacationBalanceDto result = absenceRestService.getVacationBalance(employeeUuid, 2026);

        assertNull(result.getPreviousYear());
        assertNotNull(result.getCurrentYear());
        assertEquals(15, result.getCurrentYear().getRemainingDays());
        assertEquals(15, result.getTotalAvailableDays());

        verify(absenceService).findActiveAbsenceByEmployeeAndYear(employeeUuid, 2025);
        verify(absenceService).calculateRemainingDays(20, 5);
    }

    @Test
    void getVacationBalance_shouldReturnZeroRemainingDaysWhenUsedDaysExceedMaxDays() {
        Employee employee = mock(Employee.class);
        EmployeeInfo employeeInfo = mock(EmployeeInfo.class);

        Absence currentYearAbsence = Absence.builder()
                .uuid(UUID.randomUUID())
                .maxDays(20)
                .usedDays(25)
                .validFrom(LocalDate.of(2026, 1, 1))
                .validTo(LocalDate.of(2027, 6, 30))
                .build();

        when(employeeService.getEmployeeById(employeeUuid)).thenReturn(employee);
        when(employeeInfoService.getEmployeeInfoByEmployeeUuid(employeeUuid)).thenReturn(employeeInfo);

        when(employee.getUuid()).thenReturn(employeeUuid);
        when(employee.getFirstName()).thenReturn("John");
        when(employee.getLastName()).thenReturn("Doe");
        when(employee.getEmployeeNumber()).thenReturn(1001L);

        when(employeeInfo.getPosition()).thenReturn(EmployeePositionEnum.BE_DEV);

        when(absenceService.getActiveAbsenceByEmployeeAndYear(employeeUuid, 2026))
                .thenReturn(currentYearAbsence);

        when(absenceService.findActiveAbsenceByEmployeeAndYear(employeeUuid, 2025))
                .thenReturn(Optional.empty());

        when(absenceService.calculateRemainingDays(20, 25)).thenReturn(0);

        VacationBalanceDto result = absenceRestService.getVacationBalance(employeeUuid, 2026);

        assertEquals(0, result.getCurrentYear().getRemainingDays());
        assertEquals(0, result.getTotalAvailableDays());

        verify(absenceService).calculateRemainingDays(20, 25);
    }

    @Test
    void getVacationBalance_shouldHandlePreviousYearWithNoRemainingDays() {
        Employee employee = mock(Employee.class);
        EmployeeInfo employeeInfo = mock(EmployeeInfo.class);

        Absence currentYearAbsence = Absence.builder()
                .uuid(UUID.randomUUID())
                .maxDays(20)
                .usedDays(5)
                .validFrom(LocalDate.of(2026, 1, 1))
                .validTo(LocalDate.of(2027, 6, 30))
                .build();

        Absence previousYearAbsence = Absence.builder()
                .uuid(UUID.randomUUID())
                .maxDays(20)
                .usedDays(20)
                .validFrom(LocalDate.of(2025, 1, 1))
                .validTo(LocalDate.of(2026, 6, 30))
                .build();

        when(employeeService.getEmployeeById(employeeUuid)).thenReturn(employee);
        when(employeeInfoService.getEmployeeInfoByEmployeeUuid(employeeUuid)).thenReturn(employeeInfo);

        when(employee.getUuid()).thenReturn(employeeUuid);
        when(employee.getFirstName()).thenReturn("John");
        when(employee.getLastName()).thenReturn("Doe");
        when(employee.getEmployeeNumber()).thenReturn(1001L);

        when(employeeInfo.getPosition()).thenReturn(EmployeePositionEnum.BE_DEV);

        when(absenceService.getActiveAbsenceByEmployeeAndYear(employeeUuid, 2026))
                .thenReturn(currentYearAbsence);

        when(absenceService.findActiveAbsenceByEmployeeAndYear(employeeUuid, 2025))
                .thenReturn(Optional.of(previousYearAbsence));

        when(absenceService.calculateRemainingDays(20, 5)).thenReturn(15);
        when(absenceService.calculateRemainingDays(20, 20)).thenReturn(0);

        VacationBalanceDto result = absenceRestService.getVacationBalance(employeeUuid, 2026);

        assertEquals(0, result.getPreviousYear().getRemainingDays());
        assertEquals(15, result.getCurrentYear().getRemainingDays());
        assertEquals(15, result.getTotalAvailableDays());

        verify(absenceService).calculateRemainingDays(20, 5);
        verify(absenceService).calculateRemainingDays(20, 20);
    }

    @Test
    void getVacationBalance_shouldPropagateEmployeeServiceException() {
        ResourceNotFoundException exception = new ResourceNotFoundException("Employee not found");

        when(employeeService.getEmployeeById(employeeUuid)).thenThrow(exception);

        ResourceNotFoundException result = assertThrows(
                ResourceNotFoundException.class, () -> absenceRestService.getVacationBalance(employeeUuid, 2026));

        assertSame(exception, result);

        verify(employeeService).getEmployeeById(employeeUuid);
        verifyNoInteractions(employeeInfoService, absenceService, absenceMapper);
    }

    @Test
    void getVacationBalance_shouldPropagateCurrentYearAbsenceException() {
        Employee employee = mock(Employee.class);
        EmployeeInfo employeeInfo = mock(EmployeeInfo.class);

        ResourceNotFoundException exception = new ResourceNotFoundException("Current year absence not found");

        when(employeeService.getEmployeeById(employeeUuid)).thenReturn(employee);
        when(employeeInfoService.getEmployeeInfoByEmployeeUuid(employeeUuid)).thenReturn(employeeInfo);

        when(absenceService.getActiveAbsenceByEmployeeAndYear(employeeUuid, 2026))
                .thenThrow(exception);

        ResourceNotFoundException result = assertThrows(
                ResourceNotFoundException.class, () -> absenceRestService.getVacationBalance(employeeUuid, 2026));

        assertSame(exception, result);

        verify(employeeService).getEmployeeById(employeeUuid);
        verify(employeeInfoService).getEmployeeInfoByEmployeeUuid(employeeUuid);
        verify(absenceService).getActiveAbsenceByEmployeeAndYear(employeeUuid, 2026);

        verify(absenceService, never()).findActiveAbsenceByEmployeeAndYear(any(), anyInt());

        verify(absenceService, never()).calculateRemainingDays(anyInt(), anyInt());
    }

    @Test
    void updateMaxDays_shouldUpdateAndReturnUuid() {
        when(absenceService.updateMaxDays(absenceUuid, 30)).thenReturn(absenceUuid);

        UUID result = absenceRestService.updateMaxDays(absenceUuid, 30);

        assertEquals(absenceUuid, result);

        verify(absenceService).updateMaxDays(absenceUuid, 30);
    }
}
