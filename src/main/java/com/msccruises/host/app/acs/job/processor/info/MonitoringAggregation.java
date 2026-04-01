package com.msccruises.host.app.acs.job.processor.info;

import com.msccruises.host.app.acs.entities.user.ProviderMapping;
import com.msccruises.host.app.acs.entities.user.User;
import org.springframework.lang.Nullable;

public record MonitoringAggregation(User user, @Nullable ProviderMapping contemporary, @Nullable ProviderMapping explora) {
}
