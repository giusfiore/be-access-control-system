package com.msccruises.host.app.acs.entities.user.host;

import com.msccruises.host.app.acs.entities.user.host.engagement.Engagement;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.lang.NonNull;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
public class HostUserInfo {
    private UUID uiEmployee;

    private UUID uiBusinessUnit;

    private Integer employeeId;

    private AvailabilityViewInfo availabilityViewInfo;

    private List<Engagement> engagements;

    public Engagement getLastEngagement() {
        final var today = LocalDate.now();
        return getEngagements()
                .stream()
                .filter(engagement -> today.isAfter(engagement.getCheckOut()))
                .max(Comparator.comparing(Engagement::getCheckOut))
                .orElse(null);
    }

    public Engagement getNextEngagement() {
        final var today = LocalDate.now();
        return getEngagements()
                .stream()
                .filter(engagement -> today.isBefore(engagement.getCheckIn()))
                .min(Comparator.comparing(Engagement::getCheckIn))
                .orElse(null);
    }

    public Engagement getActualEngagement() {
        final var today = LocalDate.now();
        return getEngagements()
                .stream()
                .filter(engagement -> !today.isBefore(engagement.getCheckIn()))
                .filter(engagement -> !today.isAfter(engagement.getCheckOut()))
                .findFirst()
                .orElse(null);
    }

    public HostUserInfo(UUID uiBusinessUnit,
                        UUID uiEmployee,
                        Integer employeeId) {
        this.uiBusinessUnit = uiBusinessUnit;
        this.uiEmployee = uiEmployee;
        this.employeeId = employeeId;
        this.engagements = new ArrayList<>();
    }

    public HostUserInfo() {
        this.engagements = new ArrayList<>();
    }

    @NonNull
    public List<Engagement> getEngagements() {
        if (engagements == null)
            engagements = new ArrayList<>();

        return engagements;
    }

    public AvailabilityViewInfo getAvailabilityViewInfo() {
        if (availabilityViewInfo == null)
            availabilityViewInfo = new AvailabilityViewInfo();

        return availabilityViewInfo;
    }
}
