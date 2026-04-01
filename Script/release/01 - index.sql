CREATE INDEX ContractRequestSnapshot_fkEngagement_index
    ON [P4P-SCHEDULINGDB].Scheduling.ContractRequestSnapshot (fkEngagement, uiCrewContract)
GO

CREATE INDEX idx_resource_item_pairing
    ON [P4O-EMPLOYEEDB].Employee.TimelineBlock (uiResouceItem, fkHrStatus, uiTimelineBlock)
GO

CREATE INDEX idx_selected_candidate_employee_status
    ON [P4P-SCHEDULINGDB].Scheduling.Candidate (uiEmployee)
    INCLUDE (fkResourceItem, fkEngagement, uiCandidates, fkCandidateStatus)
    WHERE utcDeselectDate IS NULL
        AND fkCandidateStatus > 2;

