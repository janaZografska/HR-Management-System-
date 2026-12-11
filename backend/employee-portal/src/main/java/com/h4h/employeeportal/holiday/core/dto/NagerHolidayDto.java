package com.h4h.employeeportal.holiday.core.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class NagerHolidayDto{
    private LocalDate date;
    private String name;
    private String countryCode;
    private Boolean nationalHoliday;
    private java.util.List<String> holidayTypes;
}
