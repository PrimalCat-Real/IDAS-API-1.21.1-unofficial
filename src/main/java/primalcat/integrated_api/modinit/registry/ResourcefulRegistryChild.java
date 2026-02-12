package primalcat.integrated_api.modinit.registry;

import java.util.Collection;
import java.util.function.Supplier;

public class ResourcefulRegistryChild<T> implements ResourcefulRegistry<T> {
    private final ResourcefulRegistry<T> parent;
    private final RegistryEntries<T> entries = new RegistryEntries();

    public ResourcefulRegistryChild(ResourcefulRegistry<T> parent) {
        this.parent = parent;
    }

    public <I extends T> RegistryEntry<I> register(String id, Supplier<I> supplier) {
        return this.entries.add(this.parent.register(id, supplier));
    }

    public Collection<RegistryEntry<T>> getEntries() {
        return this.entries.getEntries();
    }

    public void init() {
    }
}
