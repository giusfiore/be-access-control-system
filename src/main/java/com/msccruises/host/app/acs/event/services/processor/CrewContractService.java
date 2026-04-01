package com.msccruises.host.app.acs.event.services.processor;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.entities.user.UserRepository;
import com.msccruises.host.app.acs.entities.user.host.engagement.ContractStatus;
import com.msccruises.host.app.acs.entities.user.host.engagement.Engagement;
import com.msccruises.host.app.acs.event.services.contract.SyncProcessor;
import com.msccruises.host.app.acs.event.services.contract.dto.SyncChange;
import com.msccruises.host.app.acs.event.services.contract.dto.SyncRequest;
import com.msccruises.host.app.acs.event.services.contract.dto.SyncResult;
import com.msccruises.host.app.acs.event.services.processor.utils.SyncUtils;
import com.msccruises.hr.messaging.contract.accounting.CrewContractEvent;
import com.msccruises.hr.messaging.contract.accounting.CrewContractEventWrapper;
import lombok.AllArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.UUID;

@Service
@AllArgsConstructor
public class CrewContractService implements SyncProcessor<User, CrewContractEventWrapper> {
    private final UserRepository userRepository;

    @Override
    public SyncResult<User> apply(SyncRequest<User, CrewContractEventWrapper> syncRequest) {
        final var uiEmployee = syncRequest.event().getPayload().getUiEmployee();
        final var uiCandidate = syncRequest.event().getPayload().getUiCandidate();

        final var user = syncRequest.entity();
        final var hostUserInfo = user.getHostUserInfo();
        if (hostUserInfo == null)
            throw new IllegalStateException("HostUserInfo is missing for user with uiEmployee " + uiEmployee);


        // Find the engagement with the matching pelagoKey
        final var engagements = hostUserInfo.getEngagements();
        final var engagement = engagements.stream()
                .filter(e -> uiCandidate.equals(e.getPelagoKey()))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Engagement with pelagoKey " + uiCandidate + " not found."));

        final var syncChanges = getSyncChanges(engagement, syncRequest.event().getPayload());

        // Save the updated user
        return new SyncResult<>(user, syncChanges);
    }

    @NonNull
    private Collection<SyncChange> getSyncChanges(@NonNull Engagement engagement, @NonNull CrewContractEvent contractEvent) {
        final var changes = new ArrayList<SyncChange>();

        final var contractData = getRelevantContractData(contractEvent);
        final var contractUiFileChange = SyncUtils.compareAndGetMessage(
                "engagement[].contractUiFile",
                contractData.contractUiFile(),
                engagement.getContractUiFile());
        if (contractUiFileChange != null) {
            changes.add(contractUiFileChange);
            engagement.setContractUiFile(contractData.contractUiFile());
        }

        final var contractStatusChange = SyncUtils.compareAndGetMessage(
                "engagement[].contractStatus",
                contractData.contractStatus(),
                engagement.getContractStatus());
        if (contractStatusChange != null) {
            changes.add(contractStatusChange);
            engagement.setContractStatus(contractData.contractStatus());
        }

        final var rankData = getRankData(contractEvent);
        final var uiRankChange = SyncUtils.compareAndGetMessage(
                "engagement[].uiRank",
                rankData.uiRank(),
                engagement.getUiRank());
        if (uiRankChange != null) {
            changes.add(uiRankChange);
            engagement.setUiRank(rankData.uiRank());
        }

        final var rankDescriptionChange = SyncUtils.compareAndGetMessage(
                "engagement[].rankDescription",
                rankData.description(),
                engagement.getRankDescription());
        if (rankDescriptionChange != null) {
            changes.add(rankDescriptionChange);
            engagement.setRankDescription(rankData.description());
        }

        return changes;
    }

    private RankData getRankData(@NonNull CrewContractEvent contractEvent) {
        final var rank = contractEvent.getRank();
        if (rank == null)
            return new RankData(null, null);
        return new RankData(rank.getUiRank(), rank.getDescription());
    }

    private ContractData getRelevantContractData(CrewContractEvent contract) {
        if (contract.getUiFileSignedCrew() != null) {
            return new ContractData(contract.getUiFileSignedCrew(), ContractStatus.SIGNED_BY_CREW);
        }
        if (contract.getUiFileSignedAgency() != null) {
            return new ContractData(contract.getUiFileSignedAgency(), ContractStatus.SIGNED_BY_AGENCY);
        }
        if (contract.getUiFile() != null) {
            return new ContractData(contract.getUiFile(), ContractStatus.UNSIGNED);
        }
        return new ContractData(null, ContractStatus.UNSIGNED);
    }

    public record ContractData(UUID contractUiFile, ContractStatus contractStatus) {
    }

    public record RankData(UUID uiRank, String description) {
    }
}