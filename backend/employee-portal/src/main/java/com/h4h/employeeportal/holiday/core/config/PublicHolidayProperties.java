package com.h4h.employeeportal.holiday.core.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "public-holiday")
public class PublicHolidayProperties {
    private String countryCode;
}
