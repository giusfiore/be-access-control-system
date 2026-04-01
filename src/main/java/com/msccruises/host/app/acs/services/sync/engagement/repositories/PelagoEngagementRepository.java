package com.msccruises.host.app.acs.services.sync.engagement.repositories;

import com.msccruises.host.app.acs.config.FlowReasonProperties;
import com.msccruises.host.app.acs.services.sync.engagement.repositories.entities.PelagoEngagement;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Component
@AllArgsConstructor
public class PelagoEngagementRepository {
    private static final String ENGAGEMENT_MASSIVE_QUERY = """
            SELECT c.uiEmployee                                                           as uiEmployee,
                   C.uiCandidates                                                         AS pelagoKey,
                   C.fkCandidateStatus                                                    as status,
                   S.uiShip                                                               AS uiShip,
                   BU.uiBusinessUnit                                                      AS uiBusinessUnit,
                   S.description                                                          AS shipName,
                   RI.fromDate                                                            AS checkIn,
                   RI.toDate                                                              AS checkOut,
                   R.uiPositionHistory                                                    AS uiJob,
                   I.uiIpm                                                                AS uiIpm,
                   CR.uiFile                                                              AS unsignedContract,
                   CR.uiFileSignedAgency                                                  AS agencySignedContract,
                   CR.uiFileSignedCrew                                                    AS crewSignedContract,
                   RA.uiRankAsContract                                                    AS uiRank,
                   RA.description                                                         AS rankDescription,
                   E.uiFlowReason_Out                                                     AS uiFlowOutReason,
                   IIF(E.uiFlowReason_Out IN (:endOfContractReasons), 0, 1)             AS isFlowOutReasonChangeDismissal
            FROM [P4P-SCHEDULINGDB].Scheduling.Candidate C
                     JOIN [P4P-SCHEDULINGDB].Scheduling.ResourceItem RI
                          ON C.fkResourceItem = RI.pkResourceItem
                     JOIN [P4P-SCHEDULINGDB].Scheduling.Resource R ON RI.fkResource = R.pkResource
                     JOIN [P4O-COMMONDB].Common.Ship S ON R.uiSite = S.uiShip
                     JOIN [P4O-COMMONDB].Common.BusinessUnit BU ON S.fkBusinessUnit = BU.pkBusinessUnit
                     LEFT JOIN [P4P-SCHEDULINGDB].Scheduling.Engagement E ON C.fkEngagement = E.pkEngagement
                     LEFT JOIN [P4P-SCHEDULINGDB].Scheduling.ContractRequestSnapshot CRS ON CRS.fkEngagement = E.pkEngagement
                     LEFT JOIN [P4O-ACCOUNTINGDB].Accounting.CrewContract CR ON CRS.uiCrewContract = CR.uiCrewContract
                     LEFT JOIN [P4O-ACCOUNTINGDB].Accounting.RankAsContract RA ON CR.fkRankAsContract = RA.pkRankAsContract
                     LEFT JOIN [P4O-EMPLOYEEDB].Employee.TimelineBlock TB
                               ON RI.uiResourceItem = TB.uiResouceItem AND TB.fkHrStatus = 4
                     LEFT JOIN [P4O-IPMDB].IPM.Ipm I ON TB.uiTimelineBlock = I.uiTimelineBlock
            WHERE RI.[delete] = '0'
              AND C.uiEmployee in (:uiEmployees)
              AND C.fkCandidateStatus > 2
              AND C.utcDeselectDate IS NULL
            ORDER BY C.uiEmployee, RI.fromDate DESC
            """;

    private static final int MAX_PARAMETER_COUNT = 2000;
    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final FlowReasonProperties flowReasonProperties;

    public Map<UUID, List<PelagoEngagement>> getEngagements(@NonNull List<UUID> uiEmployees) {
        if (uiEmployees.isEmpty()) {
            log.debug("Empty employee list provided, returning empty map");
            return Collections.emptyMap();
        }

        log.debug("Fetching engagements for {} employees", uiEmployees.size());

        try {
            if (uiEmployees.size() > MAX_PARAMETER_COUNT) {
                return getEngagementsInChunks(uiEmployees);
            }

            return executeEngagementQuery(uiEmployees);

        } catch (DataAccessException e) {
            log.error("Database error while fetching engagements for {} employees: {}",
                    uiEmployees.size(), e.getMessage(), e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error while fetching engagements for {} employees: {}",
                    uiEmployees.size(), e.getMessage(), e);
            throw new RuntimeException("Failed to fetch engagements", e);
        }
    }

