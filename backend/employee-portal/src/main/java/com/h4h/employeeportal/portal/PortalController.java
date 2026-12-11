package com.h4h.employeeportal.portal;

import com.h4h.employeeportal.absence.core.enumeration.*;
import com.h4h.employeeportal.absence.core.model.*;
import com.h4h.employeeportal.absence.core.repository.*;
import com.h4h.employeeportal.absence.core.service.*;
import com.h4h.employeeportal.absence.restapi.mapper.AbsenceRequestMapper;
import com.h4h.employeeportal.absence.restapi.restservice.AbsenceRestService;
import com.h4h.employeeportal.employee.core.enumeration.*;
import com.h4h.employeeportal.employee.core.model.*;
import com.h4h.employeeportal.employee.core.repository.*;
import com.h4h.employeeportal.employee.restapi.restservice.EmployeeRestService;
import com.h4h.employeeportal.holiday.core.model.PublicHoliday;
import com.h4h.employeeportal.holiday.core.repository.PublicHolidayRepository;
import com.h4h.employeeportal.holiday.core.service.PublicHolidayService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.*;
import java.util.*;

@RestController
@RequestMapping("/portal")
@RequiredArgsConstructor
@Transactional
public class PortalController {
    private final AccessService access;
    private final EmployeeRepository employees;
    private final UserRepository users;
    private final EmployeeRestService employeeService;
    private final AbsenceService plans;
    private final AbsenceRestService balances;
    private final AbsenceRequestService requests;
    private final AbsenceRequestRepository requestRepository;
    private final AbsenceRequestMapper mapper;
    private final PolicyService policy;
    private final PortalSettingsRepository settings;
    private final PasswordEncoder encoder;
    private final ActivityService activity;
    private final AuditRepository audit;
    private final NotificationRepository notifications;
    private final WorkingDayService workingDays;
    private final PublicHolidayService holidayService;
    private final PublicHolidayRepository holidays;

    public record Dates(
            @NotNull LocalDate fromDate, @NotNull LocalDate toDate) {}

    public record Decision(@Size(max = 1000) String comment) {}

    public record Override(
            @Min(0) int maxDays, @NotBlank @Size(max = 1000) String reason) {}

    public record Account(
            @NotBlank @Size(max = 100) String username,
            @Size(min = 12, max = 128) String password,
            @NotEmpty Set<UserRoleEnum> roles,
            UUID employeeId) {}

    public record Organization(
            @Size(max = 120) String department,
            @Size(max = 120) String team,
            UUID approverId) {}

    public record Password(
            @NotBlank String currentPassword,
            @Size(min = 12, max = 128) @NotBlank String newPassword) {}

    private Employee target(UUID id) {
        return employees.findById(id).orElseThrow(() -> new IllegalArgumentException("Employee not found."));
    }

    private void active(Employee e) {
        if (e.getStatus() != EmployeeStatusEnum.ACTIVE) throw new IllegalStateException("Employee is archived.");
    }

    private Map<String, Object> summary(Employee e) {
        var v = new LinkedHashMap<String, Object>();
        v.put("id", e.getUuid());
        v.put("name", e.getFirstName() + " " + e.getLastName());
        v.put("employeeNumber", e.getEmployeeNumber());
        v.put("department", e.getDepartment());
        v.put("team", e.getTeam());
        v.put("approverId", e.getApproverUuid());
        v.put("userId", e.getUserUuid());
        return v;
    }

    @GetMapping("/profile")
    public Object profile() {
        var e = access.ownEmployee();
        var details = employeeService.getEmployeeById(e.getUuid());
        details.setEmployeeReport(null);
        return details;
    }

    @GetMapping("/balance")
    public Object balance(@RequestParam(required = false) Integer year) {
        var e = access.ownEmployee();
        int y = year == null ? LocalDate.now().getYear() : year;
        validateYear(y);
        plans.ensurePlan(e.getUuid(), y);
        return balances.getVacationBalance(e.getUuid(), y);
    }

    private void validateYear(int year) {
        if (year < 2000 || year > LocalDate.now().getYear() + 2)
            throw new IllegalArgumentException("Choose a year between 2000 and two years from now.");
    }

    @GetMapping("/requests")
    public Object ownRequests() {
        UUID id = access.ownEmployee().getUuid();
        return vacationRequests().stream()
                .filter(r -> id.equals(r.getEmployeeUuid()))
                .map(this::requestView)
                .toList();
    }

