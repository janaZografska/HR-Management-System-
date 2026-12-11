package com.h4h.employeeportal.absence.restapi.api;

import com.h4h.employeeportal.absence.core.model.AbsenceRequest;
import com.h4h.employeeportal.absence.restapi.dto.AbsenceRecordDto;
import com.h4h.employeeportal.absence.restapi.dto.AbsenceRequestDto;
import com.h4h.employeeportal.absence.restapi.dto.CurrentlyAbsentCountDto;
import com.h4h.employeeportal.absence.restapi.dto.create.CreateAbsenceRequestDto;
import com.h4h.employeeportal.absence.restapi.dto.update.UpdateAbsenceRequestDto;
import com.h4h.employeeportal.absence.restapi.restservice.AbsenceRequestRestService;
import com.h4h.employeeportal.shared.dto.DeleteDto;
import com.querydsl.core.types.Predicate;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.querydsl.binding.QuerydslPredicate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("core/absence-request")
@RequiredArgsConstructor
public class AbsenceRequestRestController {

    private final AbsenceRequestRestService absenceRequestRestService;

    @PostMapping
    public AbsenceRequestDto createAbsenceRequest(@Valid @RequestBody CreateAbsenceRequestDto createAbsenceRequestDto) {
        return absenceRequestRestService.createAbsenceRequest(createAbsenceRequestDto);
    }

    @GetMapping
    public List<AbsenceRequestDto> getAllAbsenceRequests() {
        return absenceRequestRestService.getAllAbsenceRequests();
    }

    @GetMapping("/vacation/{absenceId}")
    public List<AbsenceRequestDto> getVacationRequestsByAbsenceId(@PathVariable UUID absenceId) {
        return absenceRequestRestService.getVacationRequestsByAbsenceId(absenceId);
    }

    @GetMapping("/records")
    public Page<AbsenceRecordDto> getAbsenceRecords(
            @QuerydslPredicate(root = AbsenceRequest.class, bindings = AbsenceRequestQueryDslBinder.class)
                    Predicate predicate,
            @RequestParam(required = false) Integer year,
            Pageable pageable) {

        return absenceRequestRestService.searchAbsenceRecords(predicate, year, pageable);
    }

    @GetMapping("/records/currently-absent/count")
    public CurrentlyAbsentCountDto getCurrentlyAbsentCount() {
        return absenceRequestRestService.getCurrentlyAbsentCount();
    }

    @GetMapping("/{id}")
    public AbsenceRequestDto getAbsenceRequestById(@PathVariable UUID id) {
        return absenceRequestRestService.getAbsenceRequestById(id);
    }

    @PutMapping("/{id}")
    public AbsenceRequestDto updateAbsenceRequest(
            @PathVariable UUID id, @Valid @RequestBody UpdateAbsenceRequestDto updateAbsenceRequestDto) {
        return absenceRequestRestService.updateAbsenceRequest(id, updateAbsenceRequestDto);
    }

    @DeleteMapping("/{id}")
    public DeleteDto deleteAbsenceRequest(@PathVariable UUID id) {
        return absenceRequestRestService.deleteAbsenceRequest(id);
    }

    @PatchMapping("/{id}/approve")
    public AbsenceRequestDto approveAbsenceRequest(@PathVariable UUID id) {
        return absenceRequestRestService.approveAbsenceRequest(id);
    }

    @PatchMapping("/{id}/deny")
    public AbsenceRequestDto denyAbsenceRequest(@PathVariable UUID id) {
        return absenceRequestRestService.denyAbsenceRequest(id);
    }
}
