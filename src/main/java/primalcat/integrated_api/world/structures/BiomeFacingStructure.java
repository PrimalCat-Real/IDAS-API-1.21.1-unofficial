package primalcat.integrated_api.world.structures;

import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.QuartPos;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.CheckerboardColumnBiomeSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.WorldGenerationContext;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.heightproviders.HeightProvider;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import primalcat.integrated_api.IntegratedAPI;
import primalcat.integrated_api.modinit.IAStructures;
import primalcat.integrated_api.world.structures.pieces.manager.PieceLimitedJigsawManager;
import primalcat.integrated_api.world.terrainadaptaion.EnhancedTerrainAdaptation;
import primalcat.integrated_api.world.terrainadaptaion.EnhancedTerrainAdaptationType;

public class BiomeFacingStructure extends JigsawStructure {
    
    public static final MapCodec<BiomeFacingStructure> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
            settingsCodec(instance),
            StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter((structure) -> structure.startPool),
            Codec.intRange(0, 30).fieldOf("size").forGetter((structure) -> structure.size),
            Codec.INT.optionalFieldOf("min_y_allowed").forGetter((structure) -> structure.minYAllowed),
            Codec.INT.optionalFieldOf("max_y_allowed").forGetter((structure) -> structure.maxYAllowed),
            Codec.intRange(1, 1000).optionalFieldOf("allowed_y_range_from_start").forGetter((structure) -> structure.allowedYRangeFromStart),
            HeightProvider.CODEC.fieldOf("start_height").forGetter((structure) -> structure.startHeight),
            Types.CODEC.optionalFieldOf("project_start_to_heightmap").forGetter((structure) -> structure.projectStartToHeightmap),
            Codec.BOOL.fieldOf("cannot_spawn_in_liquid").orElse(false).forGetter((structure) -> structure.cannotSpawnInLiquid),
            Codec.intRange(1, 100).optionalFieldOf("terrain_height_radius_check").forGetter((structure) -> structure.terrainHeightCheckRadius),
            Codec.intRange(1, 1000).optionalFieldOf("allowed_terrain_height_range").forGetter((structure) -> structure.allowedTerrainHeightRange),
            Codec.intRange(1, 100).optionalFieldOf("valid_biome_radius_check").forGetter((structure) -> structure.biomeRadius),
            Codec.intRange(1, 512).optionalFieldOf("max_distance_from_center").forGetter((structure) -> structure.maxDistanceFromCenter),
            EnhancedTerrainAdaptationType.ADAPTATION_CODEC.optionalFieldOf("enhanced_terrain_adaptation", EnhancedTerrainAdaptation.NONE).forGetter((structure) -> structure.enhancedTerrainAdaptation),
            Codec.intRange(1, 100).fieldOf("target_biome_radius_check_blocks").orElse(24).forGetter((structure) -> structure.targetBiomeRadius),
            RegistryCodecs.homogeneousList(Registries.BIOME).fieldOf("target_biomes").forGetter((structure) -> structure.targetBiomes)
    ).apply(instance, BiomeFacingStructure::new));

    private final int targetBiomeRadius;
    private final HolderSet<Biome> targetBiomes;

    public BiomeFacingStructure(Structure.StructureSettings config, Holder<StructureTemplatePool> startPool, int size, Optional<Integer> minYAllowed, Optional<Integer> maxYAllowed, Optional<Integer> allowedYRangeFromStart, HeightProvider startHeight, Optional<Heightmap.Types> projectStartToHeightmap, boolean cannotSpawnInLiquid, Optional<Integer> terrainHeightCheckRadius, Optional<Integer> allowedTerrainHeightRange, Optional<Integer> biomeRadius, Optional<Integer> maxDistanceFromCenter, EnhancedTerrainAdaptation enhancedTerrainAdaptation, int targetBiomeRadius, HolderSet<Biome> targetBiomes) {
        super(config, startPool, size, minYAllowed, maxYAllowed, allowedYRangeFromStart, startHeight, projectStartToHeightmap, cannotSpawnInLiquid, terrainHeightCheckRadius, allowedTerrainHeightRange, biomeRadius, maxDistanceFromCenter, Optional.empty(), false, enhancedTerrainAdaptation);
        this.targetBiomeRadius = targetBiomeRadius;
        this.targetBiomes = targetBiomes;
    }

    private String rotationToBiome(BlockPos blockpos, Structure.GenerationContext context) {
        int validBiomeRange = this.targetBiomeRadius;
        int sectionY = blockpos.getY();
        if (this.projectStartToHeightmap.isPresent()) {
            sectionY += context.chunkGenerator().getFirstOccupiedHeight(blockpos.getX(), blockpos.getZ(), this.projectStartToHeightmap.get(), context.heightAccessor(), context.randomState());
        }

        sectionY = QuartPos.fromBlock(sectionY);
        int posZ = blockpos.getZ();
        int posX = blockpos.getX();
        int sectionBiomeRange = (int)Math.ceil((double)(validBiomeRange / 4)) + 2;

        for(Holder<Biome> biome : context.biomeSource().getBiomesWithin(posX - sectionBiomeRange, sectionY, posZ - 2 * sectionBiomeRange, sectionBiomeRange, context.randomState().sampler())) {
            if (this.targetBiomes.contains(biome)) {
                return "NONE";
            }
        }

        for(Holder<Biome> biome : context.biomeSource().getBiomesWithin(posX + 2 * sectionBiomeRange, sectionY, posZ + sectionBiomeRange, sectionBiomeRange, context.randomState().sampler())) {
            if (this.targetBiomes.contains(biome)) {
                return "CLOCKWISE_90";
            }
        }

        for(Holder<Biome> biome : context.biomeSource().getBiomesWithin(posX - sectionBiomeRange, sectionY, posZ + 2 * sectionBiomeRange, sectionBiomeRange, context.randomState().sampler())) {
            if (this.targetBiomes.contains(biome)) {
                return "CLOCKWISE_180";
            }
        }

        for(Holder<Biome> biome : context.biomeSource().getBiomesWithin(posX - 2 * sectionBiomeRange, sectionY, posZ - sectionBiomeRange, sectionBiomeRange, context.randomState().sampler())) {
            if (this.targetBiomes.contains(biome)) {
                return "COUNTERCLOCKWISE_90";
            }
        }

        return "NONE";
    }

    private boolean checkBiome(BlockPos blockpos, Structure.GenerationContext context) {
        int validBiomeRange = this.targetBiomeRadius - 4;
        int sectionY = blockpos.getY();
        if (this.projectStartToHeightmap.isPresent()) {
            sectionY += context.chunkGenerator().getFirstOccupiedHeight(blockpos.getX(), blockpos.getZ(), this.projectStartToHeightmap.get(), context.heightAccessor(), context.randomState());
        }

        sectionY = QuartPos.fromBlock(sectionY);
        int posZ = blockpos.getZ();
        int posX = blockpos.getX();

        for(Holder<Biome> biome : context.biomeSource().getBiomesWithin(posX, sectionY, posZ, validBiomeRange, context.randomState().sampler())) {
            if (this.targetBiomes.contains(biome)) {
                return true;
            }
        }

        return false;
    }

    @Override
    protected boolean extraSpawningChecks(Structure.GenerationContext context, BlockPos blockPos) {
        ChunkPos chunkPos = context.chunkPos();
        if (this.biomeRadius.isPresent() && !(context.biomeSource() instanceof CheckerboardColumnBiomeSource)) {
            int validBiomeRange = this.biomeRadius.get();
            int sectionY = blockPos.getY();
            if (this.projectStartToHeightmap.isPresent()) {
                sectionY += context.chunkGenerator().getFirstOccupiedHeight(blockPos.getX(), blockPos.getZ(), this.projectStartToHeightmap.get(), context.heightAccessor(), context.randomState());
            }

            sectionY = QuartPos.fromBlock(sectionY);

            for(int curChunkX = chunkPos.x - validBiomeRange; curChunkX <= chunkPos.x + validBiomeRange; ++curChunkX) {
                for(int curChunkZ = chunkPos.z - validBiomeRange; curChunkZ <= chunkPos.z + validBiomeRange; ++curChunkZ) {
                    Holder<Biome> biome = context.biomeSource().getNoiseBiome(QuartPos.toBlock(curChunkX), sectionY, QuartPos.toBlock(curChunkZ), context.randomState().sampler());
                    if (!context.validBiome().test(biome)) {
                        return false;
                    }
                }
            }
        }

        if (!this.checkBiome(blockPos, context)) {
            return false;
        }

        if (this.cannotSpawnInLiquid) {
            BlockPos centerOfChunk = chunkPos.getMiddleBlockPosition(0);
            int landHeight = context.chunkGenerator().getFirstOccupiedHeight(centerOfChunk.getX(), centerOfChunk.getZ(), Types.WORLD_SURFACE_WG, context.heightAccessor(), context.randomState());
            NoiseColumn columnOfBlocks = context.chunkGenerator().getBaseColumn(centerOfChunk.getX(), centerOfChunk.getZ(), context.heightAccessor(), context.randomState());
            BlockState topBlock = columnOfBlocks.getBlock(centerOfChunk.getY() + landHeight);
            if (!topBlock.getFluidState().isEmpty()) {
                return false;
            }
        }

        if (this.terrainHeightCheckRadius.isPresent() && (this.allowedTerrainHeightRange.isPresent() || this.minYAllowed.isPresent())) {
            int maxTerrainHeight = Integer.MIN_VALUE;
            int minTerrainHeight = Integer.MAX_VALUE;
            int terrainCheckRange = this.terrainHeightCheckRadius.get();

            for(int curChunkX = chunkPos.x - terrainCheckRange; curChunkX <= chunkPos.x + terrainCheckRange; ++curChunkX) {
                for(int curChunkZ = chunkPos.z - terrainCheckRange; curChunkZ <= chunkPos.z + terrainCheckRange; ++curChunkZ) {
                    int height = context.chunkGenerator().getFirstFreeHeight((curChunkX << 4) + 7, (curChunkZ << 4) + 7, this.projectStartToHeightmap.orElse(Types.WORLD_SURFACE_WG), context.heightAccessor(), context.randomState());
                    maxTerrainHeight = Math.max(maxTerrainHeight, height);
                    minTerrainHeight = Math.min(minTerrainHeight, height);
                    if (this.minYAllowed.isPresent() && minTerrainHeight < this.minYAllowed.get()) {
                        return false;
                    }

                    if (this.maxYAllowed.isPresent() && minTerrainHeight > this.maxYAllowed.get()) {
                        return false;
                    }
                }
            }

            if (this.allowedTerrainHeightRange.isPresent() && maxTerrainHeight - minTerrainHeight > this.allowedTerrainHeightRange.get()) {
                return false;
            }
        }

        return true;
    }

    @Override
    public Optional<Structure.GenerationStub> findGenerationPoint(Structure.GenerationContext context) {
        int offsetY = this.startHeight.sample(context.random(), new WorldGenerationContext(context.chunkGenerator(), context.heightAccessor()));
        BlockPos blockpos = new BlockPos(context.chunkPos().getMinBlockX(), offsetY, context.chunkPos().getMinBlockZ());
        if (!this.extraSpawningChecks(context, blockpos)) {
            return Optional.empty();
        }

        int topClipOff = Integer.MAX_VALUE;
        int bottomClipOff = Integer.MIN_VALUE;
        if (this.allowedYRangeFromStart.isPresent()) {
            topClipOff = blockpos.getY() + this.allowedYRangeFromStart.get();
            bottomClipOff = blockpos.getY() - this.allowedYRangeFromStart.get();
        }

        if (this.maxYAllowed.isPresent()) {
            topClipOff = Math.min(topClipOff, this.maxYAllowed.get());
        }

        if (this.minYAllowed.isPresent()) {
            bottomClipOff = Math.max(bottomClipOff, this.minYAllowed.get());
        }

        String rotationString = this.rotationToBiome(blockpos, context);
        if (rotationString == null) {
            throw new RuntimeException(new Exception("Integrated API Found Null Rotation for Biome Facing Structure. REPORT THIS TO CRAISIN!"));
        }

        // Create effectively final copies for lambda capture
        final int finalTopClipOff = topClipOff;
        final int finalBottomClipOff = bottomClipOff;

        return PieceLimitedJigsawManager.assembleJigsawStructure(context, this.startPool, this.size, context.registryAccess().registryOrThrow(Registries.STRUCTURE).getKey(this), blockpos, false, this.projectStartToHeightmap, topClipOff, bottomClipOff, null, this.maxDistanceFromCenter, rotationString, this.buryingType, (structurePiecesBuilder, pieces) -> this.postLayoutAdjustments(structurePiecesBuilder, context, offsetY, blockpos, finalTopClipOff, finalBottomClipOff, pieces));
    }

    @Override
    public StructureType<?> type() {
        return IAStructures.BIOME_FACING_STRUCTURE.get();
    }
}