    private List<AbsenceRequest> vacationRequests() {
        return requestRepository.findAllByType(AbsenceTypeEnum.VACATION).stream()
                .sorted(Comparator.comparing(AbsenceRequest::getCreatedOn).reversed())
                .toList();
    }

    private Map<String, Object> requestView(AbsenceRequest r) {
        var dto = mapper.toDto(r);
        var v = new LinkedHashMap<String, Object>();
        v.put("request", dto);
        v.put("employee", summary(target(r.getEmployeeUuid())));
        v.put(
                "requestedDays",
                workingDays
                        .dates(
                                r.isRevisionPending() ? r.getProposedFromDate() : r.getFromDate(),
                                r.isRevisionPending() ? r.getProposedToDate() : r.getToDate())
                        .size());
        return v;
    }

    @PostMapping("/requests")
    public Object submit(@Valid @RequestBody Dates dates) {
        var e = access.ownEmployee();
        validateYear(dates.fromDate().getYear());
        validateYear(dates.toDate().getYear());
        workingDays.dates(dates.fromDate(), dates.toDate());
        var plan = plans.ensurePlan(e.getUuid(), dates.fromDate().getYear());
        var r = AbsenceRequest.builder()
                .fromDate(dates.fromDate())
                .toDate(dates.toDate())
                .type(AbsenceTypeEnum.VACATION)
                .absenceUuid(plan.getUuid())
                .build();
        return mapper.toDto(requests.createAbsenceRequest(r));
    }

    @PutMapping("/requests/{id}")
    public Object edit(@PathVariable UUID id, @Valid @RequestBody Dates dates) {
        access.requireOwnerOrHr(requests.getAbsenceRequestById(id).getEmployeeUuid());
        validateYear(dates.fromDate().getYear());
        validateYear(dates.toDate().getYear());
        return mapper.toDto(requests.updateAbsenceRequest(
                id,
                AbsenceRequest.builder()
                        .fromDate(dates.fromDate())
                        .toDate(dates.toDate())
                        .build()));
    }

    @DeleteMapping("/requests/{id}")
    public Object cancel(@PathVariable UUID id) {
        access.requireOwnerOrHr(requests.getAbsenceRequestById(id).getEmployeeUuid());
        return Map.of("id", requests.deleteAbsenceRequest(id));
    }

    @GetMapping("/approvals")
    public Object approvals() {
        return vacationRequests().stream()
                .filter(r -> r.getAbsenceRequestStatus() == AbsenceRequestStatusEnum.PENDING || r.isRevisionPending())
                .filter(r -> access.canApprove(target(r.getEmployeeUuid())))
                .map(this::requestView)
                .toList();
    }

    @PostMapping("/requests/{id}/approve")
    public Object approve(@PathVariable UUID id, @Valid @RequestBody Decision decision) {
        var r = requests.approveAbsenceRequest(id);
        r.setDecisionComment(decision.comment());
        activity.record(
                "APPROVAL_COMMENT",
                r.getEmployeeUuid(),
                r.getDecisionNumber() + ": " + Objects.toString(decision.comment(), ""));
        return mapper.toDto(r);
    }

    @PostMapping("/requests/{id}/deny")
    public Object deny(@PathVariable UUID id, @Valid @RequestBody Decision decision) {
        var r = requests.denyAbsenceRequest(id);
        r.setDecisionComment(decision.comment());
        activity.record(
                "DENIAL_COMMENT",
                r.getEmployeeUuid(),
                r.getDecisionNumber() + ": " + Objects.toString(decision.comment(), ""));
        return mapper.toDto(r);
    }

    @GetMapping("/preview")
    public Object preview(@RequestParam LocalDate fromDate, @RequestParam LocalDate toDate) {
        return Map.of("days", workingDays.dates(fromDate, toDate).size());
    }

    @GetMapping("/calendar")
    public Object calendar(@RequestParam LocalDate fromDate, @RequestParam LocalDate toDate) {
        if (toDate.isBefore(fromDate) || java.time.temporal.ChronoUnit.DAYS.between(fromDate, toDate) > 366)
            throw new IllegalArgumentException("Choose a date range of up to one year.");
        UUID own = access.employee().map(Employee::getUuid).orElse(null);
        return vacationRequests().stream()
                .filter(r -> r.getAbsenceRequestStatus() == AbsenceRequestStatusEnum.APPROVED
                        && !r.getFromDate().isAfter(toDate)
                        && !r.getToDate().isBefore(fromDate))
                .filter(r -> access.hr()
                        || Objects.equals(own, r.getEmployeeUuid())
                        || (own != null && access.has(UserRoleEnum.MANAGER)
                                && Objects.equals(
                                        own, target(r.getEmployeeUuid()).getApproverUuid())))
                .map(r -> {
                    var v = new LinkedHashMap<String, Object>();
                    v.put("id", r.getUuid());
                    v.put("employeeName", summary(target(r.getEmployeeUuid())).get("name"));
                    v.put("fromDate", r.getFromDate());
                    v.put("toDate", r.getToDate());
                    v.put("revisionPending", r.isRevisionPending());
                    return v;
                })
                .toList();
    }

