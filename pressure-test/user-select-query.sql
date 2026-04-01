SELECT employeeID
FROM (SELECT E.employeeID,
             ROW_NUMBER() OVER (PARTITION BY R2.uiSite ORDER BY R2.pkResource ) AS RowNum
      FROM [P4P-SCHEDULINGDB].Scheduling.ResourceItem RI
               JOIN [P4P-SCHEDULINGDB].Scheduling.Candidate C
                    ON RI.pkResourceItem = C.fkResourceItem
               JOIN [P4P-SCHEDULINGDB].Scheduling.Resource R2
                    ON RI.fkResource = R2.pkResource
               JOIN [P4O-EMPLOYEEDB].Employee.Employee E
                    ON C.uiEmployee = E.uiEmployee
      WHERE RI.fromDate < GETDATE()
        AND RI.toDate > GETDATE()
        AND RI.[delete] <> '1'
        AND C.utcDeselectDate IS NULL
        AND R2.uiSite IN (
                          '8551CA0F-E11E-435D-8AD9-1B840B08CFD9',
                          'EAF5BD10-5724-4CE0-A03C-237109474E5C',
                          '83C9BF7C-1164-4157-A63F-3686B175829F',
                          '9F405287-5B87-4DC5-9B16-3A9696BFBBD4',
                          '5D72005A-A6AC-48A9-B1A6-3C9C0FA5CDEC',
                          'BC8C57A6-DB87-4441-B27A-497AE3AD4E29',
                          '47552D81-278D-45ED-8189-61936C01095E',
                          '0111E18C-ADD8-45AC-84A3-639836169D21',
                          '1B62ED49-B84E-46B1-B5E8-77A40C464778',
                          '335375F1-72AC-4263-B5E8-7821A0DF90EC',
                          'E79F8007-33EE-4DE6-B3E7-8455E906534B',
                          '5B501259-6A44-4624-89C6-88FED1B3CDD8',
                          'D935F1D5-5F17-463C-9F57-8B13BC5C5B56',
                          '083DF28F-D5A7-438F-9578-A105883C1913',
                          '46D5D4AF-E82C-4983-A4CC-A168B1A0CD40',
                          '55FFEFCF-ED13-4F37-ABCB-B509E32628E2',
                          'D3B02AB3-251B-43FA-8FE6-C3F07E4971EF',
                          '5EC6E87D-883B-4CD0-AE9A-CDB9694054CB',
                          '86CF9391-40B7-47E6-80C1-D499879E8A6E',
                          '1C8C37B2-19AF-4CF5-9C7A-D53EF18D7A97',
                          '6AC43799-6765-419F-AC3F-E3F95209B486',
                          'F91AE6F9-9272-40E9-85CF-F67B7CB59EC9'
          )) AS SubQuery
WHERE RowNum <= 2
UNION
SELECT TOP (8) employeeID
FROM [P4O-EMPLOYEEDB].Employee.Employee E2
         JOIN [P4O-EMPLOYEEDB].Employee.Timeline T ON E2.pkEmployee = T.fkEmployee
         JOIN [P4O-EMPLOYEEDB].Employee.TimelineBlock B ON T.pkTimeline = B.fkTimeline
WHERE (B.fromDate < GETDATE() AND b.toDate > GETDATE())
  AND B.isDeleted = '0'
  AND B.fkHrStatus = 6
 