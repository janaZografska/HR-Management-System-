package com.h4h.employeeportal.holiday.restapi.mapper;

import com.h4h.employeeportal.holiday.core.enumeration.PublicHolidaySourceEnum;
import com.h4h.employeeportal.holiday.core.model.PublicHoliday;
import com.h4h.employeeportal.holiday.restapi.dto.CreatePublicHolidayDto;
import com.h4h.employeeportal.holiday.restapi.dto.PublicHolidayDto;
import com.h4h.employeeportal.holiday.restapi.dto.UpdatePublicHolidayDto;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class PublicHolidayMapperTest {

    private final PublicHolidayMapper mapper =
            Mappers.getMapper(PublicHolidayMapper.class);

    @Test
    void toEntity_shouldMapCreateDtoAndIgnoreUuidAndSource() {
        CreatePublicHolidayDto dto = new CreatePublicHolidayDto();
        dto.setCountryCode("MK");
        dto.setDate(LocalDate.of(2027, 6, 15));
        dto.setName("Manual Holiday");

        PublicHoliday result = mapper.toEntity(dto);

        assertEquals("MK", result.getCountryCode());
        assertEquals(LocalDate.of(2027, 6, 15), result.getDate());
        assertEquals("Manual Holiday", result.getName());

        assertNull(result.getUuid());
        assertNull(result.getSource());
    }

    @Test
    void updateEntity_shouldUpdateFieldsAndPreserveUuidAndSource() {
        UUID uuid = UUID.randomUUID();

        PublicHoliday holiday = PublicHoliday.builder()
                .uuid(uuid)
                .countryCode("MK")
                .date(LocalDate.of(2027, 1, 1))
                .name("Old Name")
                .source(PublicHolidaySourceEnum.NAGER)
                .build();

        UpdatePublicHolidayDto dto = new UpdatePublicHolidayDto();
        dto.setCountryCode("MK");
        dto.setDate(LocalDate.of(2027, 1, 2));
        dto.setName("Updated Name");

        mapper.updateEntity(dto, holiday);

        assertEquals(uuid, holiday.getUuid());
        assertEquals(PublicHolidaySourceEnum.NAGER, holiday.getSource());

        assertEquals("MK", holiday.getCountryCode());
        assertEquals(LocalDate.of(2027, 1, 2), holiday.getDate());
        assertEquals("Updated Name", holiday.getName());
    }

    @Test
    void toDto_shouldMapHolidayToDto() {
        UUID uuid = UUID.randomUUID();

        PublicHoliday holiday = PublicHoliday.builder()
                .uuid(uuid)
                .countryCode("MK")
                .date(LocalDate.of(2027, 1, 1))
                .name("New Year's Day")
                .source(PublicHolidaySourceEnum.NAGER)
                .build();

        PublicHolidayDto result = mapper.toDto(holiday);

        assertEquals(uuid, result.getUuid());
        assertEquals("MK", result.getCountryCode());
        assertEquals(LocalDate.of(2027, 1, 1), result.getDate());
        assertEquals("New Year's Day", result.getName());
        assertEquals(PublicHolidaySourceEnum.NAGER, result.getSource());
    }

    @Test
    void toDtoList_shouldMapAllHolidays() {
        PublicHoliday first = PublicHoliday.builder()
                .countryCode("MK")
                .date(LocalDate.of(2027, 1, 1))
                .name("Holiday 1")
                .source(PublicHolidaySourceEnum.NAGER)
                .build();

        PublicHoliday second = PublicHoliday.builder()
                .countryCode("MK")
                .date(LocalDate.of(2027, 6, 15))
                .name("Holiday 2")
                .source(PublicHolidaySourceEnum.MANUAL)
                .build();

        List<PublicHolidayDto> result =
                mapper.toDtoList(List.of(first, second));

        assertEquals(2, result.size());
        assertEquals("Holiday 1", result.get(0).getName());
        assertEquals(PublicHolidaySourceEnum.NAGER,
                result.get(0).getSource());

        assertEquals("Holiday 2", result.get(1).getName());
        assertEquals(PublicHolidaySourceEnum.MANUAL,
                result.get(1).getSource());
    }
}