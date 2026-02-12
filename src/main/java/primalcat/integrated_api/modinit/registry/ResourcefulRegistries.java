package primalcat.integrated_api.modinit.registry;

import java.util.function.Supplier;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.apache.commons.lang3.tuple.Pair;

public class ResourcefulRegistries {
    public static <T> ResourcefulRegistry<T> create(ResourcefulRegistry<T> parent) {
        return new ResourcefulRegistryChild<>(parent);
    }

    public static <T> ResourcefulRegistry<T> create(Registry<T> registry, String modId) {
        return new NeoForgeResourcefulRegistry<>(registry, modId);
    }

    public static <T, K extends Registry<T>> Pair<Supplier<CustomRegistryLookup<T>>, ResourcefulRegistry<T>> createCustomRegistryInternal(String modId, ResourceKey<K> key, boolean save, boolean sync, boolean allowModification) {
        // Custom registries not supported in this NeoForge implementation
        throw new UnsupportedOperationException("Custom registries not implemented for NeoForge 1.21.1 - use NeoForge's native registry system");
    }
}
