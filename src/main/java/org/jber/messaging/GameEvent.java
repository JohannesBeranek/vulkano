package org.jber.messaging;

/**
 * Example of a value class for high-performance messaging.
 * Requires --enable-preview in JDK 25.
 */
public class GameEvent {
    private final String type;
    private final long timestamp;

    public GameEvent(String type, long timestamp) {
        this.type = type;
        this.timestamp = timestamp;
    }

    public String type() { return type; }
    public long timestamp() { return timestamp; }
}
