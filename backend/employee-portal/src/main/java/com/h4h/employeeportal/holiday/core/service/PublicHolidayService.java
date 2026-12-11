package com.h4h.employeeportal.holiday.core.service;

import com.h4h.employeeportal.shared.exception.OperationNotAllowedException;
import com.h4h.employeeportal.shared.exception.ResourceNotFoundException;
import com.h4h.employeeportal.holiday.core.client.NagerDateClient;
import com.h4h.employeeportal.holiday.core.dto.NagerHolidayDto;
import com.h4h.employeeportal.holiday.core.enumeration.PublicHolidaySourceEnum;
import com.h4h.employeeportal.shared.exception.ResourceAlreadyExistsException;
import com.h4h.employeeportal.holiday.core.model.PublicHoliday;
import com.h4h.employeeportal.holiday.core.repository.PublicHolidayRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PublicHolidayService {

    private final NagerDateClient nagerDateClient;
    private final PublicHolidayRepository publicHolidayRepository;

    public List<PublicHoliday> getHolidays(String countryCode, int year) {
        LocalDate startDate = LocalDate.of(year, 1, 1);
        LocalDate endDate = LocalDate.of(year, 12, 31);


        List<PublicHoliday> storedHolidays =
                publicHolidayRepository.findAllByCountryCodeAndDateBetweenAndSource(
                        countryCode,
                        startDate,
                        endDate,
                        PublicHolidaySourceEnum.NAGER);

        if (!storedHolidays.isEmpty()) {
            log.info("Using stored holidays for {} {}", countryCode, year);
            return storedHolidays;
        }

        List<NagerHolidayDto> nagerHolidays = nagerDateClient.getHolidays(countryCode, year);
        List<PublicHoliday> holidays = nagerHolidays.stream()
                .filter(this::nationalPublicHoliday)
                .map(this::mapToPublicHoliday)
                .toList();
        return publicHolidayRepository.saveAll(holidays);

    }

    @org.springframework.transaction.annotation.Transactional
    public int refreshHolidays(String countryCode,int year){
        var imported=nagerDateClient.getHolidays(countryCode,year).stream().filter(this::nationalPublicHoliday).toList();
        if(imported.isEmpty())throw new IllegalStateException("No national public holidays were returned. Saved holidays were kept; you can enter company holidays manually.");
        var old=publicHolidayRepository.findAllByCountryCodeAndDateBetweenAndSource(countryCode,LocalDate.of(year,1,1),LocalDate.of(year,12,31),PublicHolidaySourceEnum.NAGER);
        publicHolidayRepository.deleteAll(old);publicHolidayRepository.flush();
        int count=0;
        for(var dto:imported){if(!publicHolidayRepository.existsByCountryCodeAndDate(countryCode,dto.getDate())){publicHolidayRepository.save(mapToPublicHoliday(dto));count++;}}
        return count;
    }
    private boolean nationalPublicHoliday(NagerHolidayDto holiday){return Boolean.TRUE.equals(holiday.getNationalHoliday())&&holiday.getHolidayTypes()!=null&&holiday.getHolidayTypes().contains("Public");}

    public boolean isHoliday(LocalDate date,String countryCode) {

        getHolidays(countryCode,date.getYear());

        return publicHolidayRepository.existsByCountryCodeAndDate(countryCode,date);
    }
    public PublicHoliday createManualHoliday(PublicHoliday holiday) {

        String countryCode = normalizeCountryCode(holiday.getCountryCode());

        boolean holidayExists = publicHolidayRepository.existsByCountryCodeAndDate(
                countryCode,
                holiday.getDate()
        );

        if (holidayExists) {
            throw new ResourceAlreadyExistsException("publicHoliday.alreadyExists");
        }

        holiday.setCountryCode(countryCode);
        holiday.setSource(PublicHolidaySourceEnum.MANUAL);
        return publicHolidayRepository.save(holiday);
    }

    public List<PublicHoliday> getPublicHolidays(
            PublicHolidaySourceEnum source
    ) {
        if (source == null) {
            return publicHolidayRepository.findAll();
        }

        return publicHolidayRepository.findAllBySource(source);
    }

    public void deleteManualHoliday(UUID uuid) {

        PublicHoliday holiday = publicHolidayRepository.findById(uuid)
                .orElseThrow(() -> new ResourceNotFoundException("publicHoliday.notFound"));

        if (holiday.getSource() != PublicHolidaySourceEnum.MANUAL) {
            throw new OperationNotAllowedException(
                    "publicHoliday.deleteNotAllowed"
            );
        }

        publicHolidayRepository.delete(holiday);
    }

    public PublicHoliday getHolidayById(UUID uuid) {
        return publicHolidayRepository.findById(uuid)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "publicHoliday.notFound"
                ));
    }

    public PublicHoliday updateHoliday(PublicHoliday holiday) {

        String countryCode = normalizeCountryCode(holiday.getCountryCode());

        boolean holidayExists =
                publicHolidayRepository.existsByCountryCodeAndDateAndUuidNot(countryCode, holiday.getDate(), holiday.getUuid());

        if (holidayExists) {
            throw new ResourceAlreadyExistsException(
                    "publicHoliday.alreadyExists"
            );
        }

        holiday.setCountryCode(countryCode);
        holiday.setSource(PublicHolidaySourceEnum.MANUAL);

        return publicHolidayRepository.save(holiday);
    }



    private String normalizeCountryCode(String countryCode) {
        return countryCode.trim().toUpperCase();
    }

    private PublicHoliday mapToPublicHoliday(NagerHolidayDto dto){
        return PublicHoliday.builder()
                .countryCode(dto.getCountryCode())
                .date(dto.getDate())
                .name(dto.getName())
                .source(PublicHolidaySourceEnum.NAGER)
                .build();
    }

}
