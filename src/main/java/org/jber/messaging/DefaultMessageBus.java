package org.jber.messaging;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

/**
 * A simple, high-performance (concurrent) implementation of MessageBus.
 * Designed to work well with virtual threads and multiple publishers/subscribers.
 */
public class DefaultMessageBus implements MessageBus {
    private final Map<Class<?>, List<Consumer<?>>> subscribers = new ConcurrentHashMap<>();

    @Override
    @SuppressWarnings("unchecked")
    public <T> void publish(T message) {
        if (message == null) return;
        List<Consumer<?>> handlers = subscribers.get(message.getClass());
        if (handlers != null) {
            // High performance: simple iteration. 
            // CopyOnWriteArrayList ensures thread-safety during iteration without locking.
            for (Consumer<?> handler : handlers) {
                try {
                    ((Consumer<T>) handler).accept(message);
                } catch (Exception e) {
                    System.err.println("Error in message handler: " + e.getMessage());
                }
            }
        }
    }

    @Override
    public <T> void subscribe(Class<T> type, Consumer<T> handler) {
        subscribers.computeIfAbsent(type, k -> new CopyOnWriteArrayList<>()).add(handler);
    }

    @Override
    public <T> void unsubscribe(Class<T> type, Consumer<T> handler) {
        List<Consumer<?>> handlers = subscribers.get(type);
        if (handlers != null) {
            handlers.remove(handler);
        }
    }
}
