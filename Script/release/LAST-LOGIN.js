db.getSiblingDB("hs-dashboard").monitoredAction.aggregate([
    {
        $match: {
            cluster: "User",
            action: "get"
        }
    },
    {
        $sort: {
            uiUser: 1,
            timestamp: -1
        }
    },
    {
        $group: {
            _id: "$uiUser",
            lastLogin: {$first: "$timestamp"}

        }
    },
    {
        $merge: {
            into: {db: "hs-dashboard", coll: "userInfo"},
            on: "_id",
            whenMatched: "merge",
            whenNotMatched: "discard"
        }
    }
]);
