package com.h4h.employeeportal.portal;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

@Entity
@Table(name = "portal_settings")
@Getter
@Setter
@NoArgsConstructor
public class PortalSettings {
    @Id
    private Integer id = 1;

    @NotBlank
    @Size(max = 150)
    private String companyName = "HR Portal";

    @NotNull
    @Pattern(regexp = "HR_ONLY|MANAGER_ONLY|MANAGER_OR_HR")
    private String approvalPolicy = "MANAGER_OR_HR";

    @Min(0)
    @Max(366)
    private int baseDays = 20;

    @Min(1)
    @Max(100)
    private int experienceYears = 5;

    @Min(1)
    @Max(12)
    private int carryoverMonth = 6;

    @Min(1)
    @Max(31)
    private int carryoverDay = 30;

    @NotNull
    @Pattern(regexp = "[A-Z]{2}")
    private String countryCode = "MK";
}
