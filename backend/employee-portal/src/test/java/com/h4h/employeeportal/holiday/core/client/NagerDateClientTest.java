package com.h4h.employeeportal.holiday.core.client;

import com.h4h.employeeportal.holiday.core.config.NagerDateProperties;
import com.h4h.employeeportal.holiday.core.dto.NagerHolidayDto;
import com.h4h.employeeportal.holiday.core.exception.ExternalServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class NagerDateClientTest {

    private MockRestServiceServer mockServer;
    private NagerDateClient nagerDateClient;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder()
                .baseUrl("https://nagerholidays.com");

        mockServer = MockRestServiceServer
                .bindTo(builder)
                .build();

        RestClient restClient = builder.build();

        NagerDateProperties properties = new NagerDateProperties();
        properties.setBaseUrl("https://nagerholidays.com");
        properties.setHolidaysPath(
                "/api/v4/Holidays/{countryCode}/{year}"
        );

        nagerDateClient = new NagerDateClient(
                restClient,
                properties
        );
    }

    @Test
    void getHolidays_shouldReturnHolidays_whenNagerRequestIsSuccessful() {

        String responseBody = """
            [
                {
                    "date": "2027-01-01",
                    "name": "New Year's Day",
                    "countryCode": "MK"
                },
                {
                    "date": "2027-05-01",
                    "name": "Labor Day",
                    "countryCode": "MK"
                }
            ]
            """;

        mockServer.expect(
                        once(),
                        requestTo(
                                "https://nagerholidays.com/api/v4/Holidays/MK/2027"
                        )
                )
                .andExpect(method(HttpMethod.GET))
                .andRespond(
                        withSuccess(
                                responseBody,
                                MediaType.APPLICATION_JSON
                        )
                );

        List<NagerHolidayDto> result =
                nagerDateClient.getHolidays("MK", 2027);

        assertEquals(2, result.size());

        assertEquals(
                LocalDate.of(2027, 1, 1),
                result.get(0).getDate()
        );
        assertEquals(
                "New Year's Day",
                result.get(0).getName()
        );
        assertEquals(
                "MK",
                result.get(0).getCountryCode()
        );

        assertEquals(
                LocalDate.of(2027, 5, 1),
                result.get(1).getDate()
        );

        mockServer.verify();
    }

    @Test
    void getHolidays_shouldReturnEmptyList_whenNagerReturnsEmptyList() {

        mockServer.expect(
                        once(),
                        requestTo(
                                "https://nagerholidays.com/api/v4/Holidays/MK/2027"
                        )
                )
                .andExpect(method(HttpMethod.GET))
                .andRespond(
                        withSuccess(
                                "[]",
                                MediaType.APPLICATION_JSON
                        )
                );

        List<NagerHolidayDto> result =
                nagerDateClient.getHolidays("MK", 2027);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        mockServer.verify();
    }

    @Test
    void getHolidays_shouldReturnEmptyList_whenResponseBodyIsNull() {

        mockServer.expect(
                        once(),
                        requestTo(
                                "https://nagerholidays.com/api/v4/Holidays/MK/2027"
                        )
                )
                .andExpect(method(HttpMethod.GET))
                .andRespond(
                        withStatus(HttpStatus.NO_CONTENT)
                );

        List<NagerHolidayDto> result =
                nagerDateClient.getHolidays("MK", 2027);

        assertNotNull(result);
        assertTrue(result.isEmpty());

        mockServer.verify();
    }

    @Test
    void getHolidays_shouldThrowExternalServiceException_whenNagerRequestFails() {

        mockServer.expect(
                        once(),
                        requestTo(
                                "https://nagerholidays.com/api/v4/Holidays/MK/2027"
                        )
                )
                .andExpect(method(HttpMethod.GET))
                .andRespond(
                        withStatus(HttpStatus.INTERNAL_SERVER_ERROR)
                );

        ExternalServiceException exception = assertThrows(
                ExternalServiceException.class,
                () -> nagerDateClient.getHolidays("MK", 2027)
        );

        assertEquals(
                "Failed to fetch holidays from Nager.Date for country MK and year 2027",
                exception.getMessage()
        );

        assertNotNull(exception.getCause());

        mockServer.verify();
    }
}