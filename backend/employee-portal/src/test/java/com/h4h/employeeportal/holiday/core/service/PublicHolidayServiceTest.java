package com.h4h.employeeportal.holiday.core.service;

import com.h4h.employeeportal.shared.exception.OperationNotAllowedException;
import com.h4h.employeeportal.shared.exception.ResourceAlreadyExistsException;
import com.h4h.employeeportal.shared.exception.ResourceNotFoundException;
import com.h4h.employeeportal.holiday.core.client.NagerDateClient;
import com.h4h.employeeportal.holiday.core.dto.NagerHolidayDto;
import com.h4h.employeeportal.holiday.core.enumeration.PublicHolidaySourceEnum;
import com.h4h.employeeportal.holiday.core.exception.ExternalServiceException;
import com.h4h.employeeportal.holiday.core.model.PublicHoliday;
import com.h4h.employeeportal.holiday.core.repository.PublicHolidayRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PublicHolidayServiceTest {

    @Mock
    private NagerDateClient nagerDateClient;

    @Mock
    private PublicHolidayRepository publicHolidayRepository;

    @InjectMocks
    private PublicHolidayService publicHolidayService;

    @Test
    void getHolidays_shouldReturnStoredHolidays_whenHolidaysAlreadyExist() {
        String countryCode = "MK";
        int year = 2027;

        LocalDate startDate = LocalDate.of(2027, 1, 1);
        LocalDate endDate = LocalDate.of(2027, 12, 31);

        PublicHoliday storedHoliday = PublicHoliday.builder()
                .countryCode("MK")
                .date(LocalDate.of(2027, 1, 1))
                .name("New Year's Day")
                .source(PublicHolidaySourceEnum.NAGER)
                .build();

        List<PublicHoliday> storedHolidays = List.of(storedHoliday);

        when(publicHolidayRepository.findAllByCountryCodeAndDateBetweenAndSource(
                countryCode,
                startDate,
                endDate,
                PublicHolidaySourceEnum.NAGER
        )).thenReturn(storedHolidays);

        List<PublicHoliday> result =
                publicHolidayService.getHolidays(countryCode, year);

        assertEquals(1, result.size());
        assertEquals(storedHolidays, result);

        verify(nagerDateClient, never())
                .getHolidays(anyString(), anyInt());

        verify(publicHolidayRepository, never())
                .saveAll(anyList());
    }

    @Test
    void getHolidays_shouldFetchFromNagerAndSave_whenHolidaysAreNotStored() {
        String countryCode = "MK";
        int year = 2027;

        LocalDate startDate = LocalDate.of(2027, 1, 1);
        LocalDate endDate = LocalDate.of(2027, 12, 31);

        when(publicHolidayRepository.findAllByCountryCodeAndDateBetweenAndSource(
                countryCode,
                startDate,
                endDate,
                PublicHolidaySourceEnum.NAGER
        )).thenReturn(List.of());

        NagerHolidayDto nagerHoliday = new NagerHolidayDto();
        nagerHoliday.setCountryCode("MK");
        nagerHoliday.setDate(LocalDate.of(2027, 1, 1));
        nagerHoliday.setName("New Year's Day");

        when(nagerDateClient.getHolidays(countryCode, year))
                .thenReturn(List.of(nagerHoliday));

        when(publicHolidayRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        List<PublicHoliday> result =
                publicHolidayService.getHolidays(countryCode, year);

        assertEquals(1, result.size());

        PublicHoliday resultHoliday = result.getFirst();

        assertEquals("MK", resultHoliday.getCountryCode());
        assertEquals(LocalDate.of(2027, 1, 1), resultHoliday.getDate());
        assertEquals("New Year's Day", resultHoliday.getName());
        assertEquals(PublicHolidaySourceEnum.NAGER, resultHoliday.getSource());

        verify(nagerDateClient).getHolidays(countryCode, year);
        verify(publicHolidayRepository).saveAll(anyList());
    }

    @Test
    void getHolidays_shouldReturnEmptyList_whenNagerReturnsNoHolidays() {
        String countryCode = "MK";
        int year = 2027;

        LocalDate startDate = LocalDate.of(2027, 1, 1);
        LocalDate endDate = LocalDate.of(2027, 12, 31);

        when(publicHolidayRepository.findAllByCountryCodeAndDateBetweenAndSource(
                countryCode,
                startDate,
                endDate,
                PublicHolidaySourceEnum.NAGER
        )).thenReturn(List.of());

        when(nagerDateClient.getHolidays(countryCode, year))
                .thenReturn(List.of());

        when(publicHolidayRepository.saveAll(List.of()))
                .thenReturn(List.of());

        List<PublicHoliday> result =
                publicHolidayService.getHolidays(countryCode, year);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        verify(nagerDateClient).getHolidays(countryCode, year);
        verify(publicHolidayRepository).saveAll(List.of());
    }

    @Test
    void getHolidays_shouldPropagateException_whenNagerRequestFails() {
        String countryCode = "MK";
        int year = 2027;

        LocalDate startDate = LocalDate.of(2027, 1, 1);
        LocalDate endDate = LocalDate.of(2027, 12, 31);

        when(publicHolidayRepository.findAllByCountryCodeAndDateBetweenAndSource(
                countryCode,
                startDate,
                endDate,
                PublicHolidaySourceEnum.NAGER
        )).thenReturn(List.of());

        when(nagerDateClient.getHolidays(countryCode, year))
                .thenThrow(new ExternalServiceException(
                        "nager.unavailable",
                        new RuntimeException()
                ));

        assertThrows(
                ExternalServiceException.class,
                () -> publicHolidayService.getHolidays(countryCode, year)
        );

        verify(publicHolidayRepository, never()).saveAll(anyList());
    }

    @Test
    void isHoliday_shouldReturnTrue_whenDateIsHoliday() {
        String countryCode = "MK";
        LocalDate date = LocalDate.of(2027, 1, 1);

        PublicHoliday storedHoliday = PublicHoliday.builder()
                .countryCode(countryCode)
                .date(date)
                .name("New Year's Day")
                .source(PublicHolidaySourceEnum.NAGER)
                .build();

        when(publicHolidayRepository.findAllByCountryCodeAndDateBetweenAndSource(
                countryCode,
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 12, 31),
                PublicHolidaySourceEnum.NAGER
        )).thenReturn(List.of(storedHoliday));

        when(publicHolidayRepository.existsByCountryCodeAndDate(
                countryCode,
                date
        )).thenReturn(true);

        boolean result = publicHolidayService.isHoliday(date, countryCode);

        assertTrue(result);

        verify(nagerDateClient, never())
                .getHolidays(anyString(), anyInt());

        verify(publicHolidayRepository)
                .existsByCountryCodeAndDate(countryCode, date);
    }

    @Test
    void isHoliday_shouldReturnFalse_whenDateIsNotHoliday() {
        String countryCode = "MK";
        LocalDate date = LocalDate.of(2027, 2, 18);

        PublicHoliday storedHoliday = PublicHoliday.builder()
                .countryCode(countryCode)
                .date(LocalDate.of(2027, 1, 1))
                .name("New Year's Day")
                .source(PublicHolidaySourceEnum.NAGER)
                .build();

        when(publicHolidayRepository.findAllByCountryCodeAndDateBetweenAndSource(
                countryCode,
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 12, 31),
                PublicHolidaySourceEnum.NAGER
        )).thenReturn(List.of(storedHoliday));

        when(publicHolidayRepository.existsByCountryCodeAndDate(
                countryCode,
                date
        )).thenReturn(false);

        boolean result = publicHolidayService.isHoliday(date, countryCode);

        assertFalse(result);

        verify(publicHolidayRepository)
                .existsByCountryCodeAndDate(countryCode, date);
    }

    @Test
    void isHoliday_shouldFetchHolidaysBeforeChecking_whenHolidaysAreNotStored() {
        String countryCode = "MK";
        LocalDate date = LocalDate.of(2027, 1, 1);

        when(publicHolidayRepository.findAllByCountryCodeAndDateBetweenAndSource(
                countryCode,
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 12, 31),
                PublicHolidaySourceEnum.NAGER
        )).thenReturn(List.of());

        NagerHolidayDto nagerHoliday = new NagerHolidayDto();
        nagerHoliday.setCountryCode(countryCode);
        nagerHoliday.setDate(date);
        nagerHoliday.setName("New Year's Day");

        when(nagerDateClient.getHolidays(countryCode, 2027))
                .thenReturn(List.of(nagerHoliday));

        when(publicHolidayRepository.saveAll(anyList()))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(publicHolidayRepository.existsByCountryCodeAndDate(
                countryCode,
                date
        )).thenReturn(true);

        boolean result = publicHolidayService.isHoliday(date, countryCode);

        assertTrue(result);

        verify(nagerDateClient)
                .getHolidays(countryCode, 2027);

        verify(publicHolidayRepository)
                .saveAll(anyList());

        verify(publicHolidayRepository)
                .existsByCountryCodeAndDate(countryCode, date);
    }

    @Test
    void isHoliday_shouldReturnTrue_whenDateIsManualHoliday() {
        String countryCode = "MK";
        LocalDate date = LocalDate.of(2027, 6, 15);

        when(publicHolidayRepository.findAllByCountryCodeAndDateBetweenAndSource(
                countryCode,
                LocalDate.of(2027, 1, 1),
                LocalDate.of(2027, 12, 31),
                PublicHolidaySourceEnum.NAGER
        )).thenReturn(List.of());

        when(nagerDateClient.getHolidays(countryCode, 2027))
                .thenReturn(List.of());

        when(publicHolidayRepository.saveAll(anyList()))
                .thenReturn(List.of());

        when(publicHolidayRepository.existsByCountryCodeAndDate(
                countryCode,
                date
        )).thenReturn(true);

        boolean result = publicHolidayService.isHoliday(date, countryCode);

        assertTrue(result);
    }

    @Test
    void createManualHoliday_shouldNormalizeCountryCodeSetManualSourceAndSave() {
        PublicHoliday holiday = PublicHoliday.builder()
                .countryCode(" mk ")
                .date(LocalDate.of(2027, 6, 15))
                .name("Test Holiday")
                .build();

        when(publicHolidayRepository.existsByCountryCodeAndDate(
                "MK",
                holiday.getDate()
        )).thenReturn(false);

        when(publicHolidayRepository.save(any(PublicHoliday.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PublicHoliday result =
                publicHolidayService.createManualHoliday(holiday);

        assertEquals("MK", result.getCountryCode());
        assertEquals(PublicHolidaySourceEnum.MANUAL, result.getSource());
        assertEquals(LocalDate.of(2027, 6, 15), result.getDate());
        assertEquals("Test Holiday", result.getName());

        verify(publicHolidayRepository)
                .existsByCountryCodeAndDate(
                        "MK",
                        LocalDate.of(2027, 6, 15)
                );

        verify(publicHolidayRepository)
                .save(holiday);
    }

    @Test
    void createManualHoliday_shouldThrowException_whenHolidayAlreadyExists() {
        PublicHoliday holiday = PublicHoliday.builder()
                .countryCode("MK")
                .date(LocalDate.of(2027, 6, 15))
                .name("Duplicate Holiday")
                .build();

        when(publicHolidayRepository.existsByCountryCodeAndDate(
                "MK",
                holiday.getDate()
        )).thenReturn(true);

        ResourceAlreadyExistsException exception = assertThrows(
                ResourceAlreadyExistsException.class,
                () -> publicHolidayService.createManualHoliday(holiday)
        );

        assertEquals(
                "publicHoliday.alreadyExists",
                exception.getMessage()
        );

        verify(publicHolidayRepository, never())
                .save(any(PublicHoliday.class));
    }

    @Test
    void createManualHoliday_shouldConvertCountryCodeToUpperCase() {
        PublicHoliday holiday = PublicHoliday.builder()
                .countryCode("mk")
                .date(LocalDate.of(2027, 7, 10))
                .name("Test Holiday")
                .build();

        when(publicHolidayRepository.existsByCountryCodeAndDate(
                "MK",
                holiday.getDate()
        )).thenReturn(false);

        when(publicHolidayRepository.save(any(PublicHoliday.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PublicHoliday result =
                publicHolidayService.createManualHoliday(holiday);

        assertEquals("MK", result.getCountryCode());
    }

    @Test
    void getPublicHolidays_shouldReturnAllHolidays_whenSourceIsNull() {
        PublicHoliday manualHoliday = PublicHoliday.builder()
                .countryCode("MK")
                .date(LocalDate.of(2027, 6, 15))
                .name("Manual Holiday")
                .source(PublicHolidaySourceEnum.MANUAL)
                .build();

        PublicHoliday nagerHoliday = PublicHoliday.builder()
                .countryCode("MK")
                .date(LocalDate.of(2027, 1, 1))
                .name("New Year's Day")
                .source(PublicHolidaySourceEnum.NAGER)
                .build();

        List<PublicHoliday> holidays =
                List.of(manualHoliday, nagerHoliday);

        when(publicHolidayRepository.findAll())
                .thenReturn(holidays);

        List<PublicHoliday> result =
                publicHolidayService.getPublicHolidays(null);

        assertEquals(2, result.size());
        assertEquals(holidays, result);

        verify(publicHolidayRepository).findAll();
        verify(publicHolidayRepository, never())
                .findAllBySource(any());
    }

    @Test
    void getPublicHolidays_shouldReturnHolidaysFilteredBySource() {
        PublicHoliday manualHoliday = PublicHoliday.builder()
                .countryCode("MK")
                .date(LocalDate.of(2027, 6, 15))
                .name("Manual Holiday")
                .source(PublicHolidaySourceEnum.MANUAL)
                .build();

        List<PublicHoliday> manualHolidays =
                List.of(manualHoliday);

        when(publicHolidayRepository.findAllBySource(
                PublicHolidaySourceEnum.MANUAL
        )).thenReturn(manualHolidays);

        List<PublicHoliday> result =
                publicHolidayService.getPublicHolidays(
                        PublicHolidaySourceEnum.MANUAL
                );

        assertEquals(1, result.size());
        assertEquals(PublicHolidaySourceEnum.MANUAL,
                result.getFirst().getSource());

        verify(publicHolidayRepository)
                .findAllBySource(PublicHolidaySourceEnum.MANUAL);

        verify(publicHolidayRepository, never())
                .findAll();
    }

    @Test
    void deleteManualHoliday_shouldDeleteHoliday_whenHolidayIsManual() {
        UUID uuid = UUID.randomUUID();

        PublicHoliday holiday = PublicHoliday.builder()
                .uuid(uuid)
                .countryCode("MK")
                .date(LocalDate.of(2027, 6, 15))
                .name("Manual Holiday")
                .source(PublicHolidaySourceEnum.MANUAL)
                .build();

        when(publicHolidayRepository.findById(uuid))
                .thenReturn(Optional.of(holiday));

        publicHolidayService.deleteManualHoliday(uuid);

        verify(publicHolidayRepository).findById(uuid);
        verify(publicHolidayRepository).delete(holiday);
    }

    @Test
    void deleteManualHoliday_shouldThrowResourceNotFoundException_whenHolidayDoesNotExist() {
        UUID uuid = UUID.randomUUID();

        when(publicHolidayRepository.findById(uuid))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> publicHolidayService.deleteManualHoliday(uuid)
        );

        assertEquals(
                "publicHoliday.notFound",
                exception.getMessage()
        );

        verify(publicHolidayRepository, never())
                .delete(any(PublicHoliday.class));
    }

    @Test
    void deleteManualHoliday_shouldThrowOperationNotAllowedException_whenHolidayIsNager() {
        UUID uuid = UUID.randomUUID();

        PublicHoliday holiday = PublicHoliday.builder()
                .uuid(uuid)
                .countryCode("MK")
                .date(LocalDate.of(2027, 1, 1))
                .name("New Year's Day")
                .source(PublicHolidaySourceEnum.NAGER)
                .build();

        when(publicHolidayRepository.findById(uuid))
                .thenReturn(Optional.of(holiday));

        OperationNotAllowedException exception = assertThrows(
                OperationNotAllowedException.class,
                () -> publicHolidayService.deleteManualHoliday(uuid)
        );

        assertEquals(
                "publicHoliday.deleteNotAllowed",
                exception.getMessage()
        );

        verify(publicHolidayRepository, never())
                .delete(any(PublicHoliday.class));
    }

    @Test
    void getHolidayById_shouldReturnHoliday_whenHolidayExists() {
        UUID uuid = UUID.randomUUID();

        PublicHoliday holiday = PublicHoliday.builder()
                .uuid(uuid)
                .countryCode("MK")
                .date(LocalDate.of(2027, 1, 1))
                .name("New Year's Day")
                .source(PublicHolidaySourceEnum.NAGER)
                .build();

        when(publicHolidayRepository.findById(uuid))
                .thenReturn(Optional.of(holiday));

        PublicHoliday result =
                publicHolidayService.getHolidayById(uuid);

        assertEquals(holiday, result);
        verify(publicHolidayRepository).findById(uuid);
    }

    @Test
    void getHolidayById_shouldThrowResourceNotFoundException_whenHolidayDoesNotExist() {
        UUID uuid = UUID.randomUUID();

        when(publicHolidayRepository.findById(uuid))
                .thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> publicHolidayService.getHolidayById(uuid)
        );

        assertEquals(
                "publicHoliday.notFound",
                exception.getMessage()
        );
    }

    @Test
    void updateHoliday_shouldNormalizeCountryCodeSetManualSourceAndSave() {
        UUID uuid = UUID.randomUUID();

        PublicHoliday holiday = PublicHoliday.builder()
                .uuid(uuid)
                .countryCode(" mk ")
                .date(LocalDate.of(2027, 6, 16))
                .name("Updated Holiday")
                .source(PublicHolidaySourceEnum.NAGER)
                .build();

        when(publicHolidayRepository.existsByCountryCodeAndDateAndUuidNot(
                "MK",
                holiday.getDate(),
                uuid
        )).thenReturn(false);

        when(publicHolidayRepository.save(holiday))
                .thenReturn(holiday);

        PublicHoliday result =
                publicHolidayService.updateHoliday(holiday);

        assertEquals("MK", result.getCountryCode());
        assertEquals(PublicHolidaySourceEnum.MANUAL, result.getSource());
        assertEquals("Updated Holiday", result.getName());

        verify(publicHolidayRepository)
                .save(holiday);
    }

    @Test
    void updateHoliday_shouldThrowResourceAlreadyExistsException_whenAnotherHolidayUsesSameDate() {
        UUID uuid = UUID.randomUUID();

        PublicHoliday holiday = PublicHoliday.builder()
                .uuid(uuid)
                .countryCode("MK")
                .date(LocalDate.of(2027, 1, 2))
                .name("Updated Holiday")
                .source(PublicHolidaySourceEnum.MANUAL)
                .build();

        when(publicHolidayRepository.existsByCountryCodeAndDateAndUuidNot(
                "MK",
                holiday.getDate(),
                uuid
        )).thenReturn(true);

        ResourceAlreadyExistsException exception = assertThrows(
                ResourceAlreadyExistsException.class,
                () -> publicHolidayService.updateHoliday(holiday)
        );

        assertEquals(
                "publicHoliday.alreadyExists",
                exception.getMessage()
        );

        verify(publicHolidayRepository, never())
                .save(any(PublicHoliday.class));
    }

    @Test
    void updateHoliday_shouldAllowUpdate_whenSameDateBelongsToSameHoliday() {
        UUID uuid = UUID.randomUUID();

        PublicHoliday holiday = PublicHoliday.builder()
                .uuid(uuid)
                .countryCode("MK")
                .date(LocalDate.of(2027, 1, 2))
                .name("Name Changed")
                .source(PublicHolidaySourceEnum.MANUAL)
                .build();

        when(publicHolidayRepository.existsByCountryCodeAndDateAndUuidNot(
                "MK",
                holiday.getDate(),
                uuid
        )).thenReturn(false);

        when(publicHolidayRepository.save(holiday))
                .thenReturn(holiday);

        PublicHoliday result =
                publicHolidayService.updateHoliday(holiday);

        assertEquals("Name Changed", result.getName());

        verify(publicHolidayRepository).save(holiday);
    }

}