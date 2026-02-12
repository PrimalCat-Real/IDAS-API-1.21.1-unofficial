package primalcat.integrated_api.world.terrainadaptaion;

import com.mojang.serialization.MapCodec;

public class LargeCarvedTopNoBeardAdaptation extends EnhancedTerrainAdaptation {
    private static final LargeCarvedTopNoBeardAdaptation INSTANCE = new LargeCarvedTopNoBeardAdaptation();
    public static final MapCodec<LargeCarvedTopNoBeardAdaptation> CODEC = MapCodec.unit(() -> INSTANCE);

    public LargeCarvedTopNoBeardAdaptation() {
        super(24, 16, true, false);
    }

    public EnhancedTerrainAdaptationType<?> type() {
        return EnhancedTerrainAdaptationType.LARGE_CARVED_TOP_NO_BEARD;
    }
}
