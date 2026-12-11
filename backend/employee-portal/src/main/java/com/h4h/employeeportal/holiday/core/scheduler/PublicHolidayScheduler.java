package com.h4h.employeeportal.holiday.core.scheduler;

import com.h4h.employeeportal.holiday.core.config.PublicHolidayProperties;
import com.h4h.employeeportal.holiday.core.service.PublicHolidayService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Year;

@Slf4j
@Component
@RequiredArgsConstructor
public class PublicHolidayScheduler {

    private final PublicHolidayService publicHolidayService;
    private final com.h4h.employeeportal.portal.PolicyService policy;
    private final PublicHolidayProperties publicHolidayProperties;

    @Scheduled(cron = "${public-holiday.cache-cron}")
    public void loadNextYearHolidays() {

        int nextYear = Year.now().getValue() + 1;

        log.info(
                "Holiday cron triggered for country {} and year {}",
                publicHolidayProperties.getCountryCode(),
                nextYear);

        try {
            publicHolidayService.getHolidays(policy.get().getCountryCode(), nextYear - 1);
            publicHolidayService.getHolidays(policy.get().getCountryCode(), nextYear);
        } catch (RuntimeException ex) {
            log.warn("Holiday synchronization failed; saved holidays remain available: {}", ex.getMessage());
        }
    }
}
