package com.msccruises.host.app.acs.services.sync.engagement;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClients;
import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.UserRepository;
import com.msccruises.host.app.acs.entities.user.host.Position;
import com.msccruises.host.app.acs.entities.user.host.engagement.ContractStatus;
import com.msccruises.host.app.acs.entities.user.host.engagement.Engagement;
import com.msccruises.host.app.acs.entities.user.host.engagement.EngagementStatus;
import com.msccruises.host.app.acs.entities.user.host.engagement.FlowReasonChange;
import com.msccruises.host.app.acs.services.monitoring.AcsMonitoringService;
import com.msccruises.host.app.acs.services.organization.OrganizationService;
import com.msccruises.host.app.acs.services.sync.engagement.repositories.PelagoEngagementRepository;
import com.msccruises.host.app.acs.services.sync.engagement.repositories.entities.PelagoEngagement;
import com.msccruises.host.app.acs.utils.LoggingUtils;
import lombok.extern.slf4j.Slf4j;
import org.bson.UuidRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.msccruises.host.app.metrics.MonitoringConstant.CLUSTER_ENGAGEMENT;
import static org.springframework.data.mongodb.core.query.Criteria.where;

@Slf4j
@Service
public class DefaultEngagementSyncService implements EngagementSyncService {
    public static final String ENGAGEMENT_SYNC = "Engagement Sync";

    private final OrganizationService organizationService;

    private final PelagoEngagementRepository pelagoEngagementRepository;
    private final UserRepository userRepository;
    private final AcsMonitoringService monitoringService;
    private final MongoTemplate mongoTemplate;

    public DefaultEngagementSyncService(OrganizationService organizationService,
                                        PelagoEngagementRepository pelagoEngagementRepository,
                                        UserRepository userRepository,
                                        AcsMonitoringService monitoringService,
                                        @Value("${spring.data.mongodb.uri}") String mongoUri,
                                        @Value("${spring.data.mongodb.dashboard}") String databaseName) {
        final var settings = MongoClientSettings
                .builder()
                .applyConnectionString(new ConnectionString(mongoUri))
                .uuidRepresentation(UuidRepresentation.STANDARD)
                .build();

        this.mongoTemplate = new MongoTemplate(MongoClients.create(settings), databaseName);
        this.organizationService = organizationService;
        this.pelagoEngagementRepository = pelagoEngagementRepository;
        this.userRepository = userRepository;
        this.monitoringService = monitoringService;
    }

    @Async
    @Override
    public void syncEngagement() {
        final var hosts = userRepository.findAllHost()
                .stream()
                .filter(Objects::nonNull)
                .filter(user -> user.getHostUserInfo() != null)
                .filter(user -> user.getHostUserInfo().getUiEmployee() != null)
                .map(user -> new HostInfo(user.getId(), user.getHostUserInfo().getUiEmployee()))
                .toList();

        deleteEngagementMetrics();

        LoggingUtils.logFirstStage(ENGAGEMENT_SYNC);
        final var total = hosts.size();

        for (int current = 0; current < total; current = current + 1000) {
            final var end = Math.min(current + 1000, total);
            final var hostBatch = hosts.subList(current, end);
            final var hostUiEmployees = hostBatch
                    .stream()
                    .map(HostInfo::uiEmployee)
                    .toList();

            final var pelagoEngagements = pelagoEngagementRepository.getEngagements(hostUiEmployees);

            for (HostInfo host : hostBatch) {
                syncUserEngagements(host, pelagoEngagements.get(host.uiEmployee()));
                LoggingUtils.logStage(ENGAGEMENT_SYNC, current, total);
            }
        }
    }

    @Override
    public User syncEngagement(User user) {
        if (user.getHostUserInfo() == null || user.getHostUserInfo().getUiEmployee() == null)
            return user;
        LoggingUtils.logRetrievingAsset(ENGAGEMENT_SYNC);

        deleteEngagementMetrics(user);

        final var uiEmployee = user.getHostUserInfo().getUiEmployee();
        final var host = new HostInfo(user.getId(), uiEmployee);

        final var pelagoEngagements = pelagoEngagementRepository
                .getEngagements(List.of(uiEmployee))
                .get(uiEmployee);

        if (pelagoEngagements == null || pelagoEngagements.isEmpty()) {
            user.getHostUserInfo().setEngagements(List.of());
            return userRepository.save(user);
        }

        final var engagements = createEngagements(pelagoEngagements);

        engagements.forEach(engagement -> monitoringService.monitorEngagement(host.id(), engagement));

        user.getHostUserInfo().setEngagements(engagements);
        return userRepository.save(user);
    }

