package com.h4h.employeeportal.employee.restapi.api;

import com.h4h.employeeportal.employee.core.enumeration.EmployeeStatusEnum;
import com.h4h.employeeportal.employee.restapi.dto.EmployeeDetailsDto;
import com.h4h.employeeportal.employee.restapi.dto.EmployeeDto;
import com.h4h.employeeportal.employee.restapi.dto.EmployeeListDto;
import com.h4h.employeeportal.employee.restapi.dto.create.CreateEmployeeDto;
import com.h4h.employeeportal.employee.restapi.dto.update.UpdateEmployeeDto;
import com.h4h.employeeportal.employee.restapi.restservice.EmployeeRestService;
import com.h4h.employeeportal.shared.dto.DeleteDto;
import com.h4h.employeeportal.shared.exception.ResourceNotFoundException;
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
class EmployeeRestControllerTest {

    @Mock
    private EmployeeRestService employeeRestService;

    @InjectMocks
    private EmployeeRestController employeeRestController;

    private UUID employeeUuid;

    @BeforeEach
    void setUp() {
        employeeUuid = UUID.randomUUID();
    }

    @Test
    void createEmployee_shouldReturnCreatedEmployee() {
        CreateEmployeeDto createDto = new CreateEmployeeDto();
        EmployeeDto expectedDto = new EmployeeDto();

        when(employeeRestService.createEmployee(createDto)).thenReturn(expectedDto);

        EmployeeDto result = employeeRestController.createEmployee(createDto);

        assertSame(expectedDto, result);

        verify(employeeRestService).createEmployee(createDto);
    }

    @Test
    void createEmployee_shouldPropagateServiceException() {
        CreateEmployeeDto createDto = new CreateEmployeeDto();

        ResourceNotFoundException exception = new ResourceNotFoundException("employee.notFound");

        when(employeeRestService.createEmployee(createDto)).thenThrow(exception);

        ResourceNotFoundException thrown =
                assertThrows(ResourceNotFoundException.class, () -> employeeRestController.createEmployee(createDto));

        assertSame(exception, thrown);

        verify(employeeRestService).createEmployee(createDto);
    }

    @Test
    void getAllEmployees_shouldReturnEmployees() {
        List<EmployeeListDto> expectedEmployees = List.of(new EmployeeListDto(), new EmployeeListDto());

        when(employeeRestService.getAllEmployees()).thenReturn(expectedEmployees);

        List<EmployeeListDto> result = employeeRestController.getAllEmployees();

        assertSame(expectedEmployees, result);

        verify(employeeRestService).getAllEmployees();
    }

    @Test
    void getAllEmployees_shouldPropagateServiceException() {
        ResourceNotFoundException exception = new ResourceNotFoundException("employee.notFound");

        when(employeeRestService.getAllEmployees()).thenThrow(exception);

        ResourceNotFoundException thrown =
                assertThrows(ResourceNotFoundException.class, () -> employeeRestController.getAllEmployees());

        assertSame(exception, thrown);

        verify(employeeRestService).getAllEmployees();
    }

    @Test
    void searchEmployees_shouldReturnPaginatedEmployees() {
        Pageable pageable = PageRequest.of(0, 2);

        EmployeeListDto firstEmployee = new EmployeeListDto();
        EmployeeListDto secondEmployee = new EmployeeListDto();

        Page<EmployeeListDto> expectedPage = new PageImpl<>(List.of(firstEmployee, secondEmployee), pageable, 5);

        when(employeeRestService.searchEmployees("John", EmployeeStatusEnum.ACTIVE, pageable))
                .thenReturn(expectedPage);

        Page<EmployeeListDto> result =
                employeeRestController.searchEmployees("John", EmployeeStatusEnum.ACTIVE, pageable);

        assertAll(
                () -> assertSame(expectedPage, result),
                () -> assertEquals(2, result.getContent().size()),
                () -> assertEquals(5, result.getTotalElements()),
                () -> assertEquals(0, result.getNumber()),
                () -> assertEquals(2, result.getSize()));

        verify(employeeRestService).searchEmployees("John", EmployeeStatusEnum.ACTIVE, pageable);
    }

    @Test
    void searchEmployees_shouldPassNullQueryAndStatus() {
        Pageable pageable = PageRequest.of(0, 10);

        Page<EmployeeListDto> expectedPage = new PageImpl<>(List.of(new EmployeeListDto()), pageable, 1);

        when(employeeRestService.searchEmployees(null, null, pageable)).thenReturn(expectedPage);

        Page<EmployeeListDto> result = employeeRestController.searchEmployees(null, null, pageable);

        assertSame(expectedPage, result);

        verify(employeeRestService).searchEmployees(null, null, pageable);
    }

