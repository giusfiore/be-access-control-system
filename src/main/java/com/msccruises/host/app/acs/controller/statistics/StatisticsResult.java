package com.msccruises.host.app.acs.controller.statistics;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsResult {
    private String shipName;
    private Integer userOnBoard;
    private Integer usersWithAccount;
    private Integer usersWithLogin;
    private Integer userWithLoginInTimeRange;
}
