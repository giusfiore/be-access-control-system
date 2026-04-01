package com.msccruises.host.app.acs.services.sync.organization.repositories;

import com.msccruises.host.app.acs.entities.org.Frontline;
import com.msccruises.host.app.acs.services.sync.organization.repositories.entities.ManagerMapping;
import com.msccruises.host.app.acs.services.sync.organization.repositories.entities.ManagerMappingInfo;
import com.msccruises.host.app.acs.services.sync.organization.repositories.entities.PelagoOrganizationSection;
import lombok.AllArgsConstructor;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Component
@AllArgsConstructor
public class PelagoOrganizationRepository {
    public static final String MANAGER_QUERY = """
            SELECT DISTINCT ph.uiPositionHistory        AS uiJob,
                   phManager.uiPositionHistory AS uiManager,
                   phManager.name              AS managerName,
                   topic.description           AS topic
            FROM [P4P-ORGANISATIONDB].Organisation.PositionHistory ph
            JOIN [P4P-ORGANISATIONDB].Organisation.ReportTo rt
                   ON ph.pkPositionHistory = rt.fkPositionHistory_reporter
            JOIN [P4P-ORGANISATIONDB].Organisation.ReportTopic topic
                   ON rt.fkReportTopic = topic.pkReportTopic
            JOIN [P4P-ORGANISATIONDB].Organisation.ReportRole role
                   ON topic.pkReportTopic = role.fkReportTopic
            JOIN [P4P-ORGANISATIONDB].Organisation.PositionHistory phManager
                   ON rt.fkPositionHistory_reportTo = phManager.pkPositionHistory
            WHERE topic.description IN (:topics)
                AND (:uiPositionHistory IS NULL OR ph.uiPositionHistory = :uiPositionHistory)
            """;

    private static final String ORGANIZATION_QUERY = """
            SELECT ph.uiPositionHistory AS uiJob,
                   jobLevel.description AS level,
                   ph.frontLine         AS frontline,
                   itemJob.name         AS jobName,
                   itemSubDep.uiItem    AS uiSubDepItem,
                   itemSubDep.name      AS subDepName,
                   itemDep.uiItem       AS uiDepItem,
                   itemDep.name         AS depName,
                   itemSubDiv.uiItem    AS uiSubDivItem,
                   itemSubDiv.name      AS subDivName,
                   itemDiv.uiItem       AS uiDivItem,
                   itemDiv.name         AS divName,
                   BU.uiBusinessUnit    AS uiBusinessUnit,
                   BU.description       AS businessUnitName
            FROM [P4P-ORGANISATIONDB].Organisation.PositionHistory ph
            LEFT JOIN [P4P-ORGANISATIONDB].Organisation.JobLevel jobLevel
                 ON ph.fkJobLevel = jobLevel.pkJobLevel
            JOIN [P4P-ORGANISATIONDB].Organisation.Item itemJob ON ph.fkItem = itemJob.pkItem
            JOIN [P4P-ORGANISATIONDB].Organisation.Organization orgJob
                 ON itemJob.pkItem = orgJob.fkItem
            JOIN [P4P-ORGANISATIONDB].Organisation.Site jobSite
                 ON orgJob.fkSite = jobSite.pkSite
            JOIN [P4O-COMMONDB].Common.Ship S
                 ON jobSite.uiSite = S.uiShip
            JOIN [P4O-COMMONDB].Common.BusinessUnit BU
                 ON S.fkBusinessUnit = BU.pkBusinessUnit
            JOIN [P4P-ORGANISATIONDB].Organisation.Organization orgSubDep
                 ON orgJob.fkOrganization = orgSubDep.pkOrganization
            JOIN [P4P-ORGANISATIONDB].Organisation.Item itemSubDep
                 ON orgSubDep.fkItem = itemSubDep.pkItem
            JOIN [P4P-ORGANISATIONDB].Organisation.Organization orgDep
                 ON orgSubDep.fkOrganization = orgDep.pkOrganization
            JOIN [P4P-ORGANISATIONDB].Organisation.Item itemDep
                 ON orgDep.fkItem = itemDep.pkItem
            JOIN [P4P-ORGANISATIONDB].Organisation.Organization orgSubDiv
                 ON orgDep.fkOrganization = orgSubDiv.pkOrganization
            JOIN [P4P-ORGANISATIONDB].Organisation.Item itemSubDiv
                 ON orgSubDiv.fkItem = itemSubDiv.pkItem
            JOIN [P4P-ORGANISATIONDB].Organisation.Organization orgDiv
                 ON orgSubDiv.fkOrganization = orgDiv.pkOrganization
            JOIN [P4P-ORGANISATIONDB].Organisation.Item itemDiv
                 ON orgDiv.fkItem = itemDiv.pkItem
            WHERE jobSite.isVirtual = 1
              AND BU.uiBusinessUnit = :uiBusinessUnit
            """;

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public List<PelagoOrganizationSection> getOrganization(UUID uiBusinessUnit) {
        final var parameters = new MapSqlParameterSource()
                .addValue("uiBusinessUnit", uiBusinessUnit);

        return jdbcTemplate.query(
                ORGANIZATION_QUERY,
                parameters,
                new OrganizationSectionRowMapper());
    }

