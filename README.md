# Vulkano: Hot-Reloadable High-Performance Messaging System

This project provides a robust, high-performance base structure for Java applications (like games) requiring seamless communication between decoupled, hot-reloadable modules. Built with **JDK 25**, it leverages modern Java features like **Virtual Threads** and is prepared for **Value Classes**.

## Features

- **Hot-Reloadable Modules**: Update code at runtime without restarting the application.
- **High-Performance Messaging**: Thread-safe, lock-free communication between modules.
- **JDK 25 Integration**: Uses preview features for maximum performance and future-proofing.
- **Asynchronous by Design**: Works seamlessly with Virtual Threads for massive scalability.

## Architecture & Components

### 1. Core Module System (`org.jber.core`)
The `Module` interface defines the lifecycle of every hot-reloadable component in the system.
- `load(MessageBus)`: Called when the module is first initialized.
- `reload(MessageBus)`: Called before the module is reloaded to allow state preservation or cleanup.
- `unload()`: Called when the module is removed or before being replaced by a new version.

### 2. Messaging System (`org.jber.messaging`)
A central bus that allows modules to communicate without direct dependencies.
- **`MessageBus`**: The core interface for publishing and subscribing to events.
- **`DefaultMessageBus`**: A high-performance implementation using thread-safe, lock-free collections.
- **`ReactiveMessageBus`**: An alternative implementation using `SubmissionPublisher` for advanced reactive streams and backpressure.
- **`GameEvent`**: A lightweight data carrier designed to be used as a **Value Class** in JDK 25.

### 3. FFM Bindings (`org.jber.ffm`)
Base structure for interacting with native libraries using the Foreign Function & Memory API.
- **`FFMBinding`**: An abstract base class for native bindings (like GLFW or Vulkan). It provides a shared `Arena` for memory management and utilities for native function lookups, facilitating data exchange between different native components. It is designed to work in tandem with `jextract` generated code.

### 4. Native Dependency Management (`native/`)
A dedicated directory for handling non-Java dependencies.
- `deps/`: Source code for native libraries (e.g., GLFW).
- `bin/`: Compiled native binaries.
- `generated/`: Java bindings generated via `jextract`.

### 5. Hot-Reloading Engine (`org.jber.runtime`)
Handles the dynamic loading and replacement of code.
- **`ModuleClassLoader`**: A custom class loader that reads class files directly from the build directory, allowing new versions of code to be loaded independently.
- **`ModuleManager`**: Manages the lifecycle of all active modules, handling the transition during reloads and ensuring proper cleanup.

## JDK 25 Preview Features

The project is configured to use JDK 25 with `--enable-preview`. This allows:
- **Value Classes**: Reducing memory footprint and improving cache locality for messages like `GameEvent`.
- **Virtual Threads**: Used in the entry point (`Main.java`) to demonstrate high-concurrency event publishing without the overhead of platform threads.

## Getting Started

### Prerequisites
- JDK 25 (with preview features enabled)
- Gradle

### Running the Demo
The project includes a demonstration in `Main.java` that:
1. Initializes the `MessageBus` and `ModuleManager`.
2. Loads a `RendererModule`.
3. Publishes events from **Virtual Threads**.
4. Simulates a **Hot-Reload** of the module.
5. Verifies that the new code version continues to receive messages.

To run the project:
```powershell
.\gradlew run
```

## Project Structure
- `src/main/java/org/jber/core`: Lifecycle interfaces.
- `src/main/java/org/jber/messaging`: Message bus implementations and event types.
- `src/main/java/org/jber/runtime`: Class loading and module management logic.
- `src/main/java/org/jber/modules`: Implementation of specific modules (e.g., `RendererModule`).
