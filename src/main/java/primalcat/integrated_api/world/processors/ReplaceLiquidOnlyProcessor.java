package primalcat.integrated_api.world.processors;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import primalcat.integrated_api.modinit.IAProcessors;


public class ReplaceLiquidOnlyProcessor extends StructureProcessor {
    public static final MapCodec<ReplaceLiquidOnlyProcessor> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
            BlockState.CODEC.listOf().xmap(Sets::newHashSet, Lists::newArrayList).optionalFieldOf("blocks_to_always_place", new HashSet<>()).forGetter((config) -> config.blocksToAlwaysPlace)
    ).apply(instance, instance.stable(ReplaceLiquidOnlyProcessor::new)));

    public final HashSet<BlockState> blocksToAlwaysPlace;

    private ReplaceLiquidOnlyProcessor(HashSet<BlockState> blocksToAlwaysPlace) {
        this.blocksToAlwaysPlace = blocksToAlwaysPlace;
    }

    @Override
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader worldView, BlockPos pos, BlockPos blockPos, StructureTemplate.StructureBlockInfo structureBlockInfoLocal, StructureTemplate.StructureBlockInfo structureBlockInfoWorld, StructurePlaceSettings structurePlacementData) {
        if (!this.blocksToAlwaysPlace.contains(structureBlockInfoWorld.state())) {
            BlockPos position = structureBlockInfoWorld.pos();
            BlockState worldState = worldView.getBlockState(position);
            BlockState aboveWorldState = worldView.getBlockState(position.above());
            if (!worldState.getFluidState().isEmpty() && !structureBlockInfoWorld.state().canOcclude() && !aboveWorldState.canOcclude()) {
                structureBlockInfoWorld = new StructureTemplate.StructureBlockInfo(structureBlockInfoWorld.pos(), worldState, null);
            } else if (worldState.canOcclude()) {
                structureBlockInfoWorld = new StructureTemplate.StructureBlockInfo(structureBlockInfoWorld.pos(), worldState, null);
            }
        }

        return structureBlockInfoWorld;
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return IAProcessors.REPLACE_LIQUIDS_ONLY_PROCESSOR.get();
    }
}