    private Map<UUID, List<PelagoEngagement>> getEngagementsInChunks(List<UUID> uiEmployees) {
        log.info("Processing {} employees in chunks due to parameter limit", uiEmployees.size());

        Map<UUID, List<PelagoEngagement>> allEngagements = uiEmployees.stream()
                .collect(Collectors.toMap(uuid -> uuid, uuid -> List.of()));

        for (int i = 0; i < uiEmployees.size(); i += MAX_PARAMETER_COUNT) {
            int endIndex = Math.min(i + MAX_PARAMETER_COUNT, uiEmployees.size());
            List<UUID> chunk = uiEmployees.subList(i, endIndex);

            log.debug("Processing chunk {} of {} employees (total: {})",
                    (i / MAX_PARAMETER_COUNT) + 1, chunk.size(), uiEmployees.size());

            try {
                Map<UUID, List<PelagoEngagement>> chunkResults = executeEngagementQuery(chunk);
                allEngagements.putAll(chunkResults);
            } catch (Exception e) {
                log.error("Error processing chunk starting at index {}: {}", i, e.getMessage(), e);
            }
        }

        return allEngagements;
    }

    private Map<UUID, List<PelagoEngagement>> executeEngagementQuery(List<UUID> uiEmployees) {
        final var parameters = new MapSqlParameterSource()
                .addValue("uiEmployees", uiEmployees)
                .addValue("endOfContractReasons", flowReasonProperties.getEndOfContract());

        List<PelagoEngagement> results = jdbcTemplate.query(
                ENGAGEMENT_MASSIVE_QUERY,
                parameters,
                new EngagementRowMapper(flowReasonProperties));

        log.debug("Retrieved {} engagement records for {} employees", results.size(), uiEmployees.size());

        return results.stream()
                .collect(Collectors.groupingBy(PelagoEngagement::getUiEmployee));
    }

    private static class EngagementRowMapper implements RowMapper<PelagoEngagement> {
        private final FlowReasonProperties flowReasonProperties;

        public EngagementRowMapper(FlowReasonProperties flowReasonProperties) {
            this.flowReasonProperties = flowReasonProperties;
        }

        @Override
        public PelagoEngagement mapRow(ResultSet rs, int rowNum) throws SQLException {
            final var engagement = new PelagoEngagement();

            engagement.setUiEmployee(rs.getObject("uiEmployee", UUID.class));
            engagement.setPelagoKey(rs.getObject("pelagoKey", UUID.class));
            engagement.setPkCandidateStatus(rs.getInt("status"));
            engagement.setUiShip(rs.getObject("uiShip", UUID.class));
            engagement.setUiBusinessUnit(rs.getObject("uiBusinessUnit", UUID.class));
            engagement.setShipName(rs.getString("shipName"));

            // Handle potential null dates safely
            var checkInDate = rs.getDate("checkIn");
            if (checkInDate != null) {
                engagement.setCheckIn(checkInDate.toLocalDate());
            }

            var checkOutDate = rs.getDate("checkOut");
            if (checkOutDate != null) {
                engagement.setCheckOut(checkOutDate.toLocalDate());
            }

            engagement.setUiJob(rs.getObject("uiJob", UUID.class));
            engagement.setUiIpm(rs.getObject("uiIpm", UUID.class));

            // Map contract-related fields
            engagement.setUnsignedContract(rs.getObject("unsignedContract", UUID.class));
            engagement.setAgencySignedContract(rs.getObject("agencySignedContract", UUID.class));
            engagement.setCrewSignedContract(rs.getObject("crewSignedContract", UUID.class));
            engagement.setUiRank(rs.getObject("uiRank", UUID.class));
            engagement.setRankDescription(rs.getString("rankDescription"));
            engagement.setUiFlowOutReason(rs.getObject("uiFlowOutReason", UUID.class));

            // Handle boolean conversion safely - now using the helper method from FlowReasonProperties
            try {
                UUID flowOutReason = rs.getObject("uiFlowOutReason", UUID.class);
                engagement.setIsFlowOutReasonChangeDismissal(!flowReasonProperties.isEndOfContract(flowOutReason));
            } catch (SQLException e) {
                log.warn("Could not read isFlowOutReasonChangeDismissal for engagement {}, defaulting to false",
                        engagement.getPelagoKey());
                engagement.setIsFlowOutReasonChangeDismissal(false);
            }

            return engagement;
        }
    }
}