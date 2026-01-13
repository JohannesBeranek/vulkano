package org.jber.ffm;

import java.lang.foreign.Arena;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.SymbolLookup;
import java.lang.invoke.MethodHandle;
import java.util.Optional;

/**
 * Base class for FFM (Foreign Function & Memory) bindings.
 * Provides a shared Arena and common utilities for interacting with native libraries.
 */
public abstract class FFMBinding implements AutoCloseable {
    protected final Arena arena;
    protected final SymbolLookup lookup;

    protected FFMBinding(Arena arena, SymbolLookup lookup) {
        this.arena = arena;
        this.lookup = lookup;
    }

    /**
     * Finds a native function and returns a MethodHandle.
     */
    protected Optional<MethodHandle> findFunction(String name, java.lang.foreign.FunctionDescriptor descriptor) {
        return lookup.find(name).map(addr -> java.lang.foreign.Linker.nativeLinker().downcallHandle(addr, descriptor));
    }

    /**
     * Allocates a memory segment in the shared arena.
     */
    public MemorySegment allocate(long byteSize) {
        return arena.allocate(byteSize);
    }

    /**
     * Allocates a memory segment and copies the given string into it (UTF-8).
     */
    public MemorySegment allocateUtf8(String str) {
        return arena.allocateFrom(str);
    }

    /**
     * Returns the arena used by this binding.
     * Useful for exchanging data between different bindings using the same arena.
     */
    public Arena arena() {
        return arena;
    }

    @Override
    public void close() {
        // Arena might be managed externally or internally. 
        // Subclasses can override this if they own the arena.
    }
}
