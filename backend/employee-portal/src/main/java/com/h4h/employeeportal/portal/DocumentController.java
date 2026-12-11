package com.h4h.employeeportal.portal;

import com.h4h.employeeportal.employee.core.repository.EmployeeRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;

@RestController
@RequestMapping("/portal")
@RequiredArgsConstructor
@Transactional
public class DocumentController {
    private final AgreementRepository agreements;
    private final TemplateRepository templates;
    private final AccessService access;
    private final EmployeeRepository employees;
    private final ActivityService activity;

    public record AgreementInput(
            @NotNull UUID employeeId,
            @NotBlank @Size(max = 200) String title,

            @NotNull @DecimalMin("0") @Digits(integer = 12, fraction = 2)
            BigDecimal salary,

            @Pattern(regexp = "[A-Z]{3}") @NotNull String currency,
            @NotNull LocalDate startDate,
            LocalDate endDate,
            @NotBlank @Size(max = 50000) String content) {}

    public record TemplateInput(
            @NotBlank @Size(max = 200) String name,
            @NotBlank @Size(max = 50000) String content) {}

    private Agreement find(UUID id) {
        var a = agreements.findById(id).orElseThrow(() -> new IllegalArgumentException("Agreement not found."));
        access.requireOwnerOrHr(a.getEmployeeUuid());
        return a;
    }

    private Map<String, Object> view(Agreement a) {
        var v = new LinkedHashMap<String, Object>();
        v.put("id", a.getId());
        v.put("employeeId", a.getEmployeeUuid());
        v.put(
                "employeeName",
                employees
                        .findById(a.getEmployeeUuid())
                        .map(e -> e.getFirstName() + " " + e.getLastName())
                        .orElse("Employee"));
        v.put("title", a.getTitle());
        v.put("salary", a.getSalary());
        v.put("currency", a.getCurrency());
        v.put("startDate", a.getStartDate());
        v.put("endDate", a.getEndDate());
        v.put("content", a.getContent());
        return v;
    }

    @GetMapping("/agreements")
    public Object list() {
        return (access.hr()
                        ? agreements.findAll()
                        : agreements.findAllByEmployeeUuid(access.ownEmployee().getUuid()))
                .stream().map(this::view).toList();
    }

    @GetMapping("/agreements/{id}")
    public Object get(@PathVariable UUID id) {
        return view(find(id));
    }

    @PostMapping("/agreements")
    public Object create(@Valid @RequestBody AgreementInput input) {
        access.requireHr();
        var a = new Agreement();
        apply(a, input);
        agreements.save(a);
        activity.record("AGREEMENT_CREATED", a.getEmployeeUuid(), a.getTitle());
        return view(a);
    }

    @PutMapping("/agreements/{id}")
    public Object update(@PathVariable UUID id, @Valid @RequestBody AgreementInput input) {
        access.requireHr();
        var a = find(id);
        apply(a, input);
        activity.record("AGREEMENT_UPDATED", a.getEmployeeUuid(), a.getTitle());
        return view(a);
    }

    private void apply(Agreement a, AgreementInput input) {
        if (input.endDate() != null && input.endDate().isBefore(input.startDate()))
            throw new IllegalArgumentException("End date must follow start date.");
        if (!employees.existsById(input.employeeId())) throw new IllegalArgumentException("Employee not found.");
        a.setEmployeeUuid(input.employeeId());
        a.setTitle(input.title());
        a.setSalary(input.salary());
        a.setCurrency(input.currency());
        a.setStartDate(input.startDate());
        a.setEndDate(input.endDate());
        a.setContent(input.content());
    }

    @GetMapping("/agreements/{id}/document")
    public ResponseEntity<String> document(@PathVariable UUID id) {
        var a = find(id);
        var name = employees
                .findById(a.getEmployeeUuid())
                .map(e -> e.getFirstName() + " " + e.getLastName())
                .orElse("Employee");
        String text = a.getTitle() + "\n\nEmployee: " + name + "\nSalary: " + a.getSalary() + " " + a.getCurrency()
                + "\nPeriod: " + a.getStartDate() + " to " + Objects.toString(a.getEndDate(), "ongoing") + "\n\n"
                + a.getContent()
                        .replace("{{employeeName}}", name)
                        .replace("{{salary}}", a.getSalary().toPlainString())
                        .replace("{{currency}}", a.getCurrency())
                        .replace("{{startDate}}", a.getStartDate().toString());
        activity.record("AGREEMENT_DOWNLOADED", a.getEmployeeUuid(), a.getTitle());
        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.attachment()
                                .filename("agreement-" + id + ".txt")
                                .build()
                                .toString())
                .contentType(new MediaType("text", "plain", java.nio.charset.StandardCharsets.UTF_8))
                .body(text);
    }

    @GetMapping("/templates")
    public Object templates() {
        access.requireHr();
        return templates.findAll();
    }

    @PostMapping("/templates")
    public Object createTemplate(@Valid @RequestBody TemplateInput input) {
        access.requireAdmin();
        var t = new DocumentTemplate();
        t.setName(input.name());
        t.setContent(input.content());
        templates.save(t);
        activity.record("TEMPLATE_CREATED", null, t.getName());
        return t;
    }

    @PutMapping("/templates/{id}")
    public Object updateTemplate(@PathVariable UUID id, @Valid @RequestBody TemplateInput input) {
        access.requireAdmin();
        var t = templates.findById(id).orElseThrow();
        t.setName(input.name());
        t.setContent(input.content());
        activity.record("TEMPLATE_UPDATED", null, t.getName());
        return t;
    }

    @DeleteMapping("/templates/{id}")
    public void deleteTemplate(@PathVariable UUID id) {
        access.requireAdmin();
        templates.deleteById(id);
        activity.record("TEMPLATE_REMOVED", null, id.toString());
    }
}
