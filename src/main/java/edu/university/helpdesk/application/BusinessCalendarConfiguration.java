package edu.university.helpdesk.application;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import edu.university.helpdesk.domain.BusinessCalendar;

/** FS-02 A-13: the public holidays of the business calendar come from the configuration. */
@Configuration
public class BusinessCalendarConfiguration {

    @Bean
    BusinessCalendar businessCalendar(@Value("${helpdesk.public-holidays}") List<String> publicHolidays) {
        return new BusinessCalendar(publicHolidays.stream()
                .map(String::trim)
                .map(LocalDate::parse)
                .collect(Collectors.toUnmodifiableSet()));
    }
}
