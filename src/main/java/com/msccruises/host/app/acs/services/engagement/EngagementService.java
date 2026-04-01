package com.msccruises.host.app.acs.services.engagement;

import com.msccruises.host.app.acs.services.engagement.dto.*;
import com.msccruises.host.app.acs.services.engagement.rto.EngagementProposalResponseRto;
import jakarta.validation.Valid;
import com.msccruises.host.app.acs.services.engagement.dto.EngagementDetailDto;
import com.msccruises.host.app.acs.services.engagement.dto.EngagementResponseDto;
import com.msccruises.host.app.acs.services.engagement.dto.FileResponseDto;

import java.util.List;
import java.util.UUID;

public interface EngagementService {
    EngagementResponseDto getEngagements();

    EngagementDetailDto getEngagement(UUID engagementUi);

    FileResponseDto downloadContractFile(UUID contractPdf);

    FileResponseDto downloadDisembarkationLetterFile(UUID disembarkationLetterPdf);

    EngagementProposalResponseDto respondToEngagementProposal(UUID uiUser, UUID uiEngagement, @Valid EngagementProposalResponseRto request);
}