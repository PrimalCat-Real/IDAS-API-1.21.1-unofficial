package primalcat.integrated_api.modinit.registry;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.Supplier;

public class NeoForgeResourcefulRegistry<T> implements ResourcefulRegistry<T> {
    private final DeferredRegister<T> deferredRegister;
    private final RegistryEntries<T> entries = new RegistryEntries<>();

    public NeoForgeResourcefulRegistry(Registry<T> registry, String modId) {
        this.deferredRegister = DeferredRegister.create(registry.key(), modId);
    }

    @Override
    public <I extends T> RegistryEntry<I> register(String id, Supplier<I> supplier) {
        DeferredHolder<T, I> holder = deferredRegister.register(id, supplier);
        RegistryEntry<I> entry = new DeferredRegistryEntry<>(holder);
        return entries.add(entry);
    }

    @Override
    public Collection<RegistryEntry<T>> getEntries() {
        return entries.getEntries();
    }

    @Override
    public void init() {
        // Registration is handled by DeferredRegister automatically when registered to event bus
    }

    public DeferredRegister<T> getDeferredRegister() {
        return deferredRegister;
    }

    private static class DeferredRegistryEntry<T, I extends T> implements RegistryEntry<I> {
        private final DeferredHolder<T, I> holder;

        DeferredRegistryEntry(DeferredHolder<T, I> holder) {
            this.holder = holder;
        }

        @Override
        public I get() {
            return holder.get();
        }

        @Override
        public ResourceLocation getId() {
            return holder.getId();
        }
    }
}
