package com.h4h.employeeportal.absence.restapi.api;

import com.h4h.employeeportal.absence.core.model.QAbsence;
import org.springframework.data.querydsl.binding.QuerydslBinderCustomizer;
import org.springframework.data.querydsl.binding.QuerydslBindings;

public class AbsenceQueryDslBinder implements QuerydslBinderCustomizer<QAbsence> {

    @Override
    public void customize(QuerydslBindings bindings, QAbsence absence) {

        bindings.excludeUnlistedProperties(true);

        bindings.bind(absence.employee.firstName).as("employeeName").first((path, value) -> {
            String term = value.trim();

            return path.concat(" ")
                    .concat(absence.employee.lastName)
                    .containsIgnoreCase(term)
                    .or(absence.employee.lastName.concat(" ").concat(path).containsIgnoreCase(term));
        });

        bindings.bind(absence.employee.employeeNumber).as("employeeNumber").first((path, value) -> path.stringValue()
                .contains(value.toString()));
    }
}
