package com.msccruises.host.app.acs.event.services.contract.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Collection;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SyncResult<T> {
    private T entity;
    private Collection<SyncChange> changes;
}
