package com.msccruises.host.app.acs.services.monitoring.impl;

import com.msccruises.host.app.acs.config.client.pelago.processor.dto.OktaAccountInfoRto;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.host.Position;
import com.msccruises.host.app.acs.entities.user.host.engagement.Engagement;
import com.msccruises.host.app.acs.event.services.contract.SyncRepository;
import com.msccruises.host.app.acs.services.monitoring.AcsMonitoringService;
import com.msccruises.host.app.commons.error.ServiceException;
import com.msccruises.host.app.metrics.contract.EntityInfo;
import com.msccruises.host.app.metrics.contract.MonitoringInfo;
import com.msccruises.host.app.metrics.contract.PositionInfo;
import com.msccruises.host.app.metrics.contract.StatusInfo;
import com.msccruises.host.app.metrics.service.MonitoringService;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.lang.NonNull;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Objects;
import java.util.UUID;

import static com.msccruises.host.app.acs.Constant.CONTEMPORARY_UI;
import static com.msccruises.host.app.acs.Constant.EXPLORA_UI;
import static com.msccruises.host.app.metrics.MonitoringConstant.*;

@Component
@AllArgsConstructor
public class DefaultAcsMonitoringService implements AcsMonitoringService {
    private final SyncRepository<User> repository;
    private final MonitoringService monitoringService;


    @Override
    public void monitorEngagement(UUID uiUser, Engagement engagement) {
        final var position = engagement.getPosition();
        final var zoneId = ZoneOffset.UTC;
        final var metadata = new HashMap<String, Object>();

        metadata.put("checkIn", engagement.getCheckIn().atStartOfDay(zoneId).toInstant());
        metadata.put("checkOut", engagement.getCheckOut().atTime(LocalTime.MAX).atZone(zoneId).toInstant());

        monitoringService.monitorEntity(
                new EntityInfo(
                        CLUSTER_ENGAGEMENT,
                        engagement.getPelagoKey(),
                        metadata,
                        engagement.getUiShip()),
                new MonitoringInfo(
                        position.getUiBusinessUnit(),
                        uiUser,
                        CLIENT_TYPE_API,
                        CLIENT_SOURCE_SERVICE,
                        getPosition(position),
                        null));
    }

    @Override
    public void deleteMonitoredEngagement(UUID uiUser, Engagement engagement) {
        monitoringService.deleteMonitoredEntity(CLUSTER_ENGAGEMENT, engagement.getPelagoKey());
    }

    private static String getStatusName(UUID uiBusinessUnit) {
        if (EXPLORA_UI.equals(uiBusinessUnit))
            return PROPERTY_OKTA_ACCOUNT;

        if (CONTEMPORARY_UI.equals(uiBusinessUnit))
            return "entra-account";

        throw new ServiceException("Unknown business unit: " + uiBusinessUnit, HttpStatus.BAD_REQUEST);
    }

    @Override
    public void monitorActivity(OktaAccountInfoRto request) {
        final var user = repository
                .findBySyncId(request.getUiEmployee())
                .orElseThrow(() -> new ServiceException("User not found", HttpStatus.NOT_FOUND));

        final var uiUser = user.getId();
        final var position = getPositionInfo(user);

        final var pelagoActivity = request.getActive();
        final var oktaActivity = user.getOktaActivity();
        if (Objects.equals(pelagoActivity, oktaActivity))
            return;

        user.setOktaActivity(pelagoActivity);
        repository.save(user);
        monitorStatus(
                EXPLORA_UI,
                PROPERTY_ACTIVITY,
                uiUser,
                String.valueOf(pelagoActivity),
                position);
    }

    @Override
    public void monitorAccount(@NonNull UUID uiBusinessUnit,
                               @NonNull User user,
                               @Nullable String accountReference) {
        final var statusName = getStatusName(uiBusinessUnit);
        final var position = getPositionInfo(user);
        monitorStatus(
                uiBusinessUnit,
                statusName,
                user.getId(),
                Objects.requireNonNullElse(accountReference, "missing"),
                position);
    }

    private void monitorStatus(UUID uiBusinessUnit,
                               String property,
                               UUID uiUser,
                               String status,
                               PositionInfo position) {
        monitoringService.monitorStatus(
                new StatusInfo(
                        CLUSTER_USER,
                        property,
                        uiUser,
                        status,
                        null,
                        null,
                        null),
                new MonitoringInfo(
                        uiBusinessUnit,
                        uiUser,
                        CLIENT_TYPE_API,
                        CLIENT_SOURCE_SERVICE,
                        position,
                        null));
    }

    private PositionInfo getPositionInfo(User user) {
        var hostUserInfo = user.getHostUserInfo();
        if (hostUserInfo == null)
            return new PositionInfo();

        final var lastEngagement = hostUserInfo.getLastEngagement();

        if (lastEngagement == null)
            return new PositionInfo();

        return getPosition(lastEngagement.getPosition());
    }

    private PositionInfo getPosition(Position position) {
        final var positionInfo = new PositionInfo();

        positionInfo.setUiDivision(position.getUiDivision());
        positionInfo.setUiSubDivision(position.getUiSubDivision());
        positionInfo.setUiDepartment(position.getUiDepartment());
        positionInfo.setUiSubDepartment(position.getUiSubDepartment());
        positionInfo.setUiJob(position.getUiJob());

        return positionInfo;
    }
}
