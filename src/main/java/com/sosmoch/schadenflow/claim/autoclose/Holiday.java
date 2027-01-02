package com.sosmoch.schadenflow.claim.autoclose;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "holidays")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Holiday {
    @Id
    @Column(name = "holiday_date")
    private LocalDate holidayDate;

    @Column(nullable = false, length = 100)
    private String name;
}
