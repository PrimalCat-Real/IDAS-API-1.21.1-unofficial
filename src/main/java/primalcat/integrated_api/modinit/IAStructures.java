package primalcat.integrated_api.modinit;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import primalcat.integrated_api.IntegratedAPI;
import primalcat.integrated_api.world.structures.*;

public final class IAStructures {
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPE =
            DeferredRegister.create(BuiltInRegistries.STRUCTURE_TYPE, IntegratedAPI.MODID);

    public static final DeferredHolder<StructureType<?>, StructureType<JigsawStructure>> JIGSAW_STRUCTURE =
            STRUCTURE_TYPE.register("generic_structure", () -> () -> JigsawStructure.CODEC);
    public static final DeferredHolder<StructureType<?>, StructureType<OptionalDependencyStructure>> OPTIONAL_DEPENDENCY_STRUCTURE =
            STRUCTURE_TYPE.register("optional_dependency_structure", () -> () -> OptionalDependencyStructure.CODEC);
    public static final DeferredHolder<StructureType<?>, StructureType<ModAdaptiveStructure>> MOD_ADAPTIVE_STRUCTURE =
            STRUCTURE_TYPE.register("mod_adaptive_structure", () -> () -> ModAdaptiveStructure.CODEC);
    public static final DeferredHolder<StructureType<?>, StructureType<NetherJigsawStructure>> NETHER_JIGSAW_STRUCTURE =
            STRUCTURE_TYPE.register("nether_structure", () -> () -> NetherJigsawStructure.CODEC);
    public static final DeferredHolder<StructureType<?>, StructureType<OverLavaNetherStructure>> OVER_LAVA_NETHER_STRUCTURE =
            STRUCTURE_TYPE.register("over_lava_nether_structure", () -> () -> OverLavaNetherStructure.CODEC);
    public static final DeferredHolder<StructureType<?>, StructureType<BiomeFacingStructure>> BIOME_FACING_STRUCTURE =
            STRUCTURE_TYPE.register("biome_facing_structure", () -> () -> BiomeFacingStructure.CODEC);

    public static void register(IEventBus eventBus) {
        STRUCTURE_TYPE.register(eventBus);
    }
}
