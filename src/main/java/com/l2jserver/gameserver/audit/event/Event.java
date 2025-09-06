package com.l2jserver.gameserver.audit.event;

import java.time.Instant;
import java.util.UUID;

// Базовый класс всех событий
public abstract class Event {
    protected final UUID eventId;
    protected final Instant timestamp;

    public Event() {
        this.eventId = UUID.randomUUID();
        this.timestamp = Instant.now();
    }

    public UUID getEventId() {
        return eventId;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    // Метод для сериализации в JSON для ClickHouse
    public abstract String toJson();
}
