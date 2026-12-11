package com.h4h.employeeportal.portal;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class PolicyService {
    private final PortalSettingsRepository repository;

    public PortalSettings get() {
        return repository.findById(1).orElseGet(PortalSettings::new);
    }

    public LocalDate expiry(int year) {
        var p = get();
        return LocalDate.of(year, p.getCarryoverMonth(), p.getCarryoverDay());
    }
}
