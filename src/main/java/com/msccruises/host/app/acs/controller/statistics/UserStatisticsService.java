package com.msccruises.host.app.acs.controller.statistics;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClients;
import org.bson.Document;
import org.bson.UuidRepresentation;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component
public class UserStatisticsService {
    private final MongoTemplate mongoTemplate;

    public UserStatisticsService(@Value("${spring.data.mongodb.uri}") String mongoUri,
                                 @Value("${spring.data.mongodb.dashboard}") String databaseName) {
        final var settings = MongoClientSettings
                .builder()
                .applyConnectionString(new ConnectionString(mongoUri))
                .uuidRepresentation(UuidRepresentation.STANDARD)
                .build();

        this.mongoTemplate = new MongoTemplate(MongoClients.create(settings), databaseName);
    }

    public List<StatisticsResult> getUserStatistics(Instant from, Instant to) {
        List<Document> pipeline = Arrays.asList(
                Document.parse("""
                          {
                          $addFields: {
                            hasAccount: {
                              $cond: {
                                if: {
                                  $eq: [
                                    "$uiBusinessUnit",
                                    UUID(
                                      "8fc1ea2d-0247-4ccd-869b-632714a3af80"
                                    )
                                  ]
                                },
                                then: {
                                  $ifNull: [
                                    "$contemporaryAccount",
                                    false
                                  ]
                                },
                                else: {
                                  $cond: {
                                    if: {
                                      $eq: [
                                        "$uiBusinessUnit",
                                        UUID(
                                          "417E1B5E-9F84-450C-AB49-01D03584D166"
                                        )
                                      ]
                                    },
                                    then: {
                                      $ifNull: [
                                        "$exploraAccount",
                                        false
                                      ]
                                    },
                                    else: false
                                  }
                                }
                              }
                            },
                            displayShipName: {
                              $cond: {
                                if: {
                                  $or: [
                                    {
                                      $eq: [
                                        {
                                          $type: "$shipName"
                                        },
                                        "missing"
                                      ]
                                    },
                                    {
                                      $eq: ["$shipName", null]
                                    },
                                    {
                                      $eq: ["$shipName", undefined]
                                    },
                                    {
                                      $eq: ["$shipName", ""]
                                    }
                                  ]
                                },
                                then: {
                                  $cond: {
                                    if: {
                                      $eq: [
                                        "$uiBusinessUnit",
                                        UUID(
                                          "8fc1ea2d-0247-4ccd-869b-632714a3af80"
                                        )
                                      ]
                                    },
                                    then: "ASHORE - CONTEMPORARY",
                                    else: {
                                      $cond: {
                                        if: {
                                          $eq: [
                                            "$uiBusinessUnit",
                                            UUID(
                                              "417E1B5E-9F84-450C-AB49-01D03584D166"
                                            )
                                          ]
                                        },
                                        then: "ASHORE - EXPLORA",
                                        else: "ASHORE - UNKNOWN"
                                      }
                                    }
                                  }
                                },
                                else: "$shipName"
                              }
                            }
                          }
                        }"""),
                Document.parse("""
                            {
                            $group: {
                              _id: "$displayShipName",
                              userOnBoard: {
                                $sum: 1
                              },
                              usersWithAccount: {
                                $sum: {
                                  $cond: {
                                    if: {
                                      $eq: ["$hasAccount", true]
                                    },
                                    then: 1,
                                    else: 0
                                  }
                                }
                              }
                              usersWithLogin: {
                                $sum: {
                                  $cond: {
                                    if: {
                                      $and: [
                                        {
                                          $ne: [
                                            {
                                              $type: "$lastLogin"
                                            },
                                            "missing"
                                          ]
                                        },
                                        {
                                          $ne: ["$lastLogin", null]
                                        },
                                        {
                                          $ne: ["$lastLogin", undefined]
                                        }
                                      ]
                                    },
                                    then: 1,
                                    else: 0
                                  }
                                }
                              },
                              userWithLoginInTimeRange: {
                              $sum: {
                                $cond: {
                                  if: {
                                    $and: [
                                      {
                                        $ne: ["$lastLogin", null]
                                      },
                                      {
                                        $ne: ["$lastLogin", undefined]
                                      },
                                      {
                                        $gte: [ "$lastLogin", ISODate('%s') ]
                                      },
                                      {
                                        $lte: ["$lastLogin", ISODate('%s')]
                                      }
                                    ]
                                  },
                                  then: 1,
                                  else: 0
                                }
                              }
                            }
                          }
                        }""".formatted(from, to)),
                Document.parse("""
                           {
                          $sort: {
                            userWithLoginInTimeRange: -1,
                            usersWithLogin: -1
                          }
                        }"""),
                Document.parse("""
                            {
                            $project: {
                              _id: 0,
                              shipName: "$_id",
                              userOnBoard: 1,
                              usersWithAccount: 1,
                              usersWithLogin: 1,
                              userWithLoginInTimeRange: 1
                            }
                          }
                        """));

        return mongoTemplate.getCollection("userInfo")
                .aggregate(pipeline, Document.class)
                .into(new ArrayList<>())
                .stream()
                .map(d -> new StatisticsResult(
                        d.get("shipName", String.class),
                        d.get("userOnBoard", Integer.class),
                        d.get("usersWithAccount", Integer.class),
                        d.get("usersWithLogin", Integer.class),
                        d.get("userWithLoginInTimeRange", Integer.class)))
                .toList();

    }
}