package com.h4h.employeeportal.portal;

import com.h4h.employeeportal.holiday.core.repository.PublicHolidayRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
public class WorkingDayService {
    private final PublicHolidayRepository holidays;
    private final PolicyService policy;

    public List<LocalDate> dates(LocalDate from, LocalDate to) {
        if (from == null
                || to == null
                || to.isBefore(from)
                || java.time.temporal.ChronoUnit.DAYS.between(from, to) > 366)
            throw new IllegalArgumentException("Choose a valid vacation period of at most 367 calendar days.");
        Set<LocalDate> excluded = new HashSet<>();
        holidays.findAllByCountryCodeAndDateBetween(policy.get().getCountryCode(), from, to)
                .forEach(h -> excluded.add(h.getDate()));
        return from.datesUntil(to.plusDays(1))
                .filter(d -> d.getDayOfWeek() != DayOfWeek.SATURDAY
                        && d.getDayOfWeek() != DayOfWeek.SUNDAY
                        && !excluded.contains(d))
                .toList();
    }
}
