package com.msccruises.host.app.acs.services.organization;

import com.msccruises.host.app.acs.entities.org.OrganizationLevel;
import com.msccruises.host.app.acs.entities.org.OrganizationRepository;
import com.msccruises.host.app.acs.entities.user.host.Position;
import com.msccruises.host.app.acs.services.groups.dto.OrganizationScopeDto;
import com.msccruises.host.app.acs.services.organization.dto.OrganizationDto;
import com.msccruises.host.app.acs.services.organization.mapper.OrganizationMapper;
import com.msccruises.host.app.commons.error.ElementNotFoundException;
import lombok.AllArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.UUID;

@Component
@AllArgsConstructor
public class DefaultOrganizationService implements OrganizationService {
    private final OrganizationRepository organizationRepository;

    private final OrganizationMapper organizationMapper;

    @Override
    public Collection<OrganizationDto> findAllDto(@NonNull UUID uiBusinessUnit) {
        final var organization = organizationRepository.
                findAllByBusinessUnitId(uiBusinessUnit);

        return organizationMapper.toDto(organization);
    }

    @Override
    public OrganizationScopeDto findOrgScopeOrThrow(
            OrganizationLevel organizationLevel,
            UUID uiItem){
        final var section = organizationRepository.findSection(
                organizationLevel,
                uiItem
        ).orElseThrow(() -> {
            var message = String.format("Organization section not found by level: %s, uiItem: %s",
                    organizationLevel, uiItem);
            return new ElementNotFoundException(message);
        });

        return new OrganizationScopeDto(
                section.getName(),
                organizationLevel,
                uiItem);
    }

    @Override
    public Position findPositionByJob(UUID uiJob) {
        return organizationRepository
                .findFirstByJobId(uiJob)
                .map(Position::new)
                .orElseThrow(() -> new ElementNotFoundException("Position not found by job: " + uiJob));
    }
}
