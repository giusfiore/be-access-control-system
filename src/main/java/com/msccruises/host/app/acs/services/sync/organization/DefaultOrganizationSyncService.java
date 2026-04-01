package com.msccruises.host.app.acs.services.sync.organization;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Sets;
import com.msccruises.host.app.acs.entities.org.BusinessUnit;
import com.msccruises.host.app.acs.entities.org.Manager;
import com.msccruises.host.app.acs.entities.org.Organization;
import com.msccruises.host.app.acs.entities.org.OrganizationRepository;
import com.msccruises.host.app.acs.entities.org.section.*;
import com.msccruises.host.app.acs.services.sync.SyncFailure;
import com.msccruises.host.app.acs.services.sync.SyncResult;
import com.msccruises.host.app.acs.services.sync.organization.repositories.PelagoOrganizationRepository;
import com.msccruises.host.app.acs.services.sync.organization.repositories.entities.ManagerMapping;
import com.msccruises.host.app.acs.services.sync.organization.repositories.entities.ManagerMappingInfo;
import com.msccruises.host.app.acs.services.sync.organization.repositories.entities.PelagoOrganizationSection;
import com.msccruises.host.app.acs.utils.LoggingUtils;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

import static com.msccruises.host.app.acs.Constant.EXPLORA_UI;

@Slf4j
@Service
@AllArgsConstructor
public class DefaultOrganizationSyncService implements OrganizationSyncService {
    public static final String ORGANIZATION_SYNC = "Organization Sync";
    private final PelagoOrganizationRepository pelagoOrganizationRepository;
    private final OrganizationRepository organizationRepository;

    @Async
    @Override
    public void syncOrganization(UUID uiBusinessUnit) {
        LoggingUtils.logRetrievingAsset(ORGANIZATION_SYNC);
        final var pelagoOrganization = getPelagoOrganizationMap(uiBusinessUnit);
        final var managersMapping = getManagersMapping(uiBusinessUnit);
        final var organization = getHostAppOrganization(uiBusinessUnit);
        final var organizationsSet = OrganizationsSet.compute(pelagoOrganization, organization);

        LoggingUtils.logFirstStage(ORGANIZATION_SYNC);
        final var creationResult = createOrUpdate(organizationsSet.toUpdate(), managersMapping);
        final var deleteResult = delete(organizationsSet.toDelete());

        LoggingUtils.logStage(ORGANIZATION_SYNC, 1, 1);
        log.info("Sync result: {}, {}", creationResult, deleteResult);
    }

    private ArrayListMultimap<UUID, ManagerMapping> getManagersMapping(UUID uiBusinessUnit) {
        final var managerRelationTopics = ManagerMappingInfo
                .fromBusinessUnit(uiBusinessUnit);

        if (managerRelationTopics.isEmpty())
            return ArrayListMultimap.create();

        final var managerMapping = pelagoOrganizationRepository.getManagerMapping(managerRelationTopics);

        return managerMapping
                .stream()
                .map(org -> Map.entry(org.getUiJob(), org))
                .collect(ArrayListMultimap::create,
                        (map, entry) -> map.put(entry.getKey(), entry.getValue()),
                        ArrayListMultimap::putAll);
    }

