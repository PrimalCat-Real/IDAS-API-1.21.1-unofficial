package primalcat.integrated_api.world.structures.placements;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.core.Vec3i;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import primalcat.integrated_api.modinit.IAStructurePlacementType;

public class StrongholdPlacement extends RandomSpreadStructurePlacement {
    
    public static final MapCodec<StrongholdPlacement> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
            Vec3i.offsetCodec(16).optionalFieldOf("locate_offset", Vec3i.ZERO).forGetter(StrongholdPlacement::locateOffset),
            FrequencyReductionMethod.CODEC.optionalFieldOf("frequency_reduction_method", FrequencyReductionMethod.DEFAULT).forGetter(StrongholdPlacement::frequencyReductionMethod),
            Codec.floatRange(0.0F, 1.0F).optionalFieldOf("frequency", 1.0F).forGetter(StrongholdPlacement::frequency),
            ExtraCodecs.POSITIVE_INT.fieldOf("salt").forGetter(StrongholdPlacement::salt),
            ExclusionZone.CODEC.optionalFieldOf("exclusion_zone").forGetter(StrongholdPlacement::exclusionZone),
            ExtraCodecs.POSITIVE_INT.fieldOf("spacing").forGetter(RandomSpreadStructurePlacement::spacing),
            ExtraCodecs.POSITIVE_INT.fieldOf("separation").forGetter(RandomSpreadStructurePlacement::separation),
            RandomSpreadType.CODEC.optionalFieldOf("spread_type", RandomSpreadType.LINEAR).forGetter(RandomSpreadStructurePlacement::spreadType),
            ExtraCodecs.POSITIVE_INT.fieldOf("chunk_distance_to_first_ring").forGetter(StrongholdPlacement::chunkDistanceToFirstRing),
            ExtraCodecs.POSITIVE_INT.fieldOf("ring_chunk_thickness").forGetter(StrongholdPlacement::ringChunkThickness),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("max_ring_section").forGetter(StrongholdPlacement::maxRingSection)
    ).apply(instance, instance.stable(StrongholdPlacement::new)));

    private final int chunkDistanceToFirstRing;
    private final int ringChunkThickness;
    private final Optional<Integer> maxRingSection;

    public StrongholdPlacement(Vec3i locateOffset, StructurePlacement.FrequencyReductionMethod frequencyReductionMethod, Float frequency, Integer salt, Optional<StructurePlacement.ExclusionZone> exclusionZone, Integer spacing, Integer separation, RandomSpreadType randomSpreadType, Integer chunkDistanceToFirstRing, Integer ringChunkThickness, Optional<Integer> maxRingSection) {
        super(locateOffset, frequencyReductionMethod, frequency, salt, exclusionZone, spacing, separation, randomSpreadType);
        this.chunkDistanceToFirstRing = chunkDistanceToFirstRing;
        this.ringChunkThickness = ringChunkThickness;
        this.maxRingSection = maxRingSection;
    }

    @Override
    protected boolean isPlacementChunk(ChunkGeneratorStructureState chunkGeneratorStructureState, int chunkX, int chunkZ) {
        long seed = chunkGeneratorStructureState.getLevelSeed();
        ChunkPos chunkPos = this.getPotentialStructureChunk(seed, chunkX, chunkZ);
        if (chunkPos.x == chunkX && chunkPos.z == chunkZ) {
            int chunkDistance = (int) Math.sqrt((double) (chunkX * chunkX + chunkZ * chunkZ));
            int shiftedChunkDistance = chunkDistance + (this.ringChunkThickness - this.chunkDistanceToFirstRing);
            int ringSection = shiftedChunkDistance / this.ringChunkThickness;
            if (this.maxRingSection.isPresent() && ringSection > this.maxRingSection.get()) {
                return false;
            } else {
                return ringSection % 2 == 1;
            }
        } else {
            return false;
        }
    }

    @Override
    public StructurePlacementType<?> type() {
        return IAStructurePlacementType.STRONGHOLD_PLACEMENT.get();
    }

    public int chunkDistanceToFirstRing() {
        return this.chunkDistanceToFirstRing;
    }

    public int ringChunkThickness() {
        return this.ringChunkThickness;
    }

    public Optional<Integer> maxRingSection() {
        return this.maxRingSection;
    }
}
