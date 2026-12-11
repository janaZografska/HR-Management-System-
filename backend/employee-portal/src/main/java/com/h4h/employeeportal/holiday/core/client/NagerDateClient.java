package com.h4h.employeeportal.holiday.core.client;

import com.h4h.employeeportal.holiday.core.config.NagerDateProperties;
import com.h4h.employeeportal.holiday.core.dto.NagerHolidayDto;
import com.h4h.employeeportal.holiday.core.exception.ExternalServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.client.RestClientException;
import java.util.List;


@Slf4j
@Component
@RequiredArgsConstructor
public class NagerDateClient {

    private final RestClient nagerDateRestClient;
    private final NagerDateProperties nagerDateProperties;

    public List<NagerHolidayDto> getHolidays(String countryCode, int year) {

        try {
            log.info("Calling Nager.Date for country {} and year {}",
                    countryCode, year);

            List<NagerHolidayDto> holidays = nagerDateRestClient
                    .get()
                    .uri(
                            nagerDateProperties.getHolidaysPath(),
                            countryCode,
                            year
                    )
                    .retrieve()
                    .body(new ParameterizedTypeReference<List<NagerHolidayDto>>() {});
            return holidays != null ? holidays : List.of();
        } catch (RestClientException e) {

             throw  new ExternalServiceException(
                  "Failed to fetch holidays from Nager.Date for country "+ countryCode +" and year "+ year,
                  e);
        }
    }

}
