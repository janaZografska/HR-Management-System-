package com.h4h.employeeportal.holiday.restapi.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.h4h.employeeportal.shared.exception.GlobalExceptionHandler;
import com.h4h.employeeportal.shared.exception.OperationNotAllowedException;
import com.h4h.employeeportal.shared.exception.ResourceAlreadyExistsException;
import com.h4h.employeeportal.shared.exception.ResourceNotFoundException;
import com.h4h.employeeportal.holiday.core.enumeration.PublicHolidaySourceEnum;
import com.h4h.employeeportal.holiday.restapi.dto.PublicHolidayDto;
import com.h4h.employeeportal.holiday.restapi.restservice.PublicHolidayRestService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class PublicHolidayRestControllerTest {

    @Mock
    private PublicHolidayRestService publicHolidayRestService;

    @InjectMocks
    private PublicHolidayRestController publicHolidayRestController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        mockMvc = MockMvcBuilders
                .standaloneSetup(publicHolidayRestController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(
                        new MappingJackson2HttpMessageConverter(objectMapper)
                )
                .build();
    }

    @Test
    void createManualHoliday_shouldReturnCreatedHoliday() throws Exception {
        UUID uuid = UUID.randomUUID();

        PublicHolidayDto responseDto = PublicHolidayDto.builder()
                .uuid(uuid)
                .countryCode("MK")
                .date(LocalDate.of(2027, 6, 15))
                .name("Manual Holiday")
                .source(PublicHolidaySourceEnum.MANUAL)
                .build();

        when(publicHolidayRestService.createManualHoliday(any()))
                .thenReturn(responseDto);

        String requestBody = """
                {
                    "countryCode": "MK",
                    "date": "2027-06-15",
                    "name": "Manual Holiday"
                }
                """;

        mockMvc.perform(post("/holidays")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.uuid").value(uuid.toString()))
                .andExpect(jsonPath("$.countryCode").value("MK"))
                .andExpect(jsonPath("$.date").value("2027-06-15"))
                .andExpect(jsonPath("$.name").value("Manual Holiday"))
                .andExpect(jsonPath("$.source").value("MANUAL"));

        verify(publicHolidayRestService)
                .createManualHoliday(any());
    }

    @Test
    void getPublicHolidays_shouldReturnAllHolidays_whenSourceIsNotProvided()
            throws Exception {

        PublicHolidayDto holiday = PublicHolidayDto.builder()
                .uuid(UUID.randomUUID())
                .countryCode("MK")
                .date(LocalDate.of(2027, 1, 1))
                .name("New Year's Day")
                .source(PublicHolidaySourceEnum.NAGER)
                .build();

        when(publicHolidayRestService.getPublicHolidays(null))
                .thenReturn(List.of(holiday));

        mockMvc.perform(get("/holidays"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].countryCode").value("MK"))
                .andExpect(jsonPath("$[0].date").value("2027-01-01"))
                .andExpect(jsonPath("$[0].source").value("NAGER"));

        verify(publicHolidayRestService)
                .getPublicHolidays(null);
    }

    @Test
    void getPublicHolidays_shouldFilterBySource_whenSourceIsProvided()
            throws Exception {

        PublicHolidayDto holiday = PublicHolidayDto.builder()
                .uuid(UUID.randomUUID())
                .countryCode("MK")
                .date(LocalDate.of(2027, 6, 15))
                .name("Manual Holiday")
                .source(PublicHolidaySourceEnum.MANUAL)
                .build();

        when(publicHolidayRestService.getPublicHolidays(
                PublicHolidaySourceEnum.MANUAL
        )).thenReturn(List.of(holiday));

        mockMvc.perform(get("/holidays")
                        .param("source", "MANUAL"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].source").value("MANUAL"));

        verify(publicHolidayRestService)
                .getPublicHolidays(PublicHolidaySourceEnum.MANUAL);
    }

    @Test
    void deleteManualHoliday_shouldReturnNoContent() throws Exception {
        UUID uuid = UUID.randomUUID();

        mockMvc.perform(delete("/holidays/{uuid}", uuid))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(publicHolidayRestService)
                .deleteManualHoliday(uuid);
    }

    @Test
    void updateHoliday_shouldReturnUpdatedHoliday() throws Exception {
        UUID uuid = UUID.randomUUID();

        PublicHolidayDto responseDto = PublicHolidayDto.builder()
                .uuid(uuid)
                .countryCode("MK")
                .date(LocalDate.of(2027, 6, 16))
                .name("Updated Holiday")
                .source(PublicHolidaySourceEnum.MANUAL)
                .build();

        when(publicHolidayRestService.updateHoliday(
                eq(uuid),
                any()
        )).thenReturn(responseDto);

        String requestBody = """
                {
                    "countryCode": "MK",
                    "date": "2027-06-16",
                    "name": "Updated Holiday"
                }
                """;

        mockMvc.perform(put("/holidays/{uuid}", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.uuid").value(uuid.toString()))
                .andExpect(jsonPath("$.countryCode").value("MK"))
                .andExpect(jsonPath("$.date").value("2027-06-16"))
                .andExpect(jsonPath("$.name").value("Updated Holiday"))
                .andExpect(jsonPath("$.source").value("MANUAL"));

        verify(publicHolidayRestService)
                .updateHoliday(eq(uuid), any());
    }

    @Test
    void createManualHoliday_shouldReturnBadRequest_whenRequestBodyIsInvalid()
            throws Exception {

        String requestBody = """
            {
                "countryCode": "M",
                "date": "2027-06-15",
                "name": ""
            }
            """;

        mockMvc.perform(post("/holidays")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

        verify(publicHolidayRestService, never())
                .createManualHoliday(any());
    }

    @Test
    void updateHoliday_shouldReturnBadRequest_whenRequestBodyIsInvalid()
            throws Exception {

        UUID uuid = UUID.randomUUID();

        String requestBody = """
            {
                "countryCode": "MKD",
                "date": null,
                "name": ""
            }
            """;

        mockMvc.perform(put("/holidays/{uuid}", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest());

        verify(publicHolidayRestService, never())
                .updateHoliday(eq(uuid), any());
    }

    @Test
    void getPublicHolidays_shouldReturnBadRequest_whenSourceIsInvalid()
            throws Exception {

        mockMvc.perform(get("/holidays")
                        .param("source", "INVALID"))
                .andExpect(status().isBadRequest());

        verify(publicHolidayRestService, never())
                .getPublicHolidays(any());
    }

    @Test
    void createManualHoliday_shouldReturnConflict_whenHolidayAlreadyExists()
            throws Exception {

        when(publicHolidayRestService.createManualHoliday(any()))
                .thenThrow(new ResourceAlreadyExistsException(
                        "publicHoliday.alreadyExists"
                ));

        String requestBody = """
            {
                "countryCode": "MK",
                "date": "2027-06-15",
                "name": "Manual Holiday"
            }
            """;

        mockMvc.perform(post("/holidays")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error")
                        .value("publicHoliday.alreadyExists"));
    }

    @Test
    void updateHoliday_shouldReturnNotFound_whenHolidayDoesNotExist()
            throws Exception {

        UUID uuid = UUID.randomUUID();

        when(publicHolidayRestService.updateHoliday(
                eq(uuid),
                any()
        )).thenThrow(new ResourceNotFoundException(
                "publicHoliday.notFound"
        ));

        String requestBody = """
            {
                "countryCode": "MK",
                "date": "2027-06-16",
                "name": "Updated Holiday"
            }
            """;

        mockMvc.perform(put("/holidays/{uuid}", uuid)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error")
                        .value("publicHoliday.notFound"));
    }

    @Test
    void deleteManualHoliday_shouldReturnBadRequest_whenDeleteIsNotAllowed()
            throws Exception {

        UUID uuid = UUID.randomUUID();

        doThrow(new OperationNotAllowedException(
                "publicHoliday.deleteNotAllowed"
        ))
                .when(publicHolidayRestService)
                .deleteManualHoliday(uuid);

        mockMvc.perform(delete("/holidays/{uuid}", uuid))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error")
                        .value("publicHoliday.deleteNotAllowed"));
    }
}