package com.msccruises.host.app.acs.entities.org;

import com.msccruises.host.app.acs.config.mongo.UuidIdentifiedEntity;
import com.msccruises.host.app.acs.entities.org.section.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Collection;

@Getter
@Setter
@Document
@NoArgsConstructor
@AllArgsConstructor
public class Organization extends UuidIdentifiedEntity {
    private BusinessUnit businessUnit;
    private Division division;
    private SubDivision subDivision;
    private Department department;
    private SubDepartment subDepartment;
    private Job job;

    private Collection<Manager> managers;
}
