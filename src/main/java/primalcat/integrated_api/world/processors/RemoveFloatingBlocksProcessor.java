package primalcat.integrated_api.world.processors;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import primalcat.integrated_api.modinit.IAProcessors;


public class RemoveFloatingBlocksProcessor extends StructureProcessor {
    public static final MapCodec<RemoveFloatingBlocksProcessor> CODEC = MapCodec.unit(RemoveFloatingBlocksProcessor::new);

    private RemoveFloatingBlocksProcessor() {
    }

    @Override
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader levelReader, BlockPos pos, BlockPos blockPos, StructureTemplate.StructureBlockInfo structureBlockInfoLocal, StructureTemplate.StructureBlockInfo structureBlockInfoWorld, StructurePlaceSettings structurePlacementData) {
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos().set(structureBlockInfoWorld.pos());
        if (levelReader instanceof WorldGenRegion worldGenRegion) {
            if (!worldGenRegion.getCenter().equals(new ChunkPos(mutable))) {
                return structureBlockInfoWorld;
            }
        }

        ChunkAccess cachedChunk = (ChunkAccess) levelReader.getChunkForCollisions(mutable.getX() >> 4, mutable.getZ() >> 4);
        if (structureBlockInfoWorld.state().isAir() || !structureBlockInfoWorld.state().getFluidState().isEmpty()) {
            cachedChunk.setBlockState(mutable, structureBlockInfoWorld.state(), false);

            for (BlockState aboveWorldState = levelReader.getBlockState(mutable.move(Direction.UP)); mutable.getY() < levelReader.getMaxBuildHeight() && !aboveWorldState.canSurvive(levelReader, mutable); aboveWorldState = levelReader.getBlockState(mutable.move(Direction.UP))) {
                cachedChunk.setBlockState(mutable, structureBlockInfoWorld.state(), false);
            }

            for (Direction direction : Plane.HORIZONTAL) {
                mutable.set(structureBlockInfoWorld.pos());
                mutable.move(direction);
                ChunkPos chunkPos = new ChunkPos(mutable);
                ChunkAccess chunkAccess2 = cachedChunk;
                if (!chunkPos.equals(cachedChunk.getPos())) {
                    chunkAccess2 = (ChunkAccess) levelReader.getChunkForCollisions(mutable.getX() >> 4, mutable.getZ() >> 4);
                }

                BlockState sideBlock = chunkAccess2.getBlockState(mutable);
                if (!sideBlock.canSurvive(levelReader, mutable)) {
                    chunkAccess2.setBlockState(mutable, structureBlockInfoWorld.state(), false);
                }
            }
        }

        return structureBlockInfoWorld;
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return IAProcessors.REMOVE_FLOATING_BLOCKS_PROCESSOR.get();
    }
}
