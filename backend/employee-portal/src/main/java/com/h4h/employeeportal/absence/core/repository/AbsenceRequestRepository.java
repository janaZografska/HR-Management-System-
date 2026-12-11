package com.h4h.employeeportal.absence.core.repository;

import com.h4h.employeeportal.absence.core.enumeration.AbsenceRequestStatusEnum;
import com.h4h.employeeportal.absence.core.enumeration.AbsenceTypeEnum;
import com.h4h.employeeportal.absence.core.model.AbsenceRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Repository
public interface AbsenceRequestRepository extends JpaRepository<AbsenceRequest, UUID> {
    @Query(value = "SELECT nextval('seq_absence_decision_number')", nativeQuery = true)
    Long getNextDecisionNumber();

    @Query("""
        SELECT COUNT(ar) > 0
        FROM AbsenceRequest ar
        JOIN Absence a ON a.uuid = ar.absenceUuid
        WHERE a.employeeUuid = :employeeUuid
        AND ar.absenceRequestStatus = :absenceRequestStatus
        AND ar.fromDate <= :toDate
        AND ar.toDate >= :fromDate
        """)
    boolean existsOverlappingRequest(
            UUID employeeUuid, AbsenceRequestStatusEnum absenceRequestStatus, LocalDate fromDate, LocalDate toDate);

    List<AbsenceRequest> findAllByAbsenceUuidAndTypeOrderByFromDateDesc(UUID absenceUuid, AbsenceTypeEnum type);

    @Query("""
    SELECT COUNT(ar) > 0
    FROM AbsenceRequest ar
    JOIN Absence a ON a.uuid = ar.absenceUuid
    WHERE a.employeeUuid = :employeeUuid
    AND ar.absenceRequestStatus = :absenceRequestStatus
    AND ar.uuid <> :excludedRequestUuid
    AND ar.fromDate <= :toDate
    AND ar.toDate >= :fromDate
    """)
    boolean existsOverlappingRequestExcluding(
            UUID employeeUuid,
            AbsenceRequestStatusEnum absenceRequestStatus,
            LocalDate fromDate,
            LocalDate toDate,
            UUID excludedRequestUuid);

    @Query("""
    SELECT COUNT(DISTINCT ar.employeeUuid)
    FROM AbsenceRequest ar
    WHERE ar.type <> :vacationType
    AND ar.absenceRequestStatus <> :deniedStatus
    AND ar.absenceRequestStatus <> com.h4h.employeeportal.absence.core.enumeration.AbsenceRequestStatusEnum.CANCELLED
    AND ar.fromDate <= :currentDate
    AND (ar.toDate IS NULL OR ar.toDate >= :currentDate)
    """)
    long countCurrentlyAbsent(
            @Param("vacationType") AbsenceTypeEnum vacationType,
            @Param("deniedStatus") AbsenceRequestStatusEnum deniedStatus,
            @Param("currentDate") LocalDate currentDate);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @Query("select r from AbsenceRequest r where r.uuid = :id")
    java.util.Optional<AbsenceRequest> lockById(@Param("id") UUID id);

    List<AbsenceRequest> findAllByType(AbsenceTypeEnum type);

    boolean existsByAbsenceUuidAndAbsenceRequestStatus(UUID absenceUuid, AbsenceRequestStatusEnum absenceRequestStatus);
}
