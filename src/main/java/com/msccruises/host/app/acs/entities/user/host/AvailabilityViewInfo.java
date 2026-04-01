package com.msccruises.host.app.acs.entities.user.host;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityViewInfo {
    private LocalDate actual;
    private LocalDate lowerBound;
}
