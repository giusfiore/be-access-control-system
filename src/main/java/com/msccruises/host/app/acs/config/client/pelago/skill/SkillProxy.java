package com.msccruises.host.app.acs.config.client.pelago.skill;

import com.msccruises.host.app.acs.config.client.pelago.skill.dto.SkillResponse;
import jakarta.validation.constraints.NotNull;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

import java.util.UUID;

public interface SkillProxy {
    @GetExchange("/know-language/{uiEmployee}")
    @Cacheable(cacheNames = "languages", key = "#uiEmployee")
    SkillResponse getKnowLanguages(@NotNull @PathVariable("uiEmployee") UUID uiEmployee);
}
