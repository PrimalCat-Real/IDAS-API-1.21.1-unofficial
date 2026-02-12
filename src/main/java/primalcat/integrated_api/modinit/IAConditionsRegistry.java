package primalcat.integrated_api.modinit;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegistryBuilder;
import primalcat.integrated_api.IntegratedAPI;

import java.util.function.Supplier;

public final class IAConditionsRegistry {
    public static final ResourceKey<Registry<Supplier<Boolean>>> IA_JSON_CONDITIONS_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(IntegratedAPI.MODID, "json_conditions"));

    public static final Registry<Supplier<Boolean>> IA_JSON_CONDITIONS_REGISTRY =
            new RegistryBuilder<>(IA_JSON_CONDITIONS_KEY)
                    .sync(false)
                    .create();

    public static final DeferredRegister<Supplier<Boolean>> JSON_CONDITIONS =
            DeferredRegister.create(IA_JSON_CONDITIONS_KEY, IntegratedAPI.MODID);

    public static final Supplier<Supplier<Boolean>> ALWAYS_TRUE =
            JSON_CONDITIONS.register("always_true", () -> () -> true);
    public static final Supplier<Supplier<Boolean>> ALWAYS_FALSE =
            JSON_CONDITIONS.register("always_false", () -> () -> false);

    private IAConditionsRegistry() {
    }

    public static void registerRegistry(NewRegistryEvent event) {
        event.register(IA_JSON_CONDITIONS_REGISTRY);
    }

    public static void register(IEventBus eventBus) {
        JSON_CONDITIONS.register(eventBus);
    }
}
