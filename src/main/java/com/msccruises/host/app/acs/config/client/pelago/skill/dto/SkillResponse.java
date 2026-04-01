package com.msccruises.host.app.acs.config.client.pelago.skill.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class SkillResponse {
    private List<KnowLanguageDto> result;
}
