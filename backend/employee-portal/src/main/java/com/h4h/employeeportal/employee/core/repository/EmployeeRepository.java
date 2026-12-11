package com.h4h.employeeportal.employee.core.repository;

import com.h4h.employeeportal.employee.core.model.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID>, JpaSpecificationExecutor<Employee> {
    java.util.Optional<Employee> findByUserUuid(UUID userUuid);

    java.util.List<Employee> findAllByStatus(
            com.h4h.employeeportal.employee.core.enumeration.EmployeeStatusEnum status);

    java.util.List<Employee> findAllByApproverUuid(UUID approverUuid);

    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select e from Employee e where e.uuid = :id")
    java.util.Optional<Employee> lockById(@org.springframework.data.repository.query.Param("id") UUID id);
}
