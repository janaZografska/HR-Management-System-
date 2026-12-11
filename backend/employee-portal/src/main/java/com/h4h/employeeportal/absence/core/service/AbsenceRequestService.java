package com.h4h.employeeportal.absence.core.service;

import com.h4h.employeeportal.absence.core.enumeration.AbsenceRequestStatusEnum;
import com.h4h.employeeportal.absence.core.enumeration.AbsenceStatusEnum;
import com.h4h.employeeportal.absence.core.enumeration.AbsenceTypeEnum;
import com.h4h.employeeportal.absence.core.model.Absence;
import com.h4h.employeeportal.absence.core.model.AbsenceRequest;
import com.h4h.employeeportal.absence.core.model.QAbsenceRequest;
import com.h4h.employeeportal.absence.core.repository.AbsenceRequestRepository;
import com.h4h.employeeportal.absence.core.service.request.AbsenceRequestFactory;
import com.h4h.employeeportal.absence.restapi.dto.AbsenceRecordDto;
import com.h4h.employeeportal.absence.restapi.mapper.AbsenceRecordMapper;
import com.h4h.employeeportal.employee.core.model.QEmployee;
import com.h4h.employeeportal.employee.core.service.EmployeeService;
import com.h4h.employeeportal.shared.exception.ResourceNotFoundException;
import com.querydsl.core.types.Predicate;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AbsenceRequestService {

    private final AbsenceRequestRepository absenceRequestRepository;
    private final com.h4h.employeeportal.portal.AccessService access;
    private final com.h4h.employeeportal.portal.ActivityService activity;
    private final com.h4h.employeeportal.portal.WorkingDayService workingDays;
    private final com.h4h.employeeportal.employee.core.repository.EmployeeRepository employees;
    private final com.h4h.employeeportal.employee.core.repository.UserRepository users;
    private final AbsenceRequestFactory absenceRequestFactory;
    private final AbsenceService absenceService;
    private final EmployeeService employeeService;
    private final AbsenceRecordMapper absenceRecordMapper;
    private final JPAQueryFactory queryFactory;

    @Transactional
    public AbsenceRequest createAbsenceRequest(AbsenceRequest absenceRequest) {
        if (absenceRequest.getType() == null) {
            throw new IllegalArgumentException("absenceRequest.type.required");
        }

        if (absenceRequest.getDecisionDate() == null) {
            absenceRequest.setDecisionDate(LocalDate.now());
        }

        if (absenceRequest.getType() == AbsenceTypeEnum.VACATION) {
            return createVacationRequest(absenceRequest);
        }

        return createGeneralAbsenceRecord(absenceRequest);
    }

    private AbsenceRequest createVacationRequest(AbsenceRequest absenceRequest) {
        if (absenceRequest.getAbsenceUuid() == null) {
            throw new IllegalArgumentException("absenceRequest.absence.required");
        }

        Absence absence = absenceService.getAbsenceById(absenceRequest.getAbsenceUuid());

        if (absence.getAbsenceStatus() != AbsenceStatusEnum.ACTIVE) {
            throw new IllegalStateException("absence.inactive");
        }

        access.requireOwnerOrHr(absence.getEmployeeUuid());
        absenceRequest.setEmployeeUuid(absence.getEmployeeUuid());
        absenceRequest.setNote(null);

        validateRequestDates(absenceRequest, absence);

        AbsenceRequest saved = absenceRequestRepository.save(buildAbsenceRequest(absenceRequest));
        activity.record(
                "VACATION_SUBMITTED",
                saved.getEmployeeUuid(),
                saved.getDecisionNumber() + ": " + saved.getFromDate() + " to " + saved.getToDate());
        notifyApprovers(saved);
        return saved;
    }

    private AbsenceRequest createGeneralAbsenceRecord(AbsenceRequest absenceRequest) {
        if (absenceRequest.getEmployeeUuid() == null) {
            throw new IllegalArgumentException("absenceRequest.employee.required");
        }

        employeeService.getEmployeeById(absenceRequest.getEmployeeUuid());

        validateGeneralAbsenceDates(absenceRequest);

        absenceRequest.setAbsenceUuid(null);

        if (absenceRequest.getType() != AbsenceTypeEnum.MEDICAL_LEAVE
                && absenceRequest.getType() != AbsenceTypeEnum.OTHER) {
            absenceRequest.setNote(null);
        }

        return absenceRequestRepository.save(buildAbsenceRequest(absenceRequest));
    }

    private AbsenceRequest buildAbsenceRequest(AbsenceRequest absenceRequest) {
        AbsenceRequestStatusEnum status = absenceRequest.getType() == AbsenceTypeEnum.VACATION
                ? AbsenceRequestStatusEnum.PENDING
                : AbsenceRequestStatusEnum.APPROVED;

        return AbsenceRequest.builder()
                .decisionNumber(generateDecisionNumber(absenceRequest))
                .decisionDate(absenceRequest.getDecisionDate())
                .fromDate(absenceRequest.getFromDate())
                .toDate(absenceRequest.getToDate())
                .type(absenceRequest.getType())
                .absenceRequestStatus(status)
                .daysUsedFromPreviousYear(0)
                .daysUsedFromCurrentYear(0)
                .absenceUuid(absenceRequest.getAbsenceUuid())
                .employeeUuid(absenceRequest.getEmployeeUuid())
                .note(absenceRequest.getNote())
                .build();
    }

    private void validateRequestDates(AbsenceRequest request, Absence absence) {
        if (workingDays.dates(request.getFromDate(), request.getToDate()).isEmpty())
            throw new IllegalArgumentException("Select at least one working day.");
    }

    private void validateGeneralAbsenceDates(AbsenceRequest absenceRequest) {
        if (absenceRequest.getFromDate() == null) {
            throw new IllegalArgumentException("absenceRequest.fromDate.required");
        }

        if (absenceRequest.getToDate() != null && absenceRequest.getFromDate().isAfter(absenceRequest.getToDate())) {
            throw new IllegalArgumentException("absenceRequest.dates.invalidRange");
        }
    }

    @Transactional
    public AbsenceRequest approveAbsenceRequest(UUID id) {
        AbsenceRequest request = locked(id);
        access.requireApprover(request.getEmployeeUuid());
        employees.lockById(request.getEmployeeUuid()).orElseThrow();
        if (request.getType() != AbsenceTypeEnum.VACATION)
            throw new IllegalStateException("Only vacation requests require approval.");
        if (request.getAbsenceRequestStatus() != AbsenceRequestStatusEnum.PENDING && !request.isRevisionPending())
            throw new IllegalStateException("This request is not awaiting approval.");
        String before = request.getFromDate() + " to " + request.getToDate();
        if (request.isRevisionPending()) {
            reverseVacationDays(request);
            request.setFromDate(request.getProposedFromDate());
            request.setToDate(request.getProposedToDate());
            clearRevision(request);
            request.setAbsenceUuid(absenceService
                    .ensurePlan(request.getEmployeeUuid(), request.getFromDate().getYear())
                    .getUuid());
        }
        if (absenceRequestRepository.existsOverlappingRequestExcluding(
                request.getEmployeeUuid(),
                AbsenceRequestStatusEnum.APPROVED,
                request.getFromDate(),
                request.getToDate(),
                id)) throw new IllegalStateException("These dates overlap another approved vacation.");
        absenceRequestFactory.approveAbsenceRequest(request);
        request.setDecisionDate(LocalDate.now());
        activity.record(
                "VACATION_APPROVED",
                request.getEmployeeUuid(),
                request.getDecisionNumber() + ": " + before + " -> " + request.getFromDate() + " to "
                        + request.getToDate());
        notifyEmployee(request, "Your vacation request " + request.getDecisionNumber() + " was approved.");
        return absenceRequestRepository.save(request);
    }

    @Transactional
    public AbsenceRequest denyAbsenceRequest(UUID id) {
        AbsenceRequest request = locked(id);
        access.requireApprover(request.getEmployeeUuid());
        if (request.isRevisionPending()) clearRevision(request);
        else if (request.getAbsenceRequestStatus() == AbsenceRequestStatusEnum.PENDING)
            request.setAbsenceRequestStatus(AbsenceRequestStatusEnum.DENIED);
        else throw new IllegalStateException("This request is not awaiting approval.");
        activity.record(
                "VACATION_DENIED",
                request.getEmployeeUuid(),
                request.getDecisionNumber() + "; original approval retained if this was an edit.");
        notifyEmployee(
                request, "Your vacation request or proposed edit " + request.getDecisionNumber() + " was denied.");
        return absenceRequestRepository.save(request);
    }

    private AbsenceRequest locked(UUID id) {
        return absenceRequestRepository
                .lockById(id)
                .orElseThrow(() -> new ResourceNotFoundException("absenceRequest.notFound"));
    }

    private void clearRevision(AbsenceRequest request) {
        request.setRevisionPending(false);
        request.setProposedFromDate(null);
        request.setProposedToDate(null);
    }

    private void notifyEmployee(AbsenceRequest request, String message) {
        employees.findById(request.getEmployeeUuid()).ifPresent(e -> activity.notify(e.getUserUuid(), message));
    }

    private void notifyApprovers(AbsenceRequest request) {
        employees.findById(request.getEmployeeUuid()).ifPresent(e -> {
            if (e.getApproverUuid() != null)
                employees
                        .findById(e.getApproverUuid())
                        .ifPresent(a -> activity.notify(
                                a.getUserUuid(),
                                "A vacation request is awaiting your review: " + request.getDecisionNumber()));
        });
        users.findAllByStatus(com.h4h.employeeportal.employee.core.enumeration.UserStatusEnum.ACTIVE).stream()
                .filter(u -> u.getRole() == com.h4h.employeeportal.employee.core.enumeration.UserRoleEnum.HR
                        || u.getRole() == com.h4h.employeeportal.employee.core.enumeration.UserRoleEnum.ADMIN
                        || u.getAdditionalRoles()
                                .contains(com.h4h.employeeportal.employee.core.enumeration.UserRoleEnum.HR))
                .forEach(u -> activity.notify(
                        u.getUuid(), "A vacation request is awaiting review: " + request.getDecisionNumber()));
    }

    private String generateDecisionNumber(AbsenceRequest absenceRequest) {
        validateDecisionNumberData(absenceRequest);

        Long sequenceNumber = absenceRequestRepository.getNextDecisionNumber();

        String abbreviation = absenceRequest.getType().getAbbreviation().toUpperCase();

        int year = absenceRequest.getDecisionDate().getYear();

        int month = absenceRequest.getDecisionDate().getMonthValue();

        return String.format("%s-%04d/%02d-%04d", abbreviation, year, month, sequenceNumber);
    }

    private void validateDecisionNumberData(AbsenceRequest absenceRequest) {
        if (absenceRequest.getDecisionDate() == null) {
            throw new IllegalArgumentException("absenceRequest.decisionDate.required");
        }

        if (absenceRequest.getType() == null) {
            throw new IllegalArgumentException("absenceRequest.type.required");
        }
    }

    @Transactional(readOnly = true)
    public List<AbsenceRequest> getAllAbsenceRequests() {
        return absenceRequestRepository.findAllByType(AbsenceTypeEnum.VACATION);
    }

    @Transactional(readOnly = true)
    public Page<AbsenceRecordDto> searchAbsenceRecords(Predicate predicate, Integer year, Pageable pageable) {
        QAbsenceRequest absenceRequest = QAbsenceRequest.absenceRequest;
        QEmployee employee = QEmployee.employee;

        Predicate[] conditions = {
            predicate,
            overlapsYear(year),
            absenceRequest.type.ne(AbsenceTypeEnum.VACATION),
            absenceRequest.absenceRequestStatus.notIn(
                    AbsenceRequestStatusEnum.DENIED, AbsenceRequestStatusEnum.CANCELLED)
        };

        List<AbsenceRequest> absenceRequests = queryFactory
                .selectFrom(absenceRequest)
                .innerJoin(absenceRequest.employee, employee)
                .fetchJoin()
                .where(conditions)
                .orderBy(absenceRequest.fromDate.desc())
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        List<AbsenceRecordDto> records = absenceRequests.stream()
                .map(request -> absenceRecordMapper.toDto(request, request.getEmployee()))
                .toList();

        Long total = queryFactory
                .select(absenceRequest.count())
                .from(absenceRequest)
                .innerJoin(absenceRequest.employee, employee)
                .where(conditions)
                .fetchOne();

        return new PageImpl<>(records, pageable, total != null ? total : 0L);
    }

    @Transactional(readOnly = true)
    public List<AbsenceRequest> getVacationRequestsByAbsenceId(UUID absenceId) {
        return absenceRequestRepository.findAllByAbsenceUuidAndTypeOrderByFromDateDesc(
                absenceId, AbsenceTypeEnum.VACATION);
    }

    @Transactional(readOnly = true)
    public AbsenceRequest getAbsenceRequestById(UUID absenceRequestUuid) {
        return absenceRequestRepository
                .findById(absenceRequestUuid)
                .orElseThrow(() -> new ResourceNotFoundException("absenceRequest.notFound"));
    }

    @Transactional
    public AbsenceRequest updateAbsenceRequest(UUID absenceRequestUuid, AbsenceRequest updatedAbsenceRequest) {
        AbsenceRequest existingAbsenceRequest = locked(absenceRequestUuid);
        access.requireOwnerOrHr(existingAbsenceRequest.getEmployeeUuid());

        if (existingAbsenceRequest.getType() == AbsenceTypeEnum.VACATION) {
            updateVacationRequest(existingAbsenceRequest, updatedAbsenceRequest);
        } else {
            updateGeneralAbsenceRecord(existingAbsenceRequest, updatedAbsenceRequest);
        }

        return absenceRequestRepository.save(existingAbsenceRequest);
    }

    private void updateVacationRequest(AbsenceRequest existing, AbsenceRequest updated) {
        if (existing.getAbsenceRequestStatus() == AbsenceRequestStatusEnum.DENIED
                || existing.getAbsenceRequestStatus() == AbsenceRequestStatusEnum.CANCELLED)
            throw new IllegalStateException("Denied or cancelled requests cannot be edited. Submit a new request.");
        if (workingDays.dates(updated.getFromDate(), updated.getToDate()).isEmpty())
            throw new IllegalArgumentException("Select at least one working day.");
        if (existing.getAbsenceRequestStatus() == AbsenceRequestStatusEnum.APPROVED) {
            existing.setRevisionPending(true);
            existing.setProposedFromDate(updated.getFromDate());
            existing.setProposedToDate(updated.getToDate());
        } else {
            existing.setFromDate(updated.getFromDate());
            existing.setToDate(updated.getToDate());
            existing.setAbsenceUuid(absenceService
                    .ensurePlan(
                            existing.getEmployeeUuid(), updated.getFromDate().getYear())
                    .getUuid());
        }
        activity.record(
                "VACATION_EDIT_SUBMITTED",
                existing.getEmployeeUuid(),
                existing.getDecisionNumber() + ": proposed " + updated.getFromDate() + " to " + updated.getToDate());
        notifyApprovers(existing);
    }

    private void updateGeneralAbsenceRecord(
            AbsenceRequest existingAbsenceRequest, AbsenceRequest updatedAbsenceRequest) {
        if (existingAbsenceRequest.getAbsenceRequestStatus() == AbsenceRequestStatusEnum.DENIED
                || existingAbsenceRequest.getAbsenceRequestStatus() == AbsenceRequestStatusEnum.CANCELLED) {
            throw new IllegalStateException("absenceRequest.denied");
        }

        existingAbsenceRequest.setFromDate(updatedAbsenceRequest.getFromDate());
        existingAbsenceRequest.setToDate(updatedAbsenceRequest.getToDate());

        boolean supportsNote = existingAbsenceRequest.getType() == AbsenceTypeEnum.MEDICAL_LEAVE
                || existingAbsenceRequest.getType() == AbsenceTypeEnum.OTHER;

        existingAbsenceRequest.setNote(supportsNote ? updatedAbsenceRequest.getNote() : null);

        validateGeneralAbsenceDates(existingAbsenceRequest);
    }

    private void reverseVacationDays(AbsenceRequest absenceRequest) {
        if (!absenceRequest.getAllocations().isEmpty()) {
            absenceRequest.getAllocations().forEach(absenceService::reverseUsedDays);
            absenceRequest.getAllocations().clear();
            return;
        }
        int daysFromPreviousYear =
                absenceRequest.getDaysUsedFromPreviousYear() == null ? 0 : absenceRequest.getDaysUsedFromPreviousYear();

        int daysFromCurrentYear =
                absenceRequest.getDaysUsedFromCurrentYear() == null ? 0 : absenceRequest.getDaysUsedFromCurrentYear();

        Absence currentAbsence = absenceService.getAbsenceById(absenceRequest.getAbsenceUuid());

        if (daysFromPreviousYear > 0) {
            Absence previousAbsence = absenceService.getAbsenceByEmployeeAndYear(
                    currentAbsence.getEmployeeUuid(), currentAbsence.getYear() - 1);

            absenceService.reverseUsedDays(previousAbsence.getUuid(), daysFromPreviousYear);
        }

        if (daysFromCurrentYear > 0) {
            absenceService.reverseUsedDays(currentAbsence.getUuid(), daysFromCurrentYear);
        }
    }

    @Transactional
    public UUID deleteAbsenceRequest(UUID absenceRequestUuid) {
        AbsenceRequest existingAbsenceRequest = locked(absenceRequestUuid);
        access.requireOwnerOrHr(existingAbsenceRequest.getEmployeeUuid());

        if (existingAbsenceRequest.getAbsenceRequestStatus() == AbsenceRequestStatusEnum.DENIED
                || existingAbsenceRequest.getAbsenceRequestStatus() == AbsenceRequestStatusEnum.CANCELLED) {
            throw new IllegalStateException("absenceRequest.alreadyDenied");
        }

        employees.lockById(existingAbsenceRequest.getEmployeeUuid()).orElseThrow();
        if (existingAbsenceRequest.getAbsenceRequestStatus() == AbsenceRequestStatusEnum.APPROVED
                && existingAbsenceRequest.getType() == AbsenceTypeEnum.VACATION) {
            reverseVacationDays(existingAbsenceRequest);
        }

        existingAbsenceRequest.setAbsenceRequestStatus(AbsenceRequestStatusEnum.CANCELLED);
        clearRevision(existingAbsenceRequest);
        activity.record(
                "VACATION_CANCELLED",
                existingAbsenceRequest.getEmployeeUuid(),
                existingAbsenceRequest.getDecisionNumber());
        absenceRequestRepository.save(existingAbsenceRequest);

        return absenceRequestUuid;
    }

    @Transactional(readOnly = true)
    public long countCurrentlyAbsent() {
        return absenceRequestRepository.countCurrentlyAbsent(
                AbsenceTypeEnum.VACATION, AbsenceRequestStatusEnum.DENIED, LocalDate.now());
    }

    private BooleanExpression overlapsYear(Integer year) {
        if (year == null) {
            return null;
        }

        LocalDate yearStart = LocalDate.of(year, 1, 1);
        LocalDate yearEnd = LocalDate.of(year, 12, 31);
        QAbsenceRequest absenceRequest = QAbsenceRequest.absenceRequest;

        return absenceRequest
                .fromDate
                .loe(yearEnd)
                .and(absenceRequest.toDate.isNull().or(absenceRequest.toDate.goe(yearStart)));
    }
}
