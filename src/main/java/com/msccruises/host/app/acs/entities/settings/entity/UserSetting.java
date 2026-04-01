package com.msccruises.host.app.acs.entities.settings.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.UUID;

@Getter
@Setter
@Document
@NoArgsConstructor
@AllArgsConstructor
public class UserSetting {
    @Id
    private ObjectId id;

    private UUID uiUser;
    private Integer employeeId;
    private String key;
    private String label;
    private String value;
    private String validationRegex;
    private String group;
    private int groupOrder;
    private Boolean setByUser;

    public UserSetting(UUID uiUser,
                       Integer employeeId,
                       String key,
                       String label,
                       String value,
                       String validationRegex,
                       boolean setByUser,
                       String group,
                       int groupOrder) {
        this.id = new ObjectId();
        this.uiUser = uiUser;
        this.employeeId = employeeId;
        this.key = key;
        this.label = label;
        this.value = value;
        this.validationRegex = validationRegex;
        this.setByUser = setByUser;
        this.group = group;
        this.groupOrder = groupOrder;
    }
}
