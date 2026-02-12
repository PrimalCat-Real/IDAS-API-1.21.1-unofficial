package primalcat.integrated_api.modinit.registry;

import java.util.Collection;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import org.apache.commons.lang3.tuple.Pair;

public interface CustomRegistry<T> extends ResourcefulRegistry<T> {
    static <T, K extends Registry<T>> CustomRegistry<T> of(String modId, ResourceKey<K> key, boolean save, boolean sync, boolean allowModification) {
        final Pair<Supplier<CustomRegistryLookup<T>>, ResourcefulRegistry<T>> pair = ResourcefulRegistries.createCustomRegistryInternal(modId, key, save, sync, allowModification);
        return new CustomRegistry<T>() {
            public CustomRegistryLookup<T> lookup() {
                return (CustomRegistryLookup)((Supplier)pair.getLeft()).get();
            }

            public ResourcefulRegistry<T> registry() {
                return (ResourcefulRegistry)pair.getRight();
            }
        };
    }

    CustomRegistryLookup<T> lookup();

    ResourcefulRegistry<T> registry();

    default <I extends T> RegistryEntry<I> register(String id, Supplier<I> supplier) {
        return this.registry().register(id, supplier);
    }

    default Collection<RegistryEntry<T>> getEntries() {
        return this.registry().getEntries();
    }

    default Stream<RegistryEntry<T>> stream() {
        return this.registry().stream();
    }

    default void init() {
        this.registry().init();
    }
}
