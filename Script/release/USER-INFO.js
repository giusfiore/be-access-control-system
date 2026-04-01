db.getSiblingDB("hs-acs").user.aggregate([
    {
        $addFields: {
            currentEngagement: {
                $arrayElemAt: [
                    {
                        $filter: {
                            input: {$ifNull: ["$hostUserInfo.engagements", []]},
                            cond: {
                                $and: [
                                    {$lte: ["$$this.checkIn", new Date()]},
                                    {$gte: ["$$this.checkOut", new Date()]}
                                ]
                            }
                        }
                    },
                    0
                ]
            },
            exploraAccount: {
                $cond: {
                    if: {
                        $gt: [
                            {
                                $size: {
                                    $filter: {
                                        input: {$ifNull: ["$providerMapping", []]},
                                        cond: {$eq: ["$$this.providerKey", "EXPLORA_OKTA"]}
                                    }
                                }
                            },
                            0
                        ]
                    },
                    then: true,
                    else: false
                }
            },
            contemporaryAccount: {
                $cond: {
                    if: {
                        $gt: [
                            {
                                $size: {
                                    $filter: {
                                        input: {$ifNull: ["$providerMapping", []]},
                                        cond: {$eq: ["$$this.providerKey", "CONTEMPORARY_ENTRA"]}
                                    }
                                }
                            },
                            0
                        ]
                    },
                    then: true,
                    else: false
                }
            }
        }
    },
    {
        $replaceRoot: {
            newRoot: {
                $mergeObjects: [
                    // Tutti i campi dell'engagement corrente
                    {$ifNull: ["$currentEngagement", {}]},
                    // Campi base del documento
                    {
                        _id: "$_id",
                        firstName: "$firstName",
                        lastName: "$lastName",
                        userType: "$userType",
                        employeeId: {
                            $cond: {
                                if: {$and: ["$hostUserInfo", "$hostUserInfo.employeeId"]},
                                then: "$hostUserInfo.employeeId",
                                else: -1
                            }
                        },
                        uiBusinessUnit: {
                            $cond: {
                                if: {$and: ["$hostUserInfo", "$hostUserInfo.uiBusinessUnit"]},
                                then: "$hostUserInfo.uiBusinessUnit",
                                else: null
                            }
                        },
                        exploraAccount: "$exploraAccount",
                        contemporaryAccount: "$contemporaryAccount"
                    }
                ]
            }
        }
    },
    {
        $project: {
            _id: 1,
            firstName: 1,
            lastName: 1,
            userType: 1,
            employeeId: 1,
            pelagoKey: 1,
            uiShip: 1,
            shipName: 1,
            checkIn: 1,
            checkOut: 1,
            uiBusinessUnit: 1,
            exploraAccount: 1,
            contemporaryAccount: 1
        }
    },
    {
        $out: {
            db: "hs-dashboard",
            coll: "userInfo"
        }
    }
]);