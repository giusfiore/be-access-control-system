package com.msccruises.host.app.acs.event.services.processor.utils;

import com.msccruises.host.app.acs.event.services.contract.dto.Action;
import com.msccruises.host.app.acs.event.services.contract.dto.SyncChange;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@UtilityClass
public class SyncUtils {
    public static <T> Collection<SyncChange> compareAndGetMessages(String collectionName,
                                                                   Collection<T> oldElements,
                                                                   Collection<T> newElements) {
        final var oldElementsSet = new HashSet<>(oldElements);
        final var newElementsSet = new HashSet<>(newElements);

        boolean areEquals = oldElementsSet.equals(newElementsSet);

        if (areEquals)
            return List.of();

        final var removedElements = new HashSet<>(oldElementsSet);
        removedElements.removeAll(newElementsSet);

        final var addedElements = new HashSet<>(newElementsSet);
        addedElements.removeAll(oldElementsSet);

        final var changes = new ArrayList<SyncChange>();

        for (T removedElement : removedElements)
            changes.add(new SyncChange(collectionName, Action.DELETE, removedElement, null));

        for (T addedElement : addedElements)
            changes.add(new SyncChange(collectionName, Action.ADD, null, addedElement));

        return changes;
    }

    public static String getSyncChangesMessage(Collection<SyncChange> allChanges) {
        final var changesMap = new HashMap<String, Map<Action, List<SyncChange>>>();

        for (SyncChange change : allChanges) {
            final var subjectAndAction = change.field();

            changesMap
                    .computeIfAbsent(subjectAndAction, k -> new HashMap<>())
                    .computeIfAbsent(change.action(), k -> new ArrayList<>())
                    .add(change);
        }

        StringBuilder message = new StringBuilder();

        for (Map.Entry<String, Map<Action, List<SyncChange>>> stringMapEntry : changesMap.entrySet()) {
            final var subject = stringMapEntry.getKey();
            final var actions = stringMapEntry.getValue();

            message.append("##> ")
                    .append(subject)
                    .append(": ");

            for (Map.Entry<Action, List<SyncChange>> actionSyncChangeEntry : actions.entrySet()) {
                final var action = actionSyncChangeEntry.getKey();
                final var changes = actionSyncChangeEntry.getValue();

                message.append("- ")
                        .append(action)
                        .append(": ")

                        .append(changes.stream()
                                .map(SyncChange::toString)
                                .collect(Collectors.joining(", ")))
                        .append("; ");

                for (SyncChange change : changes) {
                    message
                            .append(change.oldValue())
                            .append(" -> ")
                            .append(change.newValue());
                }

                message.append(". ");
            }
        }

        return message.toString();
    }

    public static <T> SyncChange compareAndGetMessage(String fieldName,
                                                      T oldElement,
                                                      T newElement) {
        return Objects.equals(oldElement, newElement)
                ? null
                : new SyncChange(fieldName, Action.UPDATE, oldElement, newElement);
    }
}
