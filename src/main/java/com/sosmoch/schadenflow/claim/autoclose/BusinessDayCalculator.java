package com.sosmoch.schadenflow.claim.autoclose;


import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class BusinessDayCalculator {
    private final HolidayRepository holidays;

    LocalDate minusBusinessDays(LocalDate from, int days){
        if(days < 0) throw new IllegalArgumentException("days must not be negative");

        LocalDate windowStart = from.minusDays(days * 2L + 30);
        Set<LocalDate> holidayDates = new HashSet<>(holidays.findDatesBetween(windowStart, from));
        if(holidayDates.stream().noneMatch(d -> d.getYear() == from.getYear())){
            log.warn("No holidays stored for {}: only weekends are skipped. Add the year in a new migration.", from.getYear());
        }

        LocalDate date = from;
        int remaining = days;
        while (remaining > 0){
            date = date.minusDays(1);
            if(isBusinessDay(date, holidayDates)){
                remaining--;
            }
        }

        return date;
    }

    private static boolean isBusinessDay(LocalDate date, Set<LocalDate> holidayDates) {
        DayOfWeek day = date.getDayOfWeek();
        return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY && !holidayDates.contains(date);
    }
}
