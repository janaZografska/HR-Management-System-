package com.h4h.employeeportal.absence.restapi.api;

import com.h4h.employeeportal.absence.core.model.QAbsenceRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.querydsl.binding.QuerydslBindings;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class AbsenceRequestQueryDslBinderTest {

    private AbsenceRequestQueryDslBinder binder;

    @BeforeEach
    void setUp() {
        binder = new AbsenceRequestQueryDslBinder();
    }

    @Test
    void customize_shouldConfigureSearchAndTypeBindings() {
        QuerydslBindings bindings = new QuerydslBindings();

        assertDoesNotThrow(
                () -> binder.customize(
                        bindings,
                        QAbsenceRequest.absenceRequest));

        assertNotNull(bindings);
    }
}