package com.h4h.employeeportal.holiday.core.repository;

import com.h4h.employeeportal.holiday.core.enumeration.PublicHolidaySourceEnum;
import com.h4h.employeeportal.holiday.core.model.PublicHoliday;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface PublicHolidayRepository extends JpaRepository<PublicHoliday, UUID> {

    List<PublicHoliday> findAllByCountryCodeAndDateBetweenAndSource(
            String countryCode, LocalDate startDate, LocalDate endDate, PublicHolidaySourceEnum source);

    boolean existsByCountryCodeAndDate(String countryCode, LocalDate date);

    boolean existsByCountryCodeAndDateAndUuidNot(String countryCode, LocalDate date, UUID uuid);

    List<PublicHoliday> findAllByCountryCodeAndDateBetween(String countryCode, LocalDate startDate, LocalDate endDate);

    List<PublicHoliday> findAllBySource(PublicHolidaySourceEnum source);
}
