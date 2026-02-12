package primalcat.integrated_api.modinit;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import primalcat.integrated_api.IntegratedAPI;
import primalcat.integrated_api.world.processors.*;

public final class IAProcessors {
    public static final DeferredRegister<StructureProcessorType<?>> STRUCTURE_PROCESSOR =
            DeferredRegister.create(BuiltInRegistries.STRUCTURE_PROCESSOR, IntegratedAPI.MODID);

    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<BlockRemovalPostProcessor>> BLOCK_REMOVAL_POST_PROCESSOR =
            STRUCTURE_PROCESSOR.register("block_removal_post_processor", () -> () -> BlockRemovalPostProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<FloodWithWaterProcessor>> FLOOD_WITH_WATER_PROCESSOR =
            STRUCTURE_PROCESSOR.register("flood_with_water_processor", () -> () -> FloodWithWaterProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<ReplaceAirOnlyProcessor>> REPLACE_AIR_ONLY_PROCESSOR =
            STRUCTURE_PROCESSOR.register("replace_air_only_processor", () -> () -> ReplaceAirOnlyProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<ReplaceLiquidOnlyProcessor>> REPLACE_LIQUIDS_ONLY_PROCESSOR =
            STRUCTURE_PROCESSOR.register("replace_liquids_only_processor", () -> () -> ReplaceLiquidOnlyProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<SpawnerRandomizingProcessor>> SPAWNER_RANDOMIZING_PROCESSOR =
            STRUCTURE_PROCESSOR.register("spawner_randomizing_processor", () -> () -> SpawnerRandomizingProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<FillEndPortalFrameProcessor>> FILL_END_PORTAL_FRAME_PROCESSOR =
            STRUCTURE_PROCESSOR.register("fill_end_portal_frame_processor", () -> () -> FillEndPortalFrameProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<RemoveFloatingBlocksProcessor>> REMOVE_FLOATING_BLOCKS_PROCESSOR =
            STRUCTURE_PROCESSOR.register("remove_floating_blocks_processor", () -> () -> RemoveFloatingBlocksProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<CloseOffFluidSourcesProcessor>> CLOSE_OFF_FLUID_SOURCES_PROCESSOR =
            STRUCTURE_PROCESSOR.register("close_off_fluid_sources_processor", () -> () -> CloseOffFluidSourcesProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<CloseOffAirSourcesProcessor>> CLOSE_OFF_AIR_SOURCES_PROCESSOR =
            STRUCTURE_PROCESSOR.register("close_off_air_sources_processor", () -> () -> CloseOffAirSourcesProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<RandomReplaceWithPropertiesProcessor>> RANDOM_REPLACE_WITH_PROPERTIES_PROCESSOR =
            STRUCTURE_PROCESSOR.register("random_replace_with_properties_processor", () -> () -> RandomReplaceWithPropertiesProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<WaterloggingFixProcessor>> WATERLOGGING_FIX_PROCESSOR =
            STRUCTURE_PROCESSOR.register("waterlogging_fix_processor", () -> () -> WaterloggingFixProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<CappedStructureSurfaceProcessor>> CAPPED_STRUCTURE_SURFACE_PROCESSOR =
            STRUCTURE_PROCESSOR.register("capped_structure_surface_processor", () -> () -> CappedStructureSurfaceProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<PostProcessListProcessor>> POST_PROCESS_LIST_PROCESSOR =
            STRUCTURE_PROCESSOR.register("post_process_list_processor", () -> () -> PostProcessListProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<WindmillBearingProcessor>> WINDMILL_BEARING_PROCESSOR =
            STRUCTURE_PROCESSOR.register("windmill_bearing_processor", () -> () -> WindmillBearingProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<MechanicalBearingProcessor>> MECHANICAL_BEARING_PROCESSOR =
            STRUCTURE_PROCESSOR.register("mechanical_bearing_processor", () -> () -> MechanicalBearingProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<TickBlocksProcessor>> TICK_BLOCKS_PROCESSOR =
            STRUCTURE_PROCESSOR.register("tick_blocks_processor", () -> () -> TickBlocksProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<IntegratedBlockReplaceProcessor>> INTEGRATED_BLOCK_REPLACE_PROCESSOR =
            STRUCTURE_PROCESSOR.register("integrated_block_replace_processor", () -> () -> IntegratedBlockReplaceProcessor.CODEC);
    public static final DeferredHolder<StructureProcessorType<?>, StructureProcessorType<SupplementariesJarFixProcessor>> SUPPLEMENTARIES_JAR_FIX_PROCESSOR =
            STRUCTURE_PROCESSOR.register("supplementaries_jar_fix_processor", () -> () -> SupplementariesJarFixProcessor.CODEC);

    public static void register(IEventBus eventBus) {
        STRUCTURE_PROCESSOR.register(eventBus);
    }
}
