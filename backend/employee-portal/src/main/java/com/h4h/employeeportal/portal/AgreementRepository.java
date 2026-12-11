package com.h4h.employeeportal.portal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface AgreementRepository extends JpaRepository<Agreement, UUID> {
    List<Agreement> findAllByEmployeeUuid(UUID id);
}
