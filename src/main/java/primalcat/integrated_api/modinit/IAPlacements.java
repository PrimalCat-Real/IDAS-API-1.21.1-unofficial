package primalcat.integrated_api.modinit;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import primalcat.integrated_api.IntegratedAPI;
import primalcat.integrated_api.world.placements.*;

public final class IAPlacements {
    public static final DeferredRegister<PlacementModifierType<?>> PLACEMENT_MODIFIER =
            DeferredRegister.create(BuiltInRegistries.PLACEMENT_MODIFIER_TYPE, IntegratedAPI.MODID);

    public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<MinusEightPlacement>> MINUS_EIGHT_PLACEMENT =
            PLACEMENT_MODIFIER.register("minus_eight_placement", () -> () -> MinusEightPlacement.CODEC);
    public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<UnlimitedCountPlacement>> UNLIMITED_COUNT =
            PLACEMENT_MODIFIER.register("unlimited_count", () -> () -> UnlimitedCountPlacement.CODEC);
    public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<SnapToLowerNonAirPlacement>> SNAP_TO_LOWER_NON_AIR_PLACEMENT =
            PLACEMENT_MODIFIER.register("snap_to_lower_non_air_placement", () -> () -> SnapToLowerNonAirPlacement.CODEC);

    public static void register(IEventBus eventBus) {
        PLACEMENT_MODIFIER.register(eventBus);
    }
}
