package com.h4h.employeeportal.absence.restapi.mapper;

import com.h4h.employeeportal.absence.core.enumeration.AbsenceStatusEnum;
import com.h4h.employeeportal.absence.core.model.Absence;
import com.h4h.employeeportal.absence.restapi.dto.AbsenceDto;
import com.h4h.employeeportal.absence.restapi.dto.update.UpdateAbsenceDto;
import com.h4h.employeeportal.shared.dto.DeleteDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AbsenceMapperTest {

    private AbsenceMapper absenceMapper;
    private UUID absenceUuid;
    private UUID employeeUuid;
    private Absence absence;

    @BeforeEach
    void setUp() {
        absenceMapper = new AbsenceMapperImpl();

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

    @Test
    void toDto_shouldMapAllFields() {
        AbsenceDto result = absenceMapper.toDto(absence);

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(absenceUuid, result.getId()),
                () -> assertEquals(2026, result.getYear()),
                () -> assertEquals(25, result.getMaxDays()),
                () -> assertEquals(5, result.getUsedDays()),
                () -> assertEquals(AbsenceStatusEnum.ACTIVE, result.getAbsenceStatus()),
                () -> assertEquals(LocalDate.of(2026, 1, 1), result.getValidFrom()),
                () -> assertEquals(LocalDate.of(2027, 6, 30), result.getValidTo()),
                () -> assertEquals(employeeUuid, result.getEmployeeId()));
    }

    @Test
    void toDto_shouldReturnNullWhenEntityIsNull() {
        assertNull(absenceMapper.toDto(null));
    }

    @Test
    void toDto_shouldMapNullValues() {
        Absence emptyAbsence = createAbsence(null, null, null, null, null, null, null);

        AbsenceDto result = absenceMapper.toDto(emptyAbsence);

        assertAll(
                () -> assertNotNull(result),
                () -> assertNull(result.getId()),
                () -> assertNull(result.getYear()),
                () -> assertNull(result.getMaxDays()),
                () -> assertNull(result.getUsedDays()),
                () -> assertNull(result.getAbsenceStatus()),
                () -> assertNull(result.getValidFrom()),
                () -> assertNull(result.getValidTo()),
                () -> assertNull(result.getEmployeeId()));
    }

    @Test
    void toEntityUpdate_shouldMapAbsenceStatus() {
        UpdateAbsenceDto dto = UpdateAbsenceDto.builder()
                .absenceStatus(AbsenceStatusEnum.INACTIVE)
                .build();

        Absence result = absenceMapper.toEntityUpdate(dto);

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(AbsenceStatusEnum.INACTIVE, result.getAbsenceStatus()),
                () -> assertNull(result.getUuid()),
                () -> assertNull(result.getMaxDays()),
                () -> assertNull(result.getUsedDays()),
                () -> assertNull(result.getValidFrom()),
                () -> assertNull(result.getValidTo()),
                () -> assertNull(result.getEmployeeUuid()));
    }

    @Test
    void toEntityUpdate_shouldMapNullStatus() {
        UpdateAbsenceDto dto = UpdateAbsenceDto.builder().absenceStatus(null).build();

        Absence result = absenceMapper.toEntityUpdate(dto);

        assertAll(() -> assertNotNull(result), () -> assertNull(result.getAbsenceStatus()));
    }

    @Test
    void toEntityUpdate_shouldReturnNullWhenDtoIsNull() {
        assertNull(absenceMapper.toEntityUpdate(null));
    }

    @Test
    void toDeletedDto_shouldMapUuid() {
        DeleteDto result = absenceMapper.toDeletedDto(absenceUuid);

        assertAll(() -> assertNotNull(result), () -> assertEquals(absenceUuid, result.getUuid()));
    }

    @Test
    void toDeletedDto_shouldReturnNullWhenUuidIsNull() {
        assertNull(absenceMapper.toDeletedDto(null));
    }

    @Test
    void toDtoList_shouldMapAllAbsences() {
        UUID secondAbsenceUuid = UUID.randomUUID();
        UUID secondEmployeeUuid = UUID.randomUUID();

        Absence secondAbsence = createAbsence(
                secondAbsenceUuid,
                22,
                7,
                AbsenceStatusEnum.INACTIVE,
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2026, 6, 30),
                secondEmployeeUuid);

        List<AbsenceDto> result = absenceMapper.toDtoList(List.of(absence, secondAbsence));

        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(2, result.size()),
                () -> assertEquals(absenceUuid, result.get(0).getId()),
                () -> assertEquals(employeeUuid, result.get(0).getEmployeeId()),
                () -> assertEquals(secondAbsenceUuid, result.get(1).getId()),
                () -> assertEquals(secondEmployeeUuid, result.get(1).getEmployeeId()),
                () -> assertEquals(AbsenceStatusEnum.INACTIVE, result.get(1).getAbsenceStatus()));
    }

    @Test
    void toDtoList_shouldReturnEmptyListWhenInputIsEmpty() {
        List<AbsenceDto> result = absenceMapper.toDtoList(List.of());

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void toDtoList_shouldReturnNullWhenInputIsNull() {
        assertNull(absenceMapper.toDtoList(null));
    }
}