    private void deleteEngagementMetrics(User user) {
        final var keys = user
                .getHostUserInfo()
                .getEngagements()
                .stream()
                .map(Engagement::getPelagoKey)
                .collect(Collectors.toSet());

        final var criteria = new Criteria()
                .andOperator(
                        where("cluster").is(CLUSTER_ENGAGEMENT),
                        where("uiMonitoredEntity").in(keys));
        mongoTemplate.remove(new Query(criteria), "monitoredEntity");
    }

    private void deleteEngagementMetrics() {
        final var criteria = where("cluster").is(CLUSTER_ENGAGEMENT);
        mongoTemplate.remove(new Query(criteria), "monitoredEntity");
    }

    private void syncUserEngagements(HostInfo host, List<PelagoEngagement> pelagoEngagements) {
        if (pelagoEngagements == null || pelagoEngagements.isEmpty()) {
            updateUserEngagementsByUiEmployee(host.uiEmployee(), List.of());
            return;
        }

        final var engagements = createEngagements(pelagoEngagements);

        engagements.forEach(engagement -> monitoringService.monitorEngagement(host.id(), engagement));

        updateUserEngagementsByUiEmployee(host.uiEmployee(), engagements);
    }

    public void updateUserEngagementsByUiEmployee(UUID uiEmployee, List<Engagement> engagements) {
        final var query = new Query(where("hostUserInfo.uiEmployee").is(uiEmployee));
        final var update = new Update().set("hostUserInfo.engagements", engagements != null ? engagements : List.of());

        mongoTemplate.updateFirst(query, update, User.class);
    }


    private List<Engagement> createEngagements(List<PelagoEngagement> pelagoEngagements) {
        return pelagoEngagements
                .stream()
                .map(this::toEngagement)
                .filter(Objects::nonNull)
                .toList();
    }


    private Engagement toEngagement(PelagoEngagement pelagoEngagement) {
        final var pkCandidateStatus = pelagoEngagement.getPkCandidateStatus();
        final var engagementStatus = EngagementStatus.from(pkCandidateStatus);
        if (engagementStatus == null) {
            return null;
        }

        final var engagement = new Engagement();
        final var position = getPosition(pelagoEngagement.getUiJob());

        engagement.setUiBusinessUnit(pelagoEngagement.getUiBusinessUnit());
        engagement.setPelagoKey(pelagoEngagement.getPelagoKey());
        engagement.setStatus(engagementStatus);
        engagement.setUiShip(pelagoEngagement.getUiShip());
        engagement.setShipName(pelagoEngagement.getShipName());
        engagement.setCheckIn(pelagoEngagement.getCheckIn());
        engagement.setCheckOut(pelagoEngagement.getCheckOut());
        engagement.setPosition(position);
        engagement.setUiIpm(pelagoEngagement.getUiIpm());
        engagement.setHasTravelOut(EngagementStatus.hasTravelFromStatus(pkCandidateStatus));
        engagement.setContractUiFile(determineContractFile(pelagoEngagement));
        engagement.setContractStatus(determineContractStatus(pelagoEngagement));
        engagement.setUiRank(pelagoEngagement.getUiRank());
        engagement.setRankDescription(pelagoEngagement.getRankDescription());
        engagement.setUiFlowOutReason(pelagoEngagement.getUiFlowOutReason());

        engagement.setFlowReasonChange(pelagoEngagement.getIsFlowOutReasonChangeDismissal() ?
                FlowReasonChange.ALWAYS_DISMISSAL : FlowReasonChange.ALWAYS_END_OF_CONTRACT);

        engagement.setShownCheckOut(pelagoEngagement.getCheckOut());

        return engagement;
    }

    private UUID determineContractFile(PelagoEngagement pelagoEngagement) {
        if (pelagoEngagement.getCrewSignedContract() != null) {
            return pelagoEngagement.getCrewSignedContract();
        }
        if (pelagoEngagement.getAgencySignedContract() != null) {
            return pelagoEngagement.getAgencySignedContract();
        }
        return pelagoEngagement.getUnsignedContract();
    }

    private ContractStatus determineContractStatus(PelagoEngagement pelagoEngagement) {
        if (pelagoEngagement.getCrewSignedContract() != null) {
            return ContractStatus.SIGNED_BY_CREW;
        }
        if (pelagoEngagement.getAgencySignedContract() != null) {
            return ContractStatus.SIGNED_BY_AGENCY;
        }
        return ContractStatus.UNSIGNED;
    }

    private Position getPosition(UUID uiJob) {
        if (uiJob == null) {
            return null;
        }

        try {
            return organizationService.findPositionByJob(uiJob);
        } catch (Exception e) {
            log.error("Error while updating job for engagement: {}", uiJob, e);
            return null;
        }
    }

    private record HostInfo(UUID id, UUID uiEmployee) {}
}