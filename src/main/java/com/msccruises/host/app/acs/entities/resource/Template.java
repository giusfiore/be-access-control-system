package com.msccruises.host.app.acs.entities.resource;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Set;

@Getter
@Setter
@Document
@NoArgsConstructor
@AllArgsConstructor
public class Template {
    private String name;
    private Set<String> grants;
}
