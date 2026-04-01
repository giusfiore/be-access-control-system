package com.msccruises.host.app.acs.services.organization.mapper;

import com.msccruises.host.app.acs.entities.org.Organization;
import com.msccruises.host.app.acs.entities.org.OrganizationLevel;
import com.msccruises.host.app.acs.entities.org.OrganizationSection;
import com.msccruises.host.app.acs.services.organization.dto.OrganizationDto;
import org.mapstruct.Mapper;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.UUID;

@Mapper(componentModel = "spring", imports = {OrganizationLevel.class})
public interface OrganizationMapper {

    default Collection<OrganizationDto> toDto(Collection<Organization> organizations) {
        final var nodes = new HashMap<UUID, OrganizationDto>();
        final var root = new HashMap<UUID, OrganizationDto>();

        for (final var organization : organizations)
            processLevel(organization, nodes, root);

        return root.values();
    }

    default void processLevel(Organization organization,
                              HashMap<UUID, OrganizationDto> nodes,
                              HashMap<UUID, OrganizationDto> root) {
        final var division = organization.getDivision();
        final var divisionLevel = nodes
                .computeIfAbsent(division.getId(), id -> getOrganizationDto(division));
        root.put(division.getId(), divisionLevel);

        final var subDivision = organization.getSubDivision();
        final var subDivisionLevel = nodes
                .computeIfAbsent(subDivision.getId(), id -> getOrganizationDto(subDivision));
        divisionLevel.getChildren().add(subDivisionLevel);

        final var department = organization.getDepartment();
        final var departmentLevel = nodes
                .computeIfAbsent(department.getId(), id -> getOrganizationDto(department));
        subDivisionLevel.getChildren().add(departmentLevel);

        final var subDepartment = organization.getSubDepartment();
        final var subDepartmentLevel = nodes
                .computeIfAbsent(subDepartment.getId(), id -> getOrganizationDto(subDepartment));
        departmentLevel.getChildren().add(subDepartmentLevel);

        final var job = organization.getJob();
        final var jobLevel = nodes
                .computeIfAbsent(job.getId(), id -> getOrganizationDto(job));
        subDepartmentLevel.getChildren().add(jobLevel);
    }

    default OrganizationDto getOrganizationDto(OrganizationSection section) {
        if (section == null)
            return null;

        final var organizationDto = new OrganizationDto();

        final var isLeaf = OrganizationLevel.JOB.equals(section.getOrganizationLevel());
        final var children = isLeaf ? null : new HashSet<OrganizationDto>();

        organizationDto.setUiItem(section.getId());
        organizationDto.setName(section.getName());
        organizationDto.setIsVisible(section.isVisible());
        organizationDto.setIsLeaf(isLeaf);
        organizationDto.setOrganizationLevel(section.getOrganizationLevel());
        organizationDto.setChildren(children);

        return organizationDto;
    }
}
