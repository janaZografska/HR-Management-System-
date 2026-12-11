package com.h4h.employeeportal.portal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TemplateRepository extends JpaRepository<DocumentTemplate, UUID> {}
