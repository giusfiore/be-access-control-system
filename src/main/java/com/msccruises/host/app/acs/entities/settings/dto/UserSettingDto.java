package com.msccruises.host.app.acs.entities.settings.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class UserSettingDto {
    @Schema(description = "This field contains name of a group of setting",
            example = "Ship Money")
    private String group;
    @Schema(description = "This field contains order id of this setting in the group",
            example = "3")
    private int groupOrder;
    @Schema(description = "This field contains the key of the user setting",
            example = "User Setting Key")
    private String key;
    @Schema(description = "This field contains the label of the user setting",
            example = "User Setting Label")
    private String label;
    @Schema(description = "This field contains the default value of the user setting",
            example = "User Setting Default Value")
    private String value;
    @Schema(description = "This field contains the validation regex of the user setting",
            example = "User Setting Validation Regex")
    private String validationRegex;
    @Schema(description = "This field contains state if the setting was set by the user",
            example = "true")
    private boolean setByUser;
}
