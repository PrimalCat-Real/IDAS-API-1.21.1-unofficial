package primalcat.integrated_api.modinit;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import primalcat.integrated_api.IntegratedAPI;
import primalcat.integrated_api.world.structures.placements.AdvancedRandomSpread;
import primalcat.integrated_api.world.structures.placements.StrongholdPlacement;

public final class IAStructurePlacementType {
    public static final DeferredRegister<StructurePlacementType<?>> STRUCTURE_PLACEMENT_TYPE =
            DeferredRegister.create(BuiltInRegistries.STRUCTURE_PLACEMENT, IntegratedAPI.MODID);

    public static final DeferredHolder<StructurePlacementType<?>, StructurePlacementType<AdvancedRandomSpread>> ADVANCED_RANDOM_SPREAD =
            STRUCTURE_PLACEMENT_TYPE.register("advanced_random_spread", () -> () -> AdvancedRandomSpread.CODEC);
    public static final DeferredHolder<StructurePlacementType<?>, StructurePlacementType<StrongholdPlacement>> STRONGHOLD_PLACEMENT =
            STRUCTURE_PLACEMENT_TYPE.register("stronghold", () -> () -> StrongholdPlacement.CODEC);

    public static void register(IEventBus eventBus) {
        STRUCTURE_PLACEMENT_TYPE.register(eventBus);
    }
}
