package com.css.challenge.client;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

/**
 * Action is a json-friendly representation of an action.
 */
public class Action {

    private final long timestamp;
    private final String id;
    private final ActionType action;
    private final StorageType target;

    public Action(Instant timestamp, String id, ActionType action, StorageType target) {
        this.timestamp = ChronoUnit.MICROS.between(Instant.EPOCH, timestamp);
        this.id = id;
        this.action = action;
        this.target = target;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public String getId() {
        return id;
    }

    public ActionType getAction() {
        return action;
    }

    public StorageType getTarget() {
        return target;
    }

    @Override
    public String toString() {
        return "{timestamp: "
                + timestamp
                + ", id: "
                + id
                + ", action: "
                + action
                + ", target: "
                + target
                + "}";
    }
}
