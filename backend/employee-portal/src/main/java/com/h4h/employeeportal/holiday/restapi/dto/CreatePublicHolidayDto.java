package com.h4h.employeeportal.holiday.restapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class CreatePublicHolidayDto {

    @NotBlank
    @Pattern(regexp = "^[A-Za-z]{2}$")
    private String countryCode;

    @NotNull
    private LocalDate date;

    @NotBlank
    private String name;
}