    @Test
    void searchEmployees_shouldPassPaginationParametersCorrectly() {
        Pageable pageable = PageRequest.of(2, 5);

        Page<EmployeeListDto> expectedPage =
                new PageImpl<>(List.of(new EmployeeListDto(), new EmployeeListDto()), pageable, 12);

        when(employeeRestService.searchEmployees("100", EmployeeStatusEnum.ACTIVE, pageable))
                .thenReturn(expectedPage);

        Page<EmployeeListDto> result =
                employeeRestController.searchEmployees("100", EmployeeStatusEnum.ACTIVE, pageable);

        assertAll(
                () -> assertSame(expectedPage, result),
                () -> assertEquals(2, result.getNumber()),
                () -> assertEquals(5, result.getSize()),
                () -> assertEquals(12, result.getTotalElements()),
                () -> assertEquals(2, result.getContent().size()));

        verify(employeeRestService).searchEmployees("100", EmployeeStatusEnum.ACTIVE, pageable);
    }

    @Test
    void searchEmployees_shouldReturnEmptyPageWhenNoEmployeesMatch() {
        Pageable pageable = PageRequest.of(0, 10);

        Page<EmployeeListDto> expectedPage = new PageImpl<>(List.of(), pageable, 0);

        when(employeeRestService.searchEmployees("NonExisting", null, pageable)).thenReturn(expectedPage);

        Page<EmployeeListDto> result = employeeRestController.searchEmployees("NonExisting", null, pageable);

        assertAll(
                () -> assertNotNull(result),
                () -> assertTrue(result.getContent().isEmpty()),
                () -> assertEquals(0, result.getTotalElements()));

        verify(employeeRestService).searchEmployees("NonExisting", null, pageable);
    }

    @Test
    void searchEmployees_shouldPropagateServiceException() {
        Pageable pageable = PageRequest.of(0, 10);

        ResourceNotFoundException exception = new ResourceNotFoundException("employee.notFound");

        when(employeeRestService.searchEmployees("John", EmployeeStatusEnum.ACTIVE, pageable))
                .thenThrow(exception);

        ResourceNotFoundException thrown = assertThrows(
                ResourceNotFoundException.class,
                () -> employeeRestController.searchEmployees("John", EmployeeStatusEnum.ACTIVE, pageable));

        assertSame(exception, thrown);

        verify(employeeRestService).searchEmployees("John", EmployeeStatusEnum.ACTIVE, pageable);
    }

    @Test
    void getEmployeeById_shouldReturnEmployee() {
        EmployeeDetailsDto expectedDto = new EmployeeDetailsDto();

        when(employeeRestService.getEmployeeById(employeeUuid)).thenReturn(expectedDto);

        EmployeeDetailsDto result = employeeRestController.getEmployeeById(employeeUuid);

        assertSame(expectedDto, result);

        verify(employeeRestService).getEmployeeById(employeeUuid);
    }

    @Test
    void getEmployeeById_shouldPropagateServiceException() {
        ResourceNotFoundException exception = new ResourceNotFoundException("employee.notFound");

        when(employeeRestService.getEmployeeById(employeeUuid)).thenThrow(exception);

        ResourceNotFoundException thrown = assertThrows(
                ResourceNotFoundException.class, () -> employeeRestController.getEmployeeById(employeeUuid));

        assertSame(exception, thrown);

        verify(employeeRestService).getEmployeeById(employeeUuid);
    }

    @Test
    void updateEmployee_shouldReturnUpdatedEmployee() {
        UpdateEmployeeDto updateDto = new UpdateEmployeeDto();

        EmployeeDto expectedDto = new EmployeeDto();

        when(employeeRestService.updateEmployee(employeeUuid, updateDto)).thenReturn(expectedDto);

        EmployeeDto result = employeeRestController.updateEmployee(employeeUuid, updateDto);

        assertSame(expectedDto, result);

        verify(employeeRestService).updateEmployee(employeeUuid, updateDto);
    }

    @Test
    void updateEmployee_shouldPropagateServiceException() {
        UpdateEmployeeDto updateDto = new UpdateEmployeeDto();

        ResourceNotFoundException exception = new ResourceNotFoundException("employee.notFound");

        when(employeeRestService.updateEmployee(employeeUuid, updateDto)).thenThrow(exception);

        ResourceNotFoundException thrown = assertThrows(
                ResourceNotFoundException.class, () -> employeeRestController.updateEmployee(employeeUuid, updateDto));

        assertSame(exception, thrown);

        verify(employeeRestService).updateEmployee(employeeUuid, updateDto);
    }

    @Test
    void deleteEmployee_shouldReturnDeleteDto() {
        DeleteDto expectedDto = new DeleteDto();

        when(employeeRestService.deleteEmployee(employeeUuid)).thenReturn(expectedDto);

        DeleteDto result = employeeRestController.deleteEmployee(employeeUuid);

        assertSame(expectedDto, result);

        verify(employeeRestService).deleteEmployee(employeeUuid);
    }

    @Test
    void deleteEmployee_shouldPropagateServiceException() {
        ResourceNotFoundException exception = new ResourceNotFoundException("employee.notFound");

        when(employeeRestService.deleteEmployee(employeeUuid)).thenThrow(exception);

        ResourceNotFoundException thrown = assertThrows(
                ResourceNotFoundException.class, () -> employeeRestController.deleteEmployee(employeeUuid));

        assertSame(exception, thrown);

        verify(employeeRestService).deleteEmployee(employeeUuid);
    }
}