    @GetMapping("/settings")
    public Object settings() {
        return policy.get();
    }

    @PutMapping("/settings")
    public Object settings(@Valid @RequestBody PortalSettings value) {
        access.requireAdmin();
        LocalDate.of(2025, value.getCarryoverMonth(), value.getCarryoverDay());
        value.setId(1);
        var saved = settings.save(value);
        activity.record(
                "POLICY_UPDATED",
                null,
                "Approval policy " + value.getApprovalPolicy() + ", base " + value.getBaseDays()
                        + ", experience interval " + value.getExperienceYears() + " years.");
        return saved;
    }

    @GetMapping("/employees")
    public Object employees() {
        access.requireHr();
        return employees.findAll().stream().map(this::summary).toList();
    }

    @PutMapping("/employees/{id}/organization")
    public Object organization(@PathVariable UUID id, @Valid @RequestBody Organization value) {
        access.requireAdmin();
        var e = target(id);
        if (value.approverId() != null) {
            var a = target(value.approverId());
            active(a);
            if (id.equals(a.getUuid())) throw new IllegalArgumentException("An employee cannot be their own approver.");
            if (a.getUserUuid() == null
                    || users.findById(a.getUserUuid())
                            .filter(u -> u.getStatus() == UserStatusEnum.ACTIVE
                                    && (u.getRole() == UserRoleEnum.MANAGER
                                            || u.getAdditionalRoles().contains(UserRoleEnum.MANAGER)))
                            .isEmpty())
                throw new IllegalArgumentException("The approver must have an active manager account.");
        }
        e.setDepartment(value.department());
        e.setTeam(value.team());
        e.setApproverUuid(value.approverId());
        activity.record(
                "ORGANIZATION_UPDATED",
                id,
                "Department " + value.department() + ", team " + value.team() + ", approver " + value.approverId());
        return summary(e);
    }

    @PostMapping("/plans/generate")
    public Object generate(@RequestParam int year) {
        access.requireAdmin();
        validateYear(year);
        employees.findAllByStatus(EmployeeStatusEnum.ACTIVE).forEach(e -> plans.ensurePlan(e.getUuid(), year));
        return Map.of("year", year);
    }

    @PutMapping("/plans/{id}/override")
    public Object override(@PathVariable UUID id, @Valid @RequestBody Override value) {
        access.requireAdmin();
        var plan = plans.getAbsenceByIdForUpdate(id);
        plans.updateMaxDays(id, value.maxDays());
        plan.setAdjustmentReason(value.reason());
        activity.record("ENTITLEMENT_REASON", plan.getEmployeeUuid(), value.reason());
        return Map.of("id", id);
    }

    @PostMapping("/plans/{id}/calculate")
    public Object restoreCalculation(@PathVariable UUID id){access.requireAdmin();plans.useCalculatedAllowance(id);return Map.of("id",id);}

    @GetMapping("/accounts")
    public Object accounts() {
        access.requireAdmin();
        return users.findAll().stream().map(this::accountView).toList();
    }

    private Map<String, Object> accountView(User u) {
        var v = new LinkedHashMap<String, Object>();
        v.put("id", u.getUuid());
        v.put("username", u.getUsername());
        v.put("roles", access.roles(u));
        v.put("status", u.getStatus());
        v.put(
                "employeeId",
                employees.findByUserUuid(u.getUuid()).map(Employee::getUuid).orElse(null));
        return v;
    }

    @PostMapping("/accounts")
    public Object createAccount(@Valid @RequestBody Account value) {
        access.requireAdmin();
        if (value.password() == null || value.password().length() < 12)
            throw new IllegalArgumentException("Use a password of at least 12 characters.");
        if (users.findByUsername(value.username()).isPresent())
            throw new IllegalArgumentException("Username is already in use.");
        var e = target(Objects.requireNonNull(value.employeeId(), "Select an employee."));
        active(e);
        if (e.getUserUuid() != null) throw new IllegalArgumentException("This employee already has an account.");
        var u = User.builder()
                .username(value.username().trim())
                .password(encoder.encode(value.password()))
                .role(UserRoleEnum.GENERAL)
                .additionalRoles(new HashSet<>(value.roles()))
                .status(UserStatusEnum.ACTIVE)
                .language(LanguageEnum.ENG)
                .build();
        users.save(u);
        e.setUserUuid(u.getUuid());
        activity.record("ACCOUNT_CREATED", e.getUuid(), u.getUsername() + ": " + value.roles());
        return accountView(u);
    }

