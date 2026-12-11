package com.h4h.employeeportal.holiday.restapi.api;

import com.h4h.employeeportal.holiday.core.enumeration.PublicHolidaySourceEnum;
import com.h4h.employeeportal.holiday.restapi.dto.CreatePublicHolidayDto;
import com.h4h.employeeportal.holiday.restapi.dto.PublicHolidayDto;
import com.h4h.employeeportal.holiday.restapi.dto.UpdatePublicHolidayDto;
import com.h4h.employeeportal.holiday.restapi.restservice.PublicHolidayRestService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/holidays")
@RequiredArgsConstructor
public class PublicHolidayRestController {

    private final PublicHolidayRestService publicHolidayRestService;

    @PostMapping
    public ResponseEntity<PublicHolidayDto> createManualHoliday(@Valid @RequestBody CreatePublicHolidayDto dto) {

        PublicHolidayDto createdHoliday = publicHolidayRestService.createManualHoliday(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(createdHoliday);
    }

    @GetMapping
    public ResponseEntity<List<PublicHolidayDto>> getPublicHolidays(
            @RequestParam(required = false) PublicHolidaySourceEnum source) {
        return ResponseEntity.ok(publicHolidayRestService.getPublicHolidays(source));
    }

    @DeleteMapping("/{uuid}")
    public ResponseEntity<Void> deleteManualHoliday(@PathVariable UUID uuid) {

        publicHolidayRestService.deleteManualHoliday(uuid);

        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{uuid}")
    public ResponseEntity<PublicHolidayDto> updateHoliday(
            @PathVariable UUID uuid, @Valid @RequestBody UpdatePublicHolidayDto dto) {
        return ResponseEntity.ok(publicHolidayRestService.updateHoliday(uuid, dto));
    }
}
