# DB hs-acs

// user
db.user.createIndex({"isActive": 1, "isDeleted": 1, "hostUserInfo.engagements.uiShip":1,"hostUserInfo.engagements.uiBusinessUnit":1, "hostUserInfo.engagements.status":1},{"name":"activeShipBuStatus" });