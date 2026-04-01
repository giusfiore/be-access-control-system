db.getSiblingDB("hs-acs").userPolicy.insertOne({
  "_id": "PERSONAL_DATA",
  "globalPolicy": "ENABLED",
  "shipRestrictionEnabled": false,
  "jobRestrictionEnabled": false,
  "employeeIdRestrictionEnabled": true,
  "manningAgencyRestrictionEnabled": false,
  "nationalityRestrictionEnabled": false,
  "engagementRestrictionEnabled": false,
  "enabledShip": [],
  "enabledJob": [],
  "enabledEmployeeId": [
    789,
    131291,
    135368,
    4169,
    74644,
    146474,
    29067,
    68901,
    63840,
    285792,
    42394,
    250206,
    79455
  ],
  "enabledManningAgency": [
    UUID("fc347556-6648-40bc-b1e7-29a01e7f3fa5"),
    UUID("bef029f2-83ab-4e40-ae16-cad8a9c7c458")
  ],
  "enabledNationality": [
    UUID("8cb00f90-7434-4ef0-81df-c192ef434a79"),
    UUID("12fd2a63-7ef2-492a-8000-72722b57cbe3")
  ],
  "enabledEngagement": [],
  "engagementFutureMonths": 3
})