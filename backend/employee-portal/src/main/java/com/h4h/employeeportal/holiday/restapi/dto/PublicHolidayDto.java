package com.h4h.employeeportal.holiday.restapi.dto;

import com.h4h.employeeportal.holiday.core.enumeration.PublicHolidaySourceEnum;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@Builder
public class PublicHolidayDto {

    private UUID uuid;

    private String countryCode;

    private LocalDate date;

    private String name;

    private PublicHolidaySourceEnum source;
}