package com.eventflow.enums;

public enum EventStatus {
    DRAFT, UPCOMING, ONGOING, COMPLETED, CANCELLED;

    public boolean acceptsRegistrations() {
        return this == UPCOMING || this == ONGOING;
    }
}
