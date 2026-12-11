package com.h4h.employeeportal.holiday.restapi.mapper;

import com.h4h.employeeportal.holiday.core.model.PublicHoliday;
import com.h4h.employeeportal.holiday.restapi.dto.CreatePublicHolidayDto;
import com.h4h.employeeportal.holiday.restapi.dto.PublicHolidayDto;
import com.h4h.employeeportal.holiday.restapi.dto.UpdatePublicHolidayDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PublicHolidayMapper {

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "source", ignore = true)
    PublicHoliday toEntity(CreatePublicHolidayDto dto);

    @Mapping(target = "uuid", ignore = true)
    @Mapping(target = "source", ignore = true)
    void updateEntity(UpdatePublicHolidayDto dto, @MappingTarget PublicHoliday holiday);

    PublicHolidayDto toDto(PublicHoliday holiday);

    List<PublicHolidayDto> toDtoList(List<PublicHoliday> holidays);
}