package com.h4h.employeeportal.holiday.restapi.restservice;

import com.h4h.employeeportal.shared.exception.ResourceAlreadyExistsException;
import com.h4h.employeeportal.holiday.core.enumeration.PublicHolidaySourceEnum;
import com.h4h.employeeportal.holiday.core.model.PublicHoliday;
import com.h4h.employeeportal.holiday.core.service.PublicHolidayService;
import com.h4h.employeeportal.holiday.restapi.dto.CreatePublicHolidayDto;
import com.h4h.employeeportal.holiday.restapi.dto.PublicHolidayDto;
import com.h4h.employeeportal.holiday.restapi.dto.UpdatePublicHolidayDto;
import com.h4h.employeeportal.holiday.restapi.mapper.PublicHolidayMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PublicHolidayRestServiceTest {

    @Mock
    private PublicHolidayService publicHolidayService;

    @Mock
    private PublicHolidayMapper publicHolidayMapper;

    @InjectMocks
    private PublicHolidayRestService publicHolidayRestService;

    @Test
    void createManualHoliday_shouldMapDtoCreateHolidayAndReturnDto() {
        CreatePublicHolidayDto createDto = new CreatePublicHolidayDto();
        createDto.setCountryCode("MK");
        createDto.setDate(LocalDate.of(2027, 6, 15));
        createDto.setName("Manual Holiday");

        PublicHoliday holiday = PublicHoliday.builder()
                .countryCode("MK")
                .date(LocalDate.of(2027, 6, 15))
                .name("Manual Holiday")
                .build();

        PublicHoliday savedHoliday = PublicHoliday.builder()
                .uuid(UUID.randomUUID())
                .countryCode("MK")
                .date(LocalDate.of(2027, 6, 15))
                .name("Manual Holiday")
                .source(PublicHolidaySourceEnum.MANUAL)
                .build();

        PublicHolidayDto resultDto = PublicHolidayDto.builder()
                .uuid(savedHoliday.getUuid())
                .countryCode("MK")
                .date(LocalDate.of(2027, 6, 15))
                .name("Manual Holiday")
                .source(PublicHolidaySourceEnum.MANUAL)
                .build();

        when(publicHolidayMapper.toEntity(createDto))
                .thenReturn(holiday);

        when(publicHolidayService.createManualHoliday(holiday))
                .thenReturn(savedHoliday);

        when(publicHolidayMapper.toDto(savedHoliday))
                .thenReturn(resultDto);

        PublicHolidayDto result =
                publicHolidayRestService.createManualHoliday(createDto);

        assertEquals(resultDto, result);

        verify(publicHolidayMapper).toEntity(createDto);
        verify(publicHolidayService).createManualHoliday(holiday);
        verify(publicHolidayMapper).toDto(savedHoliday);
    }

    @Test
    void getPublicHolidays_shouldReturnMappedHolidays_whenSourceIsProvided() {
        PublicHoliday holiday = PublicHoliday.builder()
                .uuid(UUID.randomUUID())
                .countryCode("MK")
                .date(LocalDate.of(2027, 6, 15))
                .name("Manual Holiday")
                .source(PublicHolidaySourceEnum.MANUAL)
                .build();

        PublicHolidayDto dto = PublicHolidayDto.builder()
                .uuid(holiday.getUuid())
                .countryCode("MK")
                .date(LocalDate.of(2027, 6, 15))
                .name("Manual Holiday")
                .source(PublicHolidaySourceEnum.MANUAL)
                .build();

        List<PublicHoliday> holidays = List.of(holiday);
        List<PublicHolidayDto> dtos = List.of(dto);

        when(publicHolidayService.getPublicHolidays(
                PublicHolidaySourceEnum.MANUAL
        )).thenReturn(holidays);

        when(publicHolidayMapper.toDtoList(holidays))
                .thenReturn(dtos);

        List<PublicHolidayDto> result =
                publicHolidayRestService.getPublicHolidays(
                        PublicHolidaySourceEnum.MANUAL
                );

        assertEquals(dtos, result);

        verify(publicHolidayService)
                .getPublicHolidays(PublicHolidaySourceEnum.MANUAL);

        verify(publicHolidayMapper)
                .toDtoList(holidays);
    }

    @Test
    void getPublicHolidays_shouldReturnAllMappedHolidays_whenSourceIsNull() {
        List<PublicHoliday> holidays = List.of();
        List<PublicHolidayDto> dtos = List.of();

        when(publicHolidayService.getPublicHolidays(null))
                .thenReturn(holidays);

        when(publicHolidayMapper.toDtoList(holidays))
                .thenReturn(dtos);

        List<PublicHolidayDto> result =
                publicHolidayRestService.getPublicHolidays(null);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(publicHolidayService)
                .getPublicHolidays(null);

        verify(publicHolidayMapper)
                .toDtoList(holidays);
    }

    @Test
    void deleteManualHoliday_shouldDelegateDeleteToService() {
        UUID uuid = UUID.randomUUID();

        publicHolidayRestService.deleteManualHoliday(uuid);

        verify(publicHolidayService)
                .deleteManualHoliday(uuid);
    }

    @Test
    void updateHoliday_shouldUpdateExistingHolidayAndReturnMappedDto() {
        UUID uuid = UUID.randomUUID();

        UpdatePublicHolidayDto updateDto = new UpdatePublicHolidayDto();
        updateDto.setCountryCode("MK");
        updateDto.setDate(LocalDate.of(2027, 6, 16));
        updateDto.setName("Updated Holiday");

        PublicHoliday existingHoliday = PublicHoliday.builder()
                .uuid(uuid)
                .countryCode("MK")
                .date(LocalDate.of(2027, 6, 15))
                .name("Old Holiday")
                .source(PublicHolidaySourceEnum.MANUAL)
                .build();

        PublicHolidayDto resultDto = PublicHolidayDto.builder()
                .uuid(uuid)
                .countryCode("MK")
                .date(LocalDate.of(2027, 6, 16))
                .name("Updated Holiday")
                .source(PublicHolidaySourceEnum.MANUAL)
                .build();

        when(publicHolidayService.getHolidayById(uuid))
                .thenReturn(existingHoliday);

        when(publicHolidayService.updateHoliday(existingHoliday))
                .thenReturn(existingHoliday);

        when(publicHolidayMapper.toDto(existingHoliday))
                .thenReturn(resultDto);

        PublicHolidayDto result =
                publicHolidayRestService.updateHoliday(uuid, updateDto);

        assertEquals(resultDto, result);

        verify(publicHolidayService)
                .getHolidayById(uuid);

        verify(publicHolidayMapper)
                .updateEntity(updateDto, existingHoliday);

        verify(publicHolidayService)
                .updateHoliday(existingHoliday);

        verify(publicHolidayMapper)
                .toDto(existingHoliday);
    }

    @Test
    void createManualHoliday_shouldPropagateException_whenHolidayAlreadyExists() {
        CreatePublicHolidayDto createDto = new CreatePublicHolidayDto();

        PublicHoliday holiday = PublicHoliday.builder().build();

        when(publicHolidayMapper.toEntity(createDto))
                .thenReturn(holiday);

        when(publicHolidayService.createManualHoliday(holiday))
                .thenThrow(new ResourceAlreadyExistsException(
                        "publicHoliday.alreadyExists"
                ));

        ResourceAlreadyExistsException exception = assertThrows(
                ResourceAlreadyExistsException.class,
                () -> publicHolidayRestService.createManualHoliday(createDto)
        );

        assertEquals(
                "publicHoliday.alreadyExists",
                exception.getMessage()
        );

        verify(publicHolidayMapper, never())
                .toDto(any());
    }

}