package com.msccruises.host.app.acs.entities.settings.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.lang.NonNull;

@Getter
@Setter
@Document
@NoArgsConstructor
@AllArgsConstructor
public class Setting {
    @Id
    private ObjectId id;

    private String key;
    private String label;
    private String defaultValue;
    private String validationRegex;
    private boolean required;
    private String group;
    private int groupOrder;

    public Setting(@NonNull String key,
                   String label,
                   String defaultValue,
                   String validationRegex,
                   boolean required,
                   String group,
                   int groupOrder) {
        this.id = new ObjectId();
        this.key = key.toLowerCase();
        this.label = label;
        this.defaultValue = defaultValue;
        this.validationRegex = validationRegex;
        this.required = required;
        this.group = group;
        this.groupOrder = groupOrder;
    }
}
