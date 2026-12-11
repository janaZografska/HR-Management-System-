package com.h4h.employeeportal.absence.restapi.mapper;

import com.h4h.employeeportal.absence.core.enumeration.AbsenceRecordStatusEnum;
import com.h4h.employeeportal.absence.core.model.AbsenceRequest;
import com.h4h.employeeportal.absence.restapi.dto.AbsenceRecordDto;
import com.h4h.employeeportal.employee.core.model.Employee;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.time.temporal.ChronoUnit;

@Mapper(componentModel = "spring")
public interface AbsenceRecordMapper {

    @Mapping(target = "id", source = "absenceRequest.uuid")
    @Mapping(target = "employeeId", source = "employee.uuid")
    @Mapping(target = "employeeName", expression = "java(employee.getFirstName() + \" \" + employee.getLastName())")
    @Mapping(target = "employeeNumber", source = "employee.employeeNumber")
    @Mapping(target = "type", source = "absenceRequest.type")
    @Mapping(target = "startDate", source = "absenceRequest.fromDate")
    @Mapping(target = "endDate", source = "absenceRequest.toDate")
    @Mapping(target = "days", expression = "java(calculateDays(absenceRequest))")
    @Mapping(target = "status", expression = "java(calculateStatus(absenceRequest))")
    AbsenceRecordDto toDto(AbsenceRequest absenceRequest, Employee employee);

    default Long calculateDays(AbsenceRequest absenceRequest) {
        if (absenceRequest.getToDate() == null) {
            return null;
        }

        return ChronoUnit.DAYS.between(
                absenceRequest.getFromDate(),
                absenceRequest.getToDate()
        ) + 1;
    }

    default AbsenceRecordStatusEnum calculateStatus(AbsenceRequest absenceRequest) {
        return absenceRequest.getToDate() == null
                ? AbsenceRecordStatusEnum.ONGOING
                : AbsenceRecordStatusEnum.CLOSED;
    }
}