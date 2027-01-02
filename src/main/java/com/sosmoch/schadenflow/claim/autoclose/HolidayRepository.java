package com.sosmoch.schadenflow.claim.autoclose;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

interface HolidayRepository extends JpaRepository<Holiday, LocalDate> {
    @Query("select h.holidayDate from Holiday h where h.holidayDate between :from and :to")
    List<LocalDate> findDatesBetween(@Param("from") LocalDate from,@Param("to") LocalDate to);
}
