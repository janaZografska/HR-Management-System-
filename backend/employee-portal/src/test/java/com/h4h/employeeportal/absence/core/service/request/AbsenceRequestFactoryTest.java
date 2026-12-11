package com.h4h.employeeportal.absence.core.service.request;

import com.h4h.employeeportal.absence.core.enumeration.AbsenceRequestStatusEnum;
import com.h4h.employeeportal.absence.core.enumeration.AbsenceTypeEnum;
import com.h4h.employeeportal.absence.core.model.AbsenceRequest;
import com.h4h.employeeportal.absence.core.service.request.creator.CommonAbsenceRequestCreator;
import com.h4h.employeeportal.absence.core.service.request.creator.VacationAbsenceRequestCreator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AbsenceRequestFactoryTest {

    @Mock
    private VacationAbsenceRequestCreator vacationAbsenceRequestCreator;

    @Mock
    private CommonAbsenceRequestCreator commonAbsenceRequestCreator;

    @InjectMocks
    private AbsenceRequestFactory absenceRequestFactory;

    private AbsenceRequest absenceRequest;

    @BeforeEach
    void setUp() {
        absenceRequest = AbsenceRequest.builder()
                .uuid(UUID.randomUUID())
                .absenceUuid(UUID.randomUUID())
                .absenceRequestStatus(AbsenceRequestStatusEnum.PENDING)
                .build();
    }

    @Test
    void getCreator_shouldReturnVacationCreatorForVacation() {
        AbsenceRequestCreator result =
                absenceRequestFactory.getCreator(AbsenceTypeEnum.VACATION);

        assertSame(vacationAbsenceRequestCreator, result);
    }

    @Test
    void getCreator_shouldReturnCommonCreatorForSickLeave() {
        AbsenceRequestCreator result =
                absenceRequestFactory.getCreator(AbsenceTypeEnum.SICK_LEAVE);

        assertSame(commonAbsenceRequestCreator, result);
    }

    @Test
    void getCreator_shouldReturnCommonCreatorForMedicalLeave() {
        AbsenceRequestCreator result =
                absenceRequestFactory.getCreator(AbsenceTypeEnum.MEDICAL_LEAVE);

        assertSame(commonAbsenceRequestCreator, result);
    }

    @Test
    void getCreator_shouldReturnCommonCreatorForMaternityLeave() {
        AbsenceRequestCreator result =
                absenceRequestFactory.getCreator(AbsenceTypeEnum.MATERNITY_LEAVE);

        assertSame(commonAbsenceRequestCreator, result);
    }

    @Test
    void getCreator_shouldReturnCommonCreatorForPaternityLeave() {
        AbsenceRequestCreator result =
                absenceRequestFactory.getCreator(AbsenceTypeEnum.PATERNITY_LEAVE);

        assertSame(commonAbsenceRequestCreator, result);
    }

    @Test
    void getCreator_shouldReturnCommonCreatorForOther() {
        AbsenceRequestCreator result =
                absenceRequestFactory.getCreator(AbsenceTypeEnum.OTHER);

        assertSame(commonAbsenceRequestCreator, result);
    }

    @Test
    void approveAbsenceRequest_shouldDelegateVacationToVacationCreator() {
        absenceRequest.setType(AbsenceTypeEnum.VACATION);

        AbsenceRequest approvedRequest = AbsenceRequest.builder()
                .uuid(absenceRequest.getUuid())
                .absenceUuid(absenceRequest.getAbsenceUuid())
                .type(AbsenceTypeEnum.VACATION)
                .absenceRequestStatus(AbsenceRequestStatusEnum.APPROVED)
                .build();

        when(vacationAbsenceRequestCreator.approveAbsenceRequest(absenceRequest))
                .thenReturn(approvedRequest);

        AbsenceRequest result =
                absenceRequestFactory.approveAbsenceRequest(absenceRequest);

        assertSame(approvedRequest, result);

        verify(vacationAbsenceRequestCreator)
                .approveAbsenceRequest(absenceRequest);
    }

    @Test
    void approveAbsenceRequest_shouldDelegateOtherToCommonCreator() {
        absenceRequest.setType(AbsenceTypeEnum.OTHER);

        AbsenceRequest approvedRequest = AbsenceRequest.builder()
                .uuid(absenceRequest.getUuid())
                .employeeUuid(UUID.randomUUID())
                .type(AbsenceTypeEnum.OTHER)
                .absenceRequestStatus(AbsenceRequestStatusEnum.APPROVED)
                .build();

        when(commonAbsenceRequestCreator.approveAbsenceRequest(absenceRequest))
                .thenReturn(approvedRequest);

        AbsenceRequest result =
                absenceRequestFactory.approveAbsenceRequest(absenceRequest);

        assertSame(approvedRequest, result);

        verify(commonAbsenceRequestCreator)
                .approveAbsenceRequest(absenceRequest);
    }
}