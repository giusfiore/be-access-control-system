package com.msccruises.host.app.acs.entities.userUpdate;

import com.msccruises.host.app.acs.config.mongo.UuidIdentifiedEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdate extends UuidIdentifiedEntity {

    @Field("uiUser")
    private UUID uiUser;

    @Field("address")
    private String address;

    @Field("personalEmail")
    private String personalEmail;

    @Field("emergencyEmail")
    private String emergencyEmail;

    @Field("emergencyRelationship")
    private String emergencyRelationship;

    @Field("emergencyContactName")
    private String emergencyContactName;

    @Field("telephoneNumber")
    private String telephoneNumber;

    @Field("emergencyNumber")
    private String emergencyNumber;

    @Field("status")
    private UserUpdateStatus status;

    @Field("submittedBy")
    private UUID submittedBy;

    @Field("approvedBy")
    private UUID approvedBy;

    @Field("approvedAt")
    private Instant approvedAt;

    @Field("rejectionReason")
    private String rejectionReason;

    @Field("notes")
    private String notes;

    @Field("pelagoStagingId")
    private UUID pelagoStagingId;

    @Field("pelagoStatus")
    private String pelagoStatus;

    @Field("originalValues")
    private OriginalPersonalInfo originalValues;

    @Field("createdAt")
    private Instant createdAt;

    @Field("updatedAt")
    private Instant updatedAt;
}