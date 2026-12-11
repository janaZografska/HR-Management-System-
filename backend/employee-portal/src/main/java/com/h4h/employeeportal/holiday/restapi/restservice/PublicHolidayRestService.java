package com.h4h.employeeportal.holiday.restapi.restservice;

import com.h4h.employeeportal.holiday.core.enumeration.PublicHolidaySourceEnum;
import com.h4h.employeeportal.holiday.core.model.PublicHoliday;
import com.h4h.employeeportal.holiday.core.service.PublicHolidayService;
import com.h4h.employeeportal.holiday.restapi.dto.CreatePublicHolidayDto;
import com.h4h.employeeportal.holiday.restapi.dto.PublicHolidayDto;
import com.h4h.employeeportal.holiday.restapi.dto.UpdatePublicHolidayDto;
import com.h4h.employeeportal.holiday.restapi.mapper.PublicHolidayMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PublicHolidayRestService {

    private final PublicHolidayService publicHolidayService;
    private final PublicHolidayMapper publicHolidayMapper;

    public PublicHolidayDto createManualHoliday(CreatePublicHolidayDto dto) {

        PublicHoliday holiday = publicHolidayMapper.toEntity(dto);

        PublicHoliday savedHoliday = publicHolidayService.createManualHoliday(holiday);

        return publicHolidayMapper.toDto(savedHoliday);
    }

    public List<PublicHolidayDto>  getPublicHolidays(PublicHolidaySourceEnum source) {
        List<PublicHoliday> holidays =
                publicHolidayService.getPublicHolidays(source);

        return publicHolidayMapper.toDtoList(holidays);
    }

    public void deleteManualHoliday(UUID uuid) {
        publicHolidayService.deleteManualHoliday(uuid);
    }

    public PublicHolidayDto updateHoliday(UUID uuid, UpdatePublicHolidayDto dto) {

        PublicHoliday holiday = publicHolidayService.getHolidayById(uuid);

        publicHolidayMapper.updateEntity(dto, holiday);

        PublicHoliday updatedHoliday = publicHolidayService.updateHoliday(holiday);

        return publicHolidayMapper.toDto(updatedHoliday);
    }
}