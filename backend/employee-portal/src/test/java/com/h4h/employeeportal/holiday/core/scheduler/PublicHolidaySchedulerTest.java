package com.h4h.employeeportal.holiday.core.scheduler;

import com.h4h.employeeportal.holiday.core.config.PublicHolidayProperties;
import com.h4h.employeeportal.holiday.core.service.PublicHolidayService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Year;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PublicHolidaySchedulerTest {

    @Mock
    private PublicHolidayService publicHolidayService;

    @Mock
    private PublicHolidayProperties publicHolidayProperties;

    @InjectMocks
    private PublicHolidayScheduler publicHolidayScheduler;

    @Test
    void loadNextYearHolidays_shouldLoadHolidaysForConfiguredCountryAndNextYear() {
        String countryCode = "MK";
        int nextYear = Year.now().getValue() + 1;

        when(publicHolidayProperties.getCountryCode())
                .thenReturn(countryCode);

        publicHolidayScheduler.loadNextYearHolidays();

        verify(publicHolidayService)
                .getHolidays(countryCode, nextYear);
    }
}