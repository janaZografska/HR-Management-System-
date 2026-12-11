package com.h4h.employeeportal.absence.restapi.api;

import com.h4h.employeeportal.absence.core.model.QAbsenceRequest;
import org.springframework.data.querydsl.binding.QuerydslBinderCustomizer;
import org.springframework.data.querydsl.binding.QuerydslBindings;

public class AbsenceRequestQueryDslBinder implements QuerydslBinderCustomizer<QAbsenceRequest> {

    @Override
    public void customize(QuerydslBindings bindings, QAbsenceRequest absenceRequest) {
        bindings.excludeUnlistedProperties(true);

        bindings.bind(absenceRequest.employee.firstName).as("search").first((path, value) -> {
            String term = value.trim();

            return path.concat(" ")
                    .concat(absenceRequest.employee.lastName)
                    .containsIgnoreCase(term)
                    .or(absenceRequest.employee.lastName
                            .concat(" ")
                            .concat(path)
                            .containsIgnoreCase(term))
                    .or(absenceRequest.employee.employeeNumber
                            .stringValue()
                            .contains(term));
        });

        bindings.including(absenceRequest.type);
    }
}