    @PutMapping("/accounts/{id}")
    public Object updateAccount(@PathVariable UUID id, @Valid @RequestBody Account value) {
        access.requireAdmin();
        var u = users.findById(id).orElseThrow();
        if (id.equals(access.user().getUuid()) && !value.roles().contains(UserRoleEnum.ADMIN))
            throw new IllegalArgumentException("You cannot remove your own administrator access.");
        if (users.findByUsername(value.username().trim())
                .filter(other -> !other.getUuid().equals(id))
                .isPresent()) throw new IllegalArgumentException("Username is already in use.");
        if (value.employeeId() != null) {
            var e = target(value.employeeId());
            active(e);
            if (e.getUserUuid() != null && !e.getUserUuid().equals(id))
                throw new IllegalArgumentException("Employee already has another account.");
            employees
                    .findByUserUuid(id)
                    .filter(old -> !old.getUuid().equals(e.getUuid()))
                    .ifPresent(old -> old.setUserUuid(null));
            employees.flush();
            e.setUserUuid(id);
        }
        u.setUsername(value.username().trim());
        u.setRole(UserRoleEnum.GENERAL);
        u.setAdditionalRoles(new HashSet<>(value.roles()));
        if (value.password() != null && !value.password().isBlank()) u.setPassword(encoder.encode(value.password()));
        activity.record("ACCOUNT_UPDATED", value.employeeId(), u.getUsername() + ": " + value.roles());
        return accountView(u);
    }

    @DeleteMapping("/accounts/{id}")
    public void disableAccount(@PathVariable UUID id) {
        access.requireAdmin();
        if (id.equals(access.user().getUuid()))
            throw new IllegalArgumentException("You cannot disable your own account.");
        var u = users.findById(id).orElseThrow();
        u.setStatus(UserStatusEnum.ARCHIVED);
        activity.record("ACCOUNT_DISABLED", null, u.getUsername());
    }

    @PutMapping("/password")
    public void password(@Valid @RequestBody Password value) {
        var u = access.user();
        if (!encoder.matches(value.currentPassword(), u.getPassword()))
            throw new IllegalArgumentException("Current password is incorrect.");
        u.setPassword(encoder.encode(value.newPassword()));
        activity.record(
                "PASSWORD_CHANGED", access.employee().map(Employee::getUuid).orElse(null), "Password changed.");
    }

    @GetMapping("/audit")
    public Object audit() {
        access.requireHr();
        return audit.findTop200ByOrderByOccurredAtDesc();
    }

    @GetMapping("/notifications")
    public Object notifications() {
        return notifications.findTop100ByUserUuidOrderByOccurredAtDesc(
                access.user().getUuid());
    }

    @PostMapping("/notifications/read")
    public void readNotifications() {
        notifications
                .findTop100ByUserUuidOrderByOccurredAtDesc(access.user().getUuid())
                .forEach(n -> n.setRead(true));
    }

    @GetMapping("/holidays")
    public Object holidays(@RequestParam int year) {
        validateYear(year);
        return holidays.findAllByCountryCodeAndDateBetween(
                policy.get().getCountryCode(), LocalDate.of(year, 1, 1), LocalDate.of(year, 12, 31));
    }

    public record Holiday(
            @NotBlank @Size(max = 200) String name, @NotNull LocalDate date) {}

    @PostMapping("/holidays")
    public Object addHoliday(@Valid @RequestBody Holiday value) {
        access.requireAdmin();
        var h = PublicHoliday.builder()
                .name(value.name())
                .date(value.date())
                .countryCode(policy.get().getCountryCode())
                .build();
        return holidayService.createManualHoliday(h);
    }

    @PostMapping("/holidays/sync")
    public Object syncHolidays(@RequestParam int year){access.requireAdmin();validateYear(year);int count=holidayService.refreshHolidays(policy.get().getCountryCode(),year);activity.record("HOLIDAYS_IMPORTED",null,year+": "+count+" national public holidays");return Map.of("count",count);}

    @DeleteMapping("/holidays/{id}")
    public void removeHoliday(@PathVariable UUID id) {
        access.requireAdmin();
        holidayService.deleteManualHoliday(id);
    }
}
