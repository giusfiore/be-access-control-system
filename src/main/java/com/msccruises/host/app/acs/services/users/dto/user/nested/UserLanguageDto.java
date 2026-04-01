package com.msccruises.host.app.acs.services.users.dto.user.nested;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class UserLanguageDto {
    private String language;
    private String level;
    private String levelDescription;
    private String source;
}
