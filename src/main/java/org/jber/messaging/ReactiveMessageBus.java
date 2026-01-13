package org.jber.messaging;

import java.util.concurrent.Flow;
import java.util.concurrent.SubmissionPublisher;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;
import java.util.function.Consumer;

/**
 * A reactive, high-performance MessageBus using SubmissionPublisher.
 * Good for decoupling and backpressure if needed.
 */
public class ReactiveMessageBus implements MessageBus {
    private final Map<Class<?>, SubmissionPublisher<Object>> publishers = new ConcurrentHashMap<>();
    private final Map<Consumer<?>, Flow.Subscriber<Object>> subscribersMap = new ConcurrentHashMap<>();
    private final Map<Consumer<?>, Flow.Subscription> subscriptionsMap = new ConcurrentHashMap<>();

    @Override
    public <T> void publish(T message) {
        if (message == null) return;
        SubmissionPublisher<Object> publisher = publishers.get(message.getClass());
        if (publisher != null) {
            publisher.submit(message);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> void subscribe(Class<T> type, Consumer<T> handler) {
        SubmissionPublisher<Object> publisher = publishers.computeIfAbsent(type, k -> new SubmissionPublisher<>(Runnable::run, Flow.defaultBufferSize()));
        
        Flow.Subscriber<Object> subscriber = new Flow.Subscriber<>() {
            @Override
            public void onSubscribe(Flow.Subscription subscription) {
                subscriptionsMap.put(handler, subscription);
                subscription.request(Long.MAX_VALUE);
            }

            @Override
            public void onNext(Object item) {
                try {
                    handler.accept((T) item);
                } catch (Exception e) {
                    System.err.println("Error in message handler: " + e.getMessage());
                }
            }

            @Override
            public void onError(Throwable throwable) {
                throwable.printStackTrace();
            }

            @Override
            public void onComplete() {
            }
        };
        
        subscribersMap.put(handler, subscriber);
        publisher.subscribe(subscriber);
    }

    @Override
    public <T> void unsubscribe(Class<T> type, Consumer<T> handler) {
        Flow.Subscription subscription = subscriptionsMap.remove(handler);
        if (subscription != null) {
            subscription.cancel();
        }
        subscribersMap.remove(handler);
    }
}