    public List<ManagerMapping> getManagerMapping(Collection<ManagerMappingInfo> managerRelationTopics) {
        return getManagerMapping(managerRelationTopics, null);
    }

    public List<ManagerMapping> getManagerMapping(Collection<ManagerMappingInfo> managerRelationTopics, UUID uiPositionHistory) {
        final var topics = managerRelationTopics
                .stream()
                .map(ManagerMappingInfo::getTopic)
                .toList();

        final var parameters = new MapSqlParameterSource()
                .addValue("topics", topics)
                .addValue("uiPositionHistory", uiPositionHistory);

        return jdbcTemplate.query(
                MANAGER_QUERY,
                parameters,
                new ManagerMappingRowMapper());
    }

    private static class OrganizationSectionRowMapper implements RowMapper<PelagoOrganizationSection> {
        @Override
        public PelagoOrganizationSection mapRow(ResultSet rs, int rowNum) throws SQLException {
            PelagoOrganizationSection section = new PelagoOrganizationSection();
            section.setUiJob(rs.getObject("uiJob", UUID.class));
            section.setLevel(rs.getString("level"));
            section.setFrontline(Frontline.fromKey(rs.getString("frontline")));
            section.setJobName(rs.getString("jobName"));
            section.setUiSubDepItem(rs.getObject("uiSubDepItem", UUID.class));
            section.setSubDepName(rs.getString("subDepName"));
            section.setUiDepItem(rs.getObject("uiDepItem", UUID.class));
            section.setDepName(rs.getString("depName"));
            section.setUiSubDivItem(rs.getObject("uiSubDivItem", UUID.class));
            section.setSubDivName(rs.getString("subDivName"));
            section.setUiDivItem(rs.getObject("uiDivItem", UUID.class));
            section.setDivName(rs.getString("divName"));
            section.setUiBusinessUnit(rs.getObject("uiBusinessUnit", UUID.class));
            section.setBusinessUnitName(rs.getString("businessUnitName"));
            return section;
        }
    }

    private static class ManagerMappingRowMapper implements RowMapper<ManagerMapping> {
        @Override
        public ManagerMapping mapRow(ResultSet rs, int rowNum) throws SQLException {
            ManagerMapping mapping = new ManagerMapping();
            mapping.setUiJob(rs.getObject("uiJob", UUID.class));
            mapping.setUiManager(rs.getObject("uiManager", UUID.class));
            mapping.setManagerName(rs.getString("managerName"));
            mapping.setTopic(rs.getString("topic"));
            return mapping;
        }
    }
}
