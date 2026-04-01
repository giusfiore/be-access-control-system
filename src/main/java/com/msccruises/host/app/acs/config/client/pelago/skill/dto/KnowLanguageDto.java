package com.msccruises.host.app.acs.config.client.pelago.skill.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class KnowLanguageDto {
    private LanguageDto language;
    private LevelLanguageDto levelLanguage;
    private String note;
    private SourceInfoDto sourceInfo;
    private String user;
    private LocalDateTime utcDate;
    private String uiDocument;
}
