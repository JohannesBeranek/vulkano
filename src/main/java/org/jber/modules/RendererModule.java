package org.jber.modules;

import org.jber.core.Module;
import org.jber.messaging.MessageBus;
import org.jber.messaging.GameEvent;
import org.jber.util.TimeUtil;

public class RendererModule implements Module {
    private MessageBus bus;
    private final java.util.function.Consumer<GameEvent> eventHandler = event -> {
        System.out.println("Renderer received event: " + event.type() + " at " + TimeUtil.formatNanos(event.timestamp()));
    };

    @Override
    public void load(MessageBus messageBus) {
        this.bus = messageBus;
        System.out.println("RendererModule loaded.");
        messageBus.subscribe(GameEvent.class, eventHandler);
    }

    @Override
    public void reload(MessageBus messageBus) {
        System.out.println("RendererModule reloading...");
        // Cleanup will be called by ModuleManager via unload()
    }

    @Override
    public void unload() {
        if (bus != null) {
            bus.unsubscribe(GameEvent.class, eventHandler);
        }
        System.out.println("RendererModule unloaded.");
    }

    @Override
    public String getId() {
        return "renderer";
    }
}
