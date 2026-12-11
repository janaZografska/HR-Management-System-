package com.h4h.employeeportal.absence.restapi.api;

import com.h4h.employeeportal.absence.core.model.Absence;
import com.h4h.employeeportal.absence.restapi.dto.AbsenceDto;
import com.h4h.employeeportal.absence.restapi.dto.VacationBalanceDto;
import com.h4h.employeeportal.absence.restapi.dto.VacationPlanDto;
import com.h4h.employeeportal.absence.restapi.dto.create.CreateAbsenceDto;
import com.h4h.employeeportal.absence.restapi.dto.update.UpdateAbsenceDto;
import com.h4h.employeeportal.absence.restapi.restservice.AbsenceRestService;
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
@RequestMapping("core/absence")
@RequiredArgsConstructor
public class AbsenceRestController {

    private final AbsenceRestService absenceRestService;

    @PostMapping
    public AbsenceDto createAbsence(@Valid @RequestBody CreateAbsenceDto createAbsenceDto) {
        return absenceRestService.createAbsence(createAbsenceDto);
    }

    @GetMapping
    public List<AbsenceDto> getAllAbsences() {
        return absenceRestService.getAllAbsences();
    }

    @GetMapping("/vacation-plans")
    public Page<VacationPlanDto> getVacationPlans(
            @QuerydslPredicate(root = Absence.class, bindings = AbsenceQueryDslBinder.class) Predicate predicate,
            @RequestParam(required = false) Integer year,
            Pageable pageable) {
        return absenceRestService.searchVacationPlans(predicate, year, pageable);
    }

    @GetMapping("/employee/{employeeId}/balance")
    public VacationBalanceDto getVacationBalance(@PathVariable UUID employeeId, @RequestParam Integer year) {
        return absenceRestService.getVacationBalance(employeeId, year);
    }

    @GetMapping("/{id}")
    public AbsenceDto getAbsenceById(@PathVariable UUID id) {
        return absenceRestService.getAbsenceById(id);
    }

    @PutMapping("/{id}")
    public AbsenceDto updateAbsenceStatus(
            @PathVariable UUID id, @Valid @RequestBody UpdateAbsenceDto updateAbsenceDto) {
        return absenceRestService.updateAbsenceStatus(id, updateAbsenceDto);
    }

    @PatchMapping("/{id}/max-days")
    public UUID updateMaxDays(@PathVariable UUID id, @RequestParam int maxDays) {
        return absenceRestService.updateMaxDays(id, maxDays);
    }

    @DeleteMapping("/{id}")
    public DeleteDto deleteAbsence(@PathVariable UUID id) {
        return absenceRestService.deleteAbsence(id);
    }
}