    private Map<UUID, Organization> getHostAppOrganization(UUID uiBusinessUnit) {
        return organizationRepository
                .findAllByBusinessUnitId(uiBusinessUnit)
                .stream()
                .map(org -> Map.entry(org.getId(), org))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private Map<UUID, PelagoOrganizationSection> getPelagoOrganizationMap(UUID uiBusinessUnit) {
        return pelagoOrganizationRepository
                .getOrganization(uiBusinessUnit)
                .stream()
                .map(org -> Map.entry(org.getUiJob(), org))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private SyncResult delete(Collection<Organization> hostAppOnly) {
        final var success = new HashSet<UUID>();
        final var failure = new HashSet<SyncFailure>();

        for (Organization organization : hostAppOnly) {
            try {
                organizationRepository.delete(organization);
                success.add(organization.getId());
            } catch (Exception e) {
                final var syncFailure = new SyncFailure(organization.getId(), e.getMessage());
                failure.add(syncFailure);
            }
        }

        return new SyncResult("delete", success, failure);
    }

    private SyncResult createOrUpdate(Collection<OrganizationTuple> pelagoOnly, ArrayListMultimap<UUID, ManagerMapping> managersMapping) {
        final var success = new HashSet<UUID>();
        final var failure = new HashSet<SyncFailure>();

        for (OrganizationTuple pelagoOrg : pelagoOnly) {
            final var pelagoOrganizationSection = pelagoOrg.pelagoOrganization();
            final var uiJob = pelagoOrganizationSection.getUiJob();
            try {
                final var newOrganization = getOrganization(pelagoOrganizationSection, managersMapping);

                organizationRepository.save(newOrganization);

                success.add(uiJob);
            } catch (Exception e) {
                final var syncFailure = new SyncFailure(uiJob, e.getMessage());
                failure.add(syncFailure);
            }
        }

        return new SyncResult("creation", success, failure);
    }

    private Organization getOrganization(PelagoOrganizationSection pelagoOrg,
                                         ArrayListMultimap<UUID, ManagerMapping> managersMapping) {
        final var uiJob = pelagoOrg.getUiJob();
        final var uiBusinessUnit = pelagoOrg.getUiBusinessUnit();

        final var isDivisionVisible = !EXPLORA_UI.equals(uiBusinessUnit);

        final var businessUnit = new BusinessUnit(uiBusinessUnit, pelagoOrg.getBusinessUnitName());
        final var job = new Job(pelagoOrg.getUiJob(), pelagoOrg.getJobName(), pelagoOrg.getFrontline(), pelagoOrg.getLevel());
        final var subDepartment = new SubDepartment(pelagoOrg.getUiSubDepItem(), pelagoOrg.getSubDepName());
        final var department = new Department(pelagoOrg.getUiDepItem(), pelagoOrg.getDepName());
        final var subDivision = new SubDivision(pelagoOrg.getUiSubDivItem(), pelagoOrg.getSubDivName());
        final var division = new Division(pelagoOrg.getUiDivItem(), pelagoOrg.getDivName(), isDivisionVisible);

        final var managerMappings = managersMapping.get(uiJob);
        final var managers = managerMappings.isEmpty()
                ? new ArrayList<Manager>(0)
                : computeManagers(managerMappings);

        final var organization = new Organization(
                businessUnit,
                division,
                subDivision,
                department,
                subDepartment,
                job,
                managers);

        organization.setId(uiJob);

        return organization;
    }

    private Collection<Manager> computeManagers(List<ManagerMapping> managerMapping) {
        return managerMapping
                .stream()
                .map(mapping -> {
                    final var managerMappingInfo = ManagerMappingInfo
                            .fromTopic(mapping.getTopic());
                    return new Manager(managerMappingInfo.getManagerTopic(), mapping.getManagerName(), mapping.getUiManager());
                })
                .toList();
    }

    private record OrganizationsSet(Collection<OrganizationTuple> toUpdate,
                                    Collection<Organization> toDelete) {

        public static OrganizationsSet compute(Map<UUID, PelagoOrganizationSection> pelagoOrganization,
                                               Map<UUID, Organization> hostAppOrganization) {
            final var hostAppOnly = Sets.difference(hostAppOrganization.keySet(), pelagoOrganization.keySet())
                    .stream()
                    .map(hostAppOrganization::get)
                    .collect(Collectors.toSet());

            final var toUpdate = new ArrayList<OrganizationTuple>(pelagoOrganization.size());
            for (PelagoOrganizationSection org : pelagoOrganization.values()) {
                final var hostAppOrg = hostAppOrganization.get(org.getUiJob());
                toUpdate.add(new OrganizationTuple(org, hostAppOrg));
            }

            return new OrganizationsSet(toUpdate, hostAppOnly);
        }
    }

    private record OrganizationTuple(PelagoOrganizationSection pelagoOrganization,
                                     Organization hostAppOrganization) {
    }
}
