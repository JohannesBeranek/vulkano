package org.jber.runtime;

import org.jber.core.Module;
import org.jber.messaging.MessageBus;

import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Manages the lifecycle of modules and their hot-reloading.
 */
public class ModuleManager {
    private final Map<String, ModuleContainer> modules = new ConcurrentHashMap<>();
    private final MessageBus messageBus;
    private final Path modulesDir;

    public ModuleManager(MessageBus messageBus, Path modulesDir) {
        this.messageBus = messageBus;
        this.modulesDir = modulesDir;
    }

    public void loadModule(String id, String className) throws Exception {
        ModuleContainer container = new ModuleContainer(id, className, modulesDir);
        container.load();
        modules.put(id, container);
    }

    public void reloadModule(String id) throws Exception {
        ModuleContainer container = modules.get(id);
        if (container != null) {
            container.reload();
        }
    }

    public void unloadModule(String id) {
        ModuleContainer container = modules.remove(id);
        if (container != null) {
            container.unload();
        }
    }

    private class ModuleContainer {
        final String id;
        final String className;
        final Path modulesDir;
        Module instance;
        ModuleClassLoader classLoader;

        ModuleContainer(String id, String className, Path modulesDir) {
            this.id = id;
            this.className = className;
            this.modulesDir = modulesDir;
        }

        void load() throws Exception {
            classLoader = new ModuleClassLoader(modulesDir, getClass().getClassLoader());
            Class<?> clazz = classLoader.loadClass(className);
            instance = (Module) clazz.getDeclaredConstructor().newInstance();
            instance.load(messageBus);
        }

        void reload() throws Exception {
            if (instance != null) {
                instance.reload(messageBus);
                // To truly hot-reload classes, we need to recreate the instance with a new classloader
                unload(); // This handles cleanup (unsubscribing should happen here)
                load();
            }
        }

        void unload() {
            if (instance != null) {
                instance.unload();
                instance = null;
                classLoader = null; // Help GC
            }
        }
    }
}
