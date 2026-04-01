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
public class SettingRto {
    @Schema(description = "This field must contains the label of the setting",
            example = "Setting Label")
    private String label;
    @Schema(description = "This field must contains the default value of the setting",
            example = "Setting Default Value")
    private String defaultValue;
    @Schema(description = "This field must contains the validation regex of the setting",
            example = "Setting Validation Regex")
    private String validationRegex;
    @Schema(description = "This field must contains the required status of the setting",
            example = "true")
    private Boolean required;
    @Schema(description = "This field contains name of a group of setting",
            example = "Ship Money")
    private String group;
    @Schema(description = "This field contains order id of this setting in the group",
            example = "3")
    private int groupOrder;
}
