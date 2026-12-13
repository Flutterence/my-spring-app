package com.example.TestHelllo.events;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

public class EventEmitter {
    protected final Map<String, List<EventListener>> listeners = new ConcurrentHashMap<>();
    private int maxListeners = 10;

    @FunctionalInterface
    public interface EventListener {
        void handle(Object... args);
    }

    public EventEmitter on(String event, EventListener listener) {
        if (!event.equals("newListener")) {
            emit("newListener", event, listener);
        }
        listeners.computeIfAbsent(event, k -> new CopyOnWriteArrayList<>()).add(listener);
        return this;
    }

    public EventEmitter once(String event, EventListener listener) {
        AtomicBoolean called = new AtomicBoolean(false);
        EventListener[] wrapperRef = new EventListener[1];
        wrapperRef[0] = args -> {
            if (called.compareAndSet(false, true)) {
                List<EventListener> list = listeners.get(event);
                if (list != null) {
                    list.remove(wrapperRef[0]);
                }
                listener.handle(args);
            }
        };
        on(event, wrapperRef[0]);
        return this;
    }

    public boolean emit(String event, Object... args) {
        List<EventListener> eventListeners = listeners.get(event);
        if (eventListeners == null || eventListeners.isEmpty()) {
            return false;
        }
        for (EventListener listener : new ArrayList<>(eventListeners)) {
            try {
                listener.handle(args);
            } catch (Exception e) {
                System.err.println("Ошибка в слушателе события '" + event + "': " + e.getMessage());
            }
        }
        return true;
    }

    public EventEmitter removeListener(String event, EventListener listener) {
        List<EventListener> eventListeners = listeners.get(event);
        if (eventListeners != null) {
            eventListeners.remove(listener);
            if (!event.equals("removeListener")) {
                emit("removeListener", event, listener);
            }
        }
        return this;
    }

    public EventEmitter removeAllListeners(String event) {
        listeners.remove(event);
        return this;
    }

    public int listenerCount(String event) {
        List<EventListener> eventListeners = listeners.get(event);
        return eventListeners == null ? 0 : eventListeners.size();
    }

    public List<EventListener> listeners(String event) {
        return listeners.getOrDefault(event, Collections.emptyList());
    }

    public void setMaxListeners(int n) {
        this.maxListeners = n;
    }
}