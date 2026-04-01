package com.msccruises.host.app.acs.job.processor.info;

import com.msccruises.host.app.acs.entities.user.User;
import com.msccruises.host.app.acs.job.adapter.Member;

public record AggregatedData(Member member, User user) {
}
