package com.h4h.employeeportal.absence.core.service;

import com.h4h.employeeportal.absence.core.enumeration.AbsenceStatusEnum;
import com.h4h.employeeportal.absence.core.model.Absence;
import com.h4h.employeeportal.absence.core.repository.AbsenceRepository;
import com.h4h.employeeportal.absence.core.service.helper.AbsenceBonusDaysCalculator;
import com.h4h.employeeportal.absence.restapi.dto.VacationPlanDto;
import com.h4h.employeeportal.employee.core.enumeration.EmployeeDegreeEnum;
import com.h4h.employeeportal.employee.core.model.EmployeeInfo;
import com.h4h.employeeportal.employee.core.service.EmployeeInfoService;
import com.h4h.employeeportal.shared.exception.ResourceAlreadyExistsException;
import com.h4h.employeeportal.shared.exception.ResourceNotFoundException;
import com.querydsl.core.types.Expression;
import com.querydsl.core.types.FactoryExpression;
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
import java.time.Period;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AbsenceServiceTest {

    @Mock
    private AbsenceRepository absenceRepository;

    @Mock
    private EmployeeInfoService employeeInfoService;

    @Mock
    private AbsenceBonusDaysCalculator absenceBonusDaysCalculator;

    @Mock
    private JPAQueryFactory queryFactory;

    @InjectMocks
    private AbsenceService absenceService;

    private UUID absenceUuid;
    private UUID employeeUuid;
    private Absence absence;
    private AbsenceBonusDaysCalculator realBonusDaysCalculator;

    @BeforeEach
    void setUp() {
        absenceUuid = UUID.randomUUID();
        employeeUuid = UUID.randomUUID();

        absence = createAbsence(
                absenceUuid,
                25,
                5,
                AbsenceStatusEnum.ACTIVE,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 6, 30),
                employeeUuid);
        realBonusDaysCalculator = new AbsenceBonusDaysCalculator();
    }

    private Absence createAbsence(
            UUID uuid,
            Integer maxDays,
            Integer usedDays,
            AbsenceStatusEnum status,
            LocalDate validFrom,
            LocalDate validTo,
            UUID employeeUuid) {
        return Absence.builder()
                .uuid(uuid)
                .maxDays(maxDays)
                .usedDays(usedDays)
                .absenceStatus(status)
                .validFrom(validFrom)
                .validTo(validTo)
                .employeeUuid(employeeUuid)
                .build();
    }

    @SuppressWarnings("unchecked")
    private JPAQuery<VacationPlanDto> mockVacationPlanQuery() {
        return mock(JPAQuery.class, Answers.RETURNS_SELF);
    }

    @SuppressWarnings("unchecked")
    private JPAQuery<Long> mockCountQuery() {
        return mock(JPAQuery.class, Answers.RETURNS_SELF);
    }

    private void mockQueryFactorySelect(JPAQuery<VacationPlanDto> query, JPAQuery<Long> countQuery) {
        doAnswer(invocation -> {
            Expression<?> expression = invocation.getArgument(0);

            if (expression instanceof FactoryExpression) {
                return query;
            }

            return countQuery;
        })
                .when(queryFactory)
                .select(ArgumentMatchers.<Expression<?>>any());
    }

    @Test
    void createAbsence_shouldCreateAbsenceWithCalculatedMaxDays() {
        EmployeeInfo employeeInfo = mock(EmployeeInfo.class);

        when(absenceRepository.existsByEmployeeUuidAndValidFrom(employeeUuid, LocalDate.of(2026, 1, 1)))
                .thenReturn(false);

        when(employeeInfoService.getEmployeeInfoByEmployeeUuid(employeeUuid)).thenReturn(employeeInfo);

        when(absenceBonusDaysCalculator.calculateBonusDays(employeeInfo, 2026)).thenReturn(5);

        when(absenceRepository.save(any(Absence.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Absence result = absenceService.createAbsence(employeeUuid, 2026);

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(25, result.getMaxDays()),
                () -> assertEquals(0, result.getUsedDays()),
                () -> assertEquals(AbsenceStatusEnum.ACTIVE, result.getAbsenceStatus()),
                () -> assertEquals(LocalDate.of(2026, 1, 1), result.getValidFrom()),
                () -> assertEquals(LocalDate.of(2027, 6, 30), result.getValidTo()),
                () -> assertEquals(employeeUuid, result.getEmployeeUuid()));

        verify(absenceRepository).existsByEmployeeUuidAndValidFrom(employeeUuid, LocalDate.of(2026, 1, 1));

        verify(employeeInfoService).getEmployeeInfoByEmployeeUuid(employeeUuid);

        verify(absenceBonusDaysCalculator).calculateBonusDays(employeeInfo, 2026);

        verify(absenceRepository).save(any(Absence.class));
    }

    @Test
    void createAbsence_shouldThrowWhenAbsenceAlreadyExists() {
        when(absenceRepository.existsByEmployeeUuidAndValidFrom(employeeUuid, LocalDate.of(2026, 1, 1)))
                .thenReturn(true);

        ResourceAlreadyExistsException exception = assertThrows(
                ResourceAlreadyExistsException.class, () -> absenceService.createAbsence(employeeUuid, 2026));

        assertEquals("absence.alreadyExists", exception.getMessage());

        verify(absenceRepository).existsByEmployeeUuidAndValidFrom(employeeUuid, LocalDate.of(2026, 1, 1));

        verifyNoInteractions(employeeInfoService, absenceBonusDaysCalculator);

        verify(absenceRepository, never()).save(any());
    }

    @Test
    void createAbsence_shouldThrowWhenEmployeeStartDateIsNull() {
        EmployeeInfo employeeInfo = mock(EmployeeInfo.class);

        when(absenceRepository.existsByEmployeeUuidAndValidFrom(employeeUuid, LocalDate.of(2026, 1, 1)))
                .thenReturn(false);

        when(employeeInfoService.getEmployeeInfoByEmployeeUuid(employeeUuid)).thenReturn(employeeInfo);

        when(absenceBonusDaysCalculator.calculateBonusDays(employeeInfo, 2026))
                .thenThrow(new IllegalStateException("employee.startDate.required"));

        IllegalStateException exception =
                assertThrows(IllegalStateException.class, () -> absenceService.createAbsence(employeeUuid, 2026));

        assertEquals("employee.startDate.required", exception.getMessage());

        verify(absenceBonusDaysCalculator).calculateBonusDays(employeeInfo, 2026);

        verify(absenceRepository, never()).save(any());
    }

    @Test
    void getAllAbsences_shouldReturnActiveAbsences() {
        Absence secondAbsence = createAbsence(
                UUID.randomUUID(),
                22,
                0,
                AbsenceStatusEnum.ACTIVE,
                LocalDate.of(2026, 1, 1),
                LocalDate.of(2027, 6, 30),
                UUID.randomUUID());

        List<Absence> expectedAbsences = List.of(absence, secondAbsence);

        when(absenceRepository.findAllByAbsenceStatus(AbsenceStatusEnum.ACTIVE)).thenReturn(expectedAbsences);

        List<Absence> result = absenceService.getAllAbsences();

        assertAll(() -> assertSame(expectedAbsences, result), () -> assertEquals(2, result.size()));

        verify(absenceRepository).findAllByAbsenceStatus(AbsenceStatusEnum.ACTIVE);
    }

    @Test
    void getAllAbsences_shouldReturnEmptyListWhenNoActiveAbsencesExist() {
        when(absenceRepository.findAllByAbsenceStatus(AbsenceStatusEnum.ACTIVE)).thenReturn(Collections.emptyList());

        List<Absence> result = absenceService.getAllAbsences();

        assertTrue(result.isEmpty());

        verify(absenceRepository).findAllByAbsenceStatus(AbsenceStatusEnum.ACTIVE);
    }

    @Test
    void getActiveAbsenceById_shouldReturnActiveAbsence() {
        when(absenceRepository.findByUuidAndAbsenceStatus(absenceUuid, AbsenceStatusEnum.ACTIVE))
                .thenReturn(Optional.of(absence));

        Absence result = absenceService.getActiveAbsenceById(absenceUuid);

        assertSame(absence, result);

        verify(absenceRepository).findByUuidAndAbsenceStatus(absenceUuid, AbsenceStatusEnum.ACTIVE);
    }

    @Test
    void getActiveAbsenceById_shouldThrowWhenAbsenceNotFound() {
        when(absenceRepository.findByUuidAndAbsenceStatus(absenceUuid, AbsenceStatusEnum.ACTIVE))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(ResourceNotFoundException.class, () -> absenceService.getActiveAbsenceById(absenceUuid));

        assertEquals("absence.notFound", exception.getMessage());

        verify(absenceRepository).findByUuidAndAbsenceStatus(absenceUuid, AbsenceStatusEnum.ACTIVE);
    }

    @Test
    void getAbsenceById_shouldReturnAbsenceWhenFound() {
        when(absenceRepository.findById(absenceUuid)).thenReturn(Optional.of(absence));

        Absence result = absenceService.getAbsenceById(absenceUuid);

        assertSame(absence, result);

        verify(absenceRepository).findById(absenceUuid);
    }

    @Test
    void getAbsenceById_shouldThrowWhenAbsenceNotFound() {
        when(absenceRepository.findById(absenceUuid)).thenReturn(Optional.empty());

        ResourceNotFoundException exception =
                assertThrows(ResourceNotFoundException.class, () -> absenceService.getAbsenceById(absenceUuid));

        assertEquals("absence.notFound", exception.getMessage());

        verify(absenceRepository).findById(absenceUuid);
    }

    @Test
    void updateAbsenceStatus_shouldUpdateAndReturnAbsence() {
        Absence updatedAbsence =
                Absence.builder().absenceStatus(AbsenceStatusEnum.INACTIVE).build();

        when(absenceRepository.findById(absenceUuid)).thenReturn(Optional.of(absence));

        when(absenceRepository.save(absence)).thenReturn(absence);

        Absence result = absenceService.updateAbsenceStatus(absenceUuid, updatedAbsence);

        assertAll(
                () -> assertSame(absence, result),
                () -> assertEquals(AbsenceStatusEnum.INACTIVE, result.getAbsenceStatus()));

        verify(absenceRepository).findById(absenceUuid);
        verify(absenceRepository).save(absence);
    }

    @Test
    void updateUsedDays_shouldIncreaseUsedDays() {
        when(absenceRepository.findByUuidForUpdate(absenceUuid)).thenReturn(Optional.of(absence));

        when(absenceRepository.save(absence)).thenReturn(absence);

        Absence result = absenceService.updateUsedDays(absenceUuid, 4);

        assertAll(() -> assertSame(absence, result), () -> assertEquals(9, result.getUsedDays()));

        verify(absenceRepository).findByUuidForUpdate(absenceUuid);
        verify(absenceRepository).save(absence);
    }

    @Test
    void updateUsedDays_shouldThrowWhenAbsenceIsInactive() {
        absence.setAbsenceStatus(AbsenceStatusEnum.INACTIVE);

        when(absenceRepository.findByUuidForUpdate(absenceUuid)).thenReturn(Optional.of(absence));

        IllegalStateException exception =
                assertThrows(IllegalStateException.class, () -> absenceService.updateUsedDays(absenceUuid, 4));

        assertEquals("absence.inactive", exception.getMessage());

        verify(absenceRepository, never()).save(any());
    }

    @Test
    void updateUsedDays_shouldThrowWhenAdditionalDaysAreInvalid() {
        when(absenceRepository.findByUuidForUpdate(absenceUuid)).thenReturn(Optional.of(absence));

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> absenceService.updateUsedDays(absenceUuid, 0));

        assertEquals("absence.additionalDays.invalid", exception.getMessage());

        verify(absenceRepository, never()).save(any());
    }

    @Test
    void updateUsedDays_shouldThrowWhenAllowanceIsExceeded() {
        when(absenceRepository.findByUuidForUpdate(absenceUuid)).thenReturn(Optional.of(absence));

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> absenceService.updateUsedDays(absenceUuid, 21));

        assertEquals("absence.insufficientDays", exception.getMessage());

        verify(absenceRepository, never()).save(any());
    }

    @Test
    void deleteAbsence_shouldSetStatusToInactiveAndReturnUuid() {
        when(absenceRepository.findById(absenceUuid)).thenReturn(Optional.of(absence));

        when(absenceRepository.save(absence)).thenReturn(absence);

        UUID result = absenceService.deleteAbsence(absenceUuid);

        assertAll(
                () -> assertEquals(absenceUuid, result),
                () -> assertEquals(AbsenceStatusEnum.INACTIVE, absence.getAbsenceStatus()));

        verify(absenceRepository).findById(absenceUuid);
        verify(absenceRepository).save(absence);
    }

    @Test
    void deleteAbsence_shouldThrowWhenAbsenceIsAlreadyInactive() {
        absence.setAbsenceStatus(AbsenceStatusEnum.INACTIVE);

        when(absenceRepository.findById(absenceUuid)).thenReturn(Optional.of(absence));

        IllegalStateException exception =
                assertThrows(IllegalStateException.class, () -> absenceService.deleteAbsence(absenceUuid));

        assertEquals("absence.alreadyInactive", exception.getMessage());

        verify(absenceRepository, never()).save(any());
    }

    @Test
    void getAbsenceByEmployeeAndYear_shouldReturnAbsence() {
        when(absenceRepository.findByEmployeeUuidAndValidFrom(employeeUuid, LocalDate.of(2026, 1, 1)))
                .thenReturn(Optional.of(absence));

        Absence result = absenceService.getAbsenceByEmployeeAndYear(employeeUuid, 2026);

        assertSame(absence, result);

        verify(absenceRepository).findByEmployeeUuidAndValidFrom(employeeUuid, LocalDate.of(2026, 1, 1));
    }

    @Test
    void getAbsenceByEmployeeAndYear_shouldThrowWhenAbsenceNotFound() {
        when(absenceRepository.findByEmployeeUuidAndValidFrom(employeeUuid, LocalDate.of(2026, 1, 1)))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class, () -> absenceService.getAbsenceByEmployeeAndYear(employeeUuid, 2026));

        assertEquals("absence.notFound", exception.getMessage());
    }

    @Test
    void reverseUsedDays_shouldDecreaseUsedDays() {
        when(absenceRepository.findByUuidForUpdate(absenceUuid)).thenReturn(Optional.of(absence));

        absenceService.reverseUsedDays(absenceUuid, 3);

        assertEquals(2, absence.getUsedDays());

        verify(absenceRepository).findByUuidForUpdate(absenceUuid);
        verify(absenceRepository).save(absence);
    }

    @Test
    void reverseUsedDays_shouldThrowWhenDaysAreInvalid() {
        when(absenceRepository.findByUuidForUpdate(absenceUuid)).thenReturn(Optional.of(absence));

        IllegalArgumentException exception =
                assertThrows(IllegalArgumentException.class, () -> absenceService.reverseUsedDays(absenceUuid, 0));

        assertEquals("absence.days.invalid", exception.getMessage());

        verify(absenceRepository, never()).save(any());
    }

    @Test
    void reverseUsedDays_shouldThrowWhenDaysExceedUsedDays() {
        when(absenceRepository.findByUuidForUpdate(absenceUuid)).thenReturn(Optional.of(absence));

        IllegalStateException exception =
                assertThrows(IllegalStateException.class, () -> absenceService.reverseUsedDays(absenceUuid, 6));

        assertEquals("absence.reverseDays.exceedsUsedDays", exception.getMessage());

        verify(absenceRepository, never()).save(any());
    }

    @Test
    void getAbsenceByIdForUpdate_shouldReturnLockedAbsence() {
        when(absenceRepository.findByUuidForUpdate(absenceUuid)).thenReturn(Optional.of(absence));

        Absence result = absenceService.getAbsenceByIdForUpdate(absenceUuid);

        assertSame(absence, result);

        verify(absenceRepository).findByUuidForUpdate(absenceUuid);
    }

    @Test
    void getAbsenceByIdForUpdate_shouldThrowWhenAbsenceNotFound() {
        when(absenceRepository.findByUuidForUpdate(absenceUuid)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class, () -> absenceService.getAbsenceByIdForUpdate(absenceUuid));

        assertEquals("absence.notFound", exception.getMessage());
    }

    @Test
    void findAbsenceByEmployeeAndYearForUpdate_shouldReturnAbsence() {
        when(absenceRepository.findByEmployeeUuidAndValidFromForUpdate(employeeUuid, LocalDate.of(2025, 1, 1)))
                .thenReturn(Optional.of(absence));

        Optional<Absence> result = absenceService.findAbsenceByEmployeeAndYearForUpdate(employeeUuid, 2025);

        assertAll(() -> assertTrue(result.isPresent()), () -> assertSame(absence, result.get()));

        verify(absenceRepository).findByEmployeeUuidAndValidFromForUpdate(employeeUuid, LocalDate.of(2025, 1, 1));
    }

    @Test
    void searchVacationPlans_shouldReturnVacationPlans() {
        JPAQuery<VacationPlanDto> query = mockVacationPlanQuery();
        JPAQuery<Long> countQuery = mockCountQuery();

        VacationPlanDto firstPlan = VacationPlanDto.builder()
                .absenceId(UUID.randomUUID())
                .employeeId(UUID.randomUUID())
                .employeeName("John Doe")
                .employeeNumber(1001L)
                .year(2026)
                .maxDays(25)
                .usedDays(5)
                .build();

        VacationPlanDto secondPlan = VacationPlanDto.builder()
                .absenceId(UUID.randomUUID())
                .employeeId(UUID.randomUUID())
                .employeeName("Jane Doe")
                .employeeNumber(1002L)
                .year(2026)
                .maxDays(20)
                .usedDays(8)
                .build();

        when(query.fetch()).thenReturn(List.of(firstPlan, secondPlan));

        when(countQuery.fetchOne()).thenReturn(2L);

        mockQueryFactorySelect(query, countQuery);

        Page<VacationPlanDto> result = absenceService.searchVacationPlans(null, 2026, PageRequest.of(0, 10));

        assertAll(
                () -> assertEquals(2, result.getContent().size()),
                () -> assertEquals(2, result.getTotalElements()),
                () -> assertEquals("John Doe", result.getContent().get(0).getEmployeeName()),
                () -> assertEquals("Jane Doe", result.getContent().get(1).getEmployeeName()),
                () -> assertEquals(20, result.getContent().get(0).getRemainingDays()),
                () -> assertEquals(12, result.getContent().get(1).getRemainingDays()));
    }

    @Test
    void searchVacationPlans_shouldReturnEmptyPageWhenNoPlansMatch() {
        JPAQuery<VacationPlanDto> query = mockVacationPlanQuery();
        JPAQuery<Long> countQuery = mockCountQuery();

        when(query.fetch()).thenReturn(Collections.emptyList());
        when(countQuery.fetchOne()).thenReturn(0L);

        mockQueryFactorySelect(query, countQuery);

        Page<VacationPlanDto> result = absenceService.searchVacationPlans(null, 2026, PageRequest.of(0, 10));

        assertTrue(result.getContent().isEmpty());
        assertEquals(0, result.getTotalElements());
    }

    @Test
    void searchVacationPlans_shouldCalculateRemainingDays() {
        JPAQuery<VacationPlanDto> query = mockVacationPlanQuery();
        JPAQuery<Long> countQuery = mockCountQuery();

        VacationPlanDto plan = VacationPlanDto.builder()
                .absenceId(UUID.randomUUID())
                .employeeId(UUID.randomUUID())
                .employeeName("John Doe")
                .employeeNumber(1001L)
                .year(2026)
                .maxDays(25)
                .usedDays(8)
                .build();

        when(query.fetch()).thenReturn(List.of(plan));
        when(countQuery.fetchOne()).thenReturn(1L);

        mockQueryFactorySelect(query, countQuery);

        Page<VacationPlanDto> result = absenceService.searchVacationPlans(null, 2026, PageRequest.of(0, 10));

        assertEquals(17, result.getContent().get(0).getRemainingDays());
    }

    @Test
    void searchVacationPlans_shouldApplyPagination() {
        JPAQuery<VacationPlanDto> query = mockVacationPlanQuery();
        JPAQuery<Long> countQuery = mockCountQuery();

        VacationPlanDto plan = VacationPlanDto.builder()
                .absenceId(UUID.randomUUID())
                .employeeId(UUID.randomUUID())
                .employeeName("John Doe")
                .employeeNumber(1001L)
                .year(2026)
                .maxDays(20)
                .usedDays(5)
                .build();

        when(query.fetch()).thenReturn(List.of(plan));
        when(countQuery.fetchOne()).thenReturn(5L);

        mockQueryFactorySelect(query, countQuery);

        Pageable pageable = PageRequest.of(1, 2);

        Page<VacationPlanDto> result = absenceService.searchVacationPlans(null, 2026, pageable);

        assertAll(
                () -> assertEquals(1, result.getContent().size()),
                () -> assertEquals(5, result.getTotalElements()),
                () -> assertEquals(1, result.getNumber()),
                () -> assertEquals(2, result.getSize()));

        verify(query).offset(2L);
        verify(query).limit(2L);
    }

    @Test
    void searchVacationPlans_shouldAcceptNullYear() {
        JPAQuery<VacationPlanDto> query = mockVacationPlanQuery();
        JPAQuery<Long> countQuery = mockCountQuery();

        VacationPlanDto plan = VacationPlanDto.builder()
                .absenceId(UUID.randomUUID())
                .employeeId(UUID.randomUUID())
                .employeeName("John Doe")
                .employeeNumber(1001L)
                .year(2026)
                .maxDays(20)
                .usedDays(5)
                .build();

        when(query.fetch()).thenReturn(List.of(plan));
        when(countQuery.fetchOne()).thenReturn(1L);

        mockQueryFactorySelect(query, countQuery);

        Page<VacationPlanDto> result = absenceService.searchVacationPlans(null, null, PageRequest.of(0, 10));

        assertAll(
                () -> assertEquals(1, result.getContent().size()),
                () -> assertEquals(1, result.getTotalElements()),
                () -> assertEquals(2026, result.getContent().get(0).getYear()));
    }

    @Test
    void calculateBonusDays_shouldReturnZeroForNoDegreeAndNoPriorExperience() {
        EmployeeInfo employeeInfo = mock(EmployeeInfo.class);

        when(employeeInfo.getStartDate()).thenReturn(LocalDate.of(2026, 1, 1));
        when(employeeInfo.getPriorExperience()).thenReturn(null);
        when(employeeInfo.getDegree()).thenReturn(EmployeeDegreeEnum.NONE);

        when(absenceBonusDaysCalculator.calculateBonusDays(employeeInfo, 2026)).thenCallRealMethod();

        int result = absenceBonusDaysCalculator.calculateBonusDays(employeeInfo, 2026);

        assertEquals(0, result);
    }

    @Test
    void calculateBonusDays_shouldReturnDegreeBonus() {
        EmployeeInfo employeeInfo = mock(EmployeeInfo.class);

        when(employeeInfo.getStartDate()).thenReturn(LocalDate.of(2026, 1, 1));
        when(employeeInfo.getPriorExperience()).thenReturn(null);
        when(employeeInfo.getDegree()).thenReturn(EmployeeDegreeEnum.BACHELORS);

        int result = realBonusDaysCalculator.calculateBonusDays(employeeInfo, 2026);

        assertEquals(1, result);
    }

    @Test
    void calculateBonusDays_shouldReturnMastersDegreeBonus() {
        EmployeeInfo employeeInfo = mock(EmployeeInfo.class);

        when(employeeInfo.getStartDate()).thenReturn(LocalDate.of(2026, 1, 1));
        when(employeeInfo.getPriorExperience()).thenReturn(null);
        when(employeeInfo.getDegree()).thenReturn(EmployeeDegreeEnum.MASTERS);

        int result = realBonusDaysCalculator.calculateBonusDays(employeeInfo, 2026);

        assertEquals(2, result);
    }

    @Test
    void calculateBonusDays_shouldReturnPhdDegreeBonus() {
        EmployeeInfo employeeInfo = mock(EmployeeInfo.class);

        when(employeeInfo.getStartDate()).thenReturn(LocalDate.of(2026, 1, 1));
        when(employeeInfo.getPriorExperience()).thenReturn(null);
        when(employeeInfo.getDegree()).thenReturn(EmployeeDegreeEnum.PHD);

        int result = realBonusDaysCalculator.calculateBonusDays(employeeInfo, 2026);

        assertEquals(3, result);
    }

    @Test
    void calculateBonusDays_shouldCalculateCompanyExperienceBonus() {
        EmployeeInfo employeeInfo = mock(EmployeeInfo.class);

        when(employeeInfo.getStartDate()).thenReturn(LocalDate.of(2021, 1, 1));
        when(employeeInfo.getPriorExperience()).thenReturn(null);
        when(employeeInfo.getDegree()).thenReturn(EmployeeDegreeEnum.NONE);

        int result = realBonusDaysCalculator.calculateBonusDays(employeeInfo, 2026);

        assertEquals(1, result);
    }

    @Test
    void calculateBonusDays_shouldCalculatePriorExperienceBonus() {
        EmployeeInfo employeeInfo = mock(EmployeeInfo.class);

        when(employeeInfo.getStartDate()).thenReturn(LocalDate.of(2026, 1, 1));
        when(employeeInfo.getPriorExperience()).thenReturn(Period.ofYears(5));
        when(employeeInfo.getDegree()).thenReturn(EmployeeDegreeEnum.NONE);

        int result = realBonusDaysCalculator.calculateBonusDays(employeeInfo, 2026);

        assertEquals(1, result);
    }

    @Test
    void calculateBonusDays_shouldCombineCompanyPriorExperienceAndDegreeBonus() {
        EmployeeInfo employeeInfo = mock(EmployeeInfo.class);

        when(employeeInfo.getStartDate()).thenReturn(LocalDate.of(2021, 1, 1));
        when(employeeInfo.getPriorExperience()).thenReturn(Period.ofYears(5));
        when(employeeInfo.getDegree()).thenReturn(EmployeeDegreeEnum.MASTERS);

        int result = realBonusDaysCalculator.calculateBonusDays(employeeInfo, 2026);

        assertEquals(4, result);
    }

    @Test
    void calculateBonusDays_shouldIgnoreFutureCompanyStartDate() {
        EmployeeInfo employeeInfo = mock(EmployeeInfo.class);

        when(employeeInfo.getStartDate()).thenReturn(LocalDate.of(2027, 1, 1));
        when(employeeInfo.getPriorExperience()).thenReturn(null);
        when(employeeInfo.getDegree()).thenReturn(EmployeeDegreeEnum.NONE);

        int result = realBonusDaysCalculator.calculateBonusDays(employeeInfo, 2026);

        assertEquals(0, result);
    }

    @Test
    void calculateBonusDays_shouldThrowWhenStartDateIsNull() {
        EmployeeInfo employeeInfo = mock(EmployeeInfo.class);

        when(employeeInfo.getStartDate()).thenReturn(null);

        IllegalStateException exception = assertThrows(
                IllegalStateException.class, () -> realBonusDaysCalculator.calculateBonusDays(employeeInfo, 2026));

        assertEquals("employee.startDate.required", exception.getMessage());
    }

    @Test
    void calculateBonusDays_shouldIgnoreNegativePriorExperience() {
        EmployeeInfo employeeInfo = mock(EmployeeInfo.class);

        when(employeeInfo.getStartDate()).thenReturn(LocalDate.of(2026, 1, 1));
        when(employeeInfo.getPriorExperience()).thenReturn(Period.ofMonths(-12));
        when(employeeInfo.getDegree()).thenReturn(EmployeeDegreeEnum.NONE);

        int result = realBonusDaysCalculator.calculateBonusDays(employeeInfo, 2026);

        assertEquals(0, result);
    }

    @Test
    void updateMaxDays_shouldUpdateAndReturnUuid() {
        when(absenceRepository.findById(absenceUuid)).thenReturn(Optional.of(absence));

        UUID result = absenceService.updateMaxDays(absenceUuid, 30);

        assertAll(
                () -> assertEquals(absenceUuid, result),
                () -> assertEquals(30, absence.getMaxDays()));

        verify(absenceRepository).findById(absenceUuid);
    }

    @Test
    void updateMaxDays_shouldAllowMaxDaysEqualToUsedDays() {
        when(absenceRepository.findById(absenceUuid)).thenReturn(Optional.of(absence));

        UUID result = absenceService.updateMaxDays(absenceUuid, 5);

        assertAll(
                () -> assertEquals(absenceUuid, result),
                () -> assertEquals(5, absence.getMaxDays()));

        verify(absenceRepository).findById(absenceUuid);
    }

    @Test
    void updateMaxDays_shouldThrowWhenMaxDaysIsLessThanUsedDays() {
        when(absenceRepository.findById(absenceUuid)).thenReturn(Optional.of(absence));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> absenceService.updateMaxDays(absenceUuid, 4));

        assertEquals("absence.maxDays.lessThanUsedDays", exception.getMessage());

        verify(absenceRepository).findById(absenceUuid);
        assertEquals(25, absence.getMaxDays());
    }

    @Test
    void updateMaxDays_shouldThrowWhenMaxDaysIsNegative() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> absenceService.updateMaxDays(absenceUuid, -1));

        assertEquals("absence.maxDays.invalid", exception.getMessage());

        verifyNoInteractions(absenceRepository);
    }

    @Test
    void updateMaxDays_shouldThrowWhenAbsenceNotFound() {
        when(absenceRepository.findById(absenceUuid)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> absenceService.updateMaxDays(absenceUuid, 30));

        assertEquals("absence.notFound", exception.getMessage());

        verify(absenceRepository).findById(absenceUuid);
    }
}
