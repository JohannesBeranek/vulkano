package org.jber.messaging;

import java.util.function.Consumer;

/**
 * Central messaging system for inter-module communication.
 */
public interface MessageBus {
    /**
     * Publishes a message to all subscribers of the given type.
     */
    <T> void publish(T message);

    /**
     * Subscribes to messages of a specific type.
     */
    <T> void subscribe(Class<T> type, Consumer<T> handler);

    /**
     * Unsubscribes a specific handler from messages of a specific type.
     */
    <T> void unsubscribe(Class<T> type, Consumer<T> handler);
}
