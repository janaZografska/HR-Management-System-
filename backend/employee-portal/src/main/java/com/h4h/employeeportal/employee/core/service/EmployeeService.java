package com.h4h.employeeportal.employee.core.service;

import com.h4h.employeeportal.employee.core.enumeration.EmployeeStatusEnum;
import com.h4h.employeeportal.employee.core.model.Employee;
import com.h4h.employeeportal.employee.core.model.QEmployee;
import com.h4h.employeeportal.employee.core.repository.EmployeeRepository;
import com.h4h.employeeportal.shared.exception.ResourceNotFoundException;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final com.h4h.employeeportal.employee.core.repository.UserRepository users;
    private final com.h4h.employeeportal.portal.ActivityService activity;
    private final JPAQueryFactory queryFactory;

    @Transactional
    public Employee createEmployee(Employee employee) {

        return employeeRepository.save(employee);
    }

    @Transactional(readOnly = true)
    public Employee getEmployeeById(UUID employeeUuid) {
        return employeeRepository
                .findById(employeeUuid)
                .orElseThrow(() -> new ResourceNotFoundException("employee.notFound"));
    }

    @Transactional(readOnly = true)
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    @Transactional
    public Employee updateEmployee(UUID employeeUuid, Employee updatedEmployee) {
        Employee existingEmployee = getEmployeeById(employeeUuid);
        BeanUtils.copyProperties(
                updatedEmployee,
                existingEmployee,
                "uuid",
                "employeeNumber",
                "status",
                "createdOn",
                "createdBy",
                "userUuid",
                "department",
                "team",
                "approverUuid");
        return employeeRepository.save(existingEmployee);
    }

    @Transactional
    public UUID deleteEmployee(UUID employeeUuid) {
        Employee archived = getEmployeeById(employeeUuid);
        if (archived.getUserUuid() != null)
            users.findById(archived.getUserUuid()).ifPresent(u -> {
                u.setStatus(com.h4h.employeeportal.employee.core.enumeration.UserStatusEnum.ARCHIVED);
                users.save(u);
            });
        activity.record("EMPLOYEE_ARCHIVED", employeeUuid, "Employee and linked account archived.");
        QEmployee employee = QEmployee.employee;

        long rowsUpdated = queryFactory
                .update(employee)
                .where(employee.uuid.eq(employeeUuid))
                .set(employee.status, EmployeeStatusEnum.ARCHIVED)
                .execute();

        if (rowsUpdated == 0) {
            throw new ResourceNotFoundException("employee.notFound");
        }
        return employeeUuid;
    }

    @Transactional(readOnly = true)
    public Page<Employee> searchEmployees(String query, EmployeeStatusEnum status, Pageable pageable) {

        if (pageable.getSort().isUnsorted()) {
            pageable = PageRequest.of(
                    pageable.getPageNumber(), pageable.getPageSize(), Sort.by(Sort.Direction.ASC, "employeeNumber"));
        }

        Specification<Employee> specification = null;

        if (query != null && !query.trim().isEmpty()) {
            specification = searchSpecification(query);
        }

        if (status != null) {
            Specification<Employee> statusSpecification = statusSpecification(status);

            specification = specification == null ? statusSpecification : specification.and(statusSpecification);
        }

        return employeeRepository.findAll(specification, pageable);
    }

    private Specification<Employee> searchSpecification(String query) {
        String searchQuery = query.trim().toLowerCase();

        return (root, criteriaQuery, criteriaBuilder) -> criteriaBuilder.or(
                criteriaBuilder.like(criteriaBuilder.lower(root.get("firstName")), "%" + searchQuery + "%"),
                criteriaBuilder.like(criteriaBuilder.lower(root.get("lastName")), "%" + searchQuery + "%"),
                criteriaBuilder.like(
                        criteriaBuilder.function("str", String.class, root.get("employeeNumber")),
                        "%" + searchQuery + "%"));
    }

    private Specification<Employee> statusSpecification(EmployeeStatusEnum status) {
        return (root, criteriaQuery, criteriaBuilder) -> criteriaBuilder.equal(root.get("status"), status);
    }
}
