package com.h4h.employeeportal.portal;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PhotoRepository extends JpaRepository<ProfilePhoto, UUID> {}
