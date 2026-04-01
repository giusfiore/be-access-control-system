package com.msccruises.host.app.acs.entities.org;

import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface OrganizationRepository extends MongoRepository<Organization, UUID> {
    List<Organization> findAllByBusinessUnitId(UUID uiBusinessUnit);

    default Optional<OrganizationSection> findSection(OrganizationLevel level, UUID uiItem){
        return switch (level) {
            case BUSINESS_UNIT -> findFirstByBusinessUnitId(uiItem).map(Organization::getBusinessUnit);
            case DIVISION -> findFirstByDivisionId(uiItem).map(Organization::getDivision);
            case SUB_DIVISION -> findFirstBySubDivisionId(uiItem).map(Organization::getSubDivision);
            case DEPARTMENT -> findFirstByDepartmentId(uiItem).map(Organization::getDepartment);
            case SUB_DEPARTMENT -> findFirstBySubDepartmentId(uiItem).map(Organization::getSubDepartment);
            case JOB -> findFirstByJobId(uiItem).map(Organization::getJob);
        };
    }

    Optional<Organization> findFirstByBusinessUnitId(UUID ui);

    Optional<Organization> findFirstByDivisionId(UUID ui);

    Optional<Organization> findFirstBySubDivisionId(UUID ui);

    Optional<Organization> findFirstByDepartmentId(UUID ui);

    Optional<Organization> findFirstBySubDepartmentId(UUID ui);

    Optional<Organization> findFirstByJobId(UUID ui);
}
