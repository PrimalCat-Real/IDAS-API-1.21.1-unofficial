package primalcat.integrated_api.modinit;

import com.mojang.serialization.MapCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import primalcat.integrated_api.IntegratedAPI;
import primalcat.integrated_api.world.forge.AdditionsModifier;
import primalcat.integrated_api.world.forge.AdditionsTemperatureModifier;
import primalcat.integrated_api.world.forge.RemovalsModifier;

import java.util.function.Supplier;

public final class IABiomeModifiers {
    public static final DeferredRegister<MapCodec<? extends BiomeModifier>> BIOME_MODIFIER_SERIALIZERS =
            DeferredRegister.create(NeoForgeRegistries.BIOME_MODIFIER_SERIALIZERS, IntegratedAPI.MODID);

    public static final Supplier<MapCodec<AdditionsModifier>> ADDITIONS_MODIFIER =
            BIOME_MODIFIER_SERIALIZERS.register("additions_modifier", () -> AdditionsModifier.CODEC);
    public static final Supplier<MapCodec<AdditionsTemperatureModifier>> ADDITIONS_TEMPERATURE_MODIFIER =
            BIOME_MODIFIER_SERIALIZERS.register("additions_temperature_modifier", () -> AdditionsTemperatureModifier.CODEC);
    public static final Supplier<MapCodec<RemovalsModifier>> REMOVALS_MODIFIER =
            BIOME_MODIFIER_SERIALIZERS.register("removals_modifier", () -> RemovalsModifier.CODEC);

    public static void register(IEventBus eventBus) {
        BIOME_MODIFIER_SERIALIZERS.register(eventBus);
    }
}
