package org.jber;

import org.jber.messaging.DefaultMessageBus;
import org.jber.messaging.GameEvent;
import org.jber.messaging.MessageBus;
import org.jber.runtime.ModuleManager;

import java.nio.file.Paths;

public class Main {
    private static final long START_TIME = System.nanoTime();

    public static void main(String[] args) {
        System.out.println("Starting high-performance messaging system...");
        
        MessageBus messageBus = new DefaultMessageBus();
        // Use the build output directory for class loading
        ModuleManager moduleManager = new ModuleManager(messageBus, Paths.get("build/classes/java/main"));

        System.out.println("System initialized.");
        
        try {
            // Load the renderer module
            moduleManager.loadModule("renderer", "org.jber.modules.RendererModule");
            
            // Publish a test event from a virtual thread
            Thread.ofVirtual().start(() -> {
                System.out.println("Publishing event from virtual thread...");
                messageBus.publish(new GameEvent("INIT_COMPLETED", System.nanoTime() - START_TIME));
            });
            
            // Wait a bit
            Thread.sleep(500);
            
            // Simulate a reload
            System.out.println("Simulating a reload...");
            moduleManager.reloadModule("renderer");
            
            // Publish another event
            messageBus.publish(new GameEvent("AFTER_RELOAD", System.nanoTime() - START_TIME));

            Thread.sleep(500);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
