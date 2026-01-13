package org.jber.core;

import org.jber.messaging.MessageBus;

/**
 * Interface for hot-reloadable components.
 */
public interface Module {
    /**
     * Called when the module is loaded for the first time.
     */
    void load(MessageBus messageBus);

    /**
     * Called when the module is reloaded after a code change.
     */
    void reload(MessageBus messageBus);

    /**
     * Called when the module is being unloaded.
     */
    void unload();

    /**
     * Unique identifier for the module.
     */
    String getId();
}
