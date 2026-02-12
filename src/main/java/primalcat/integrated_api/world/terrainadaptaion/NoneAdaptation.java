package primalcat.integrated_api.world.terrainadaptaion;

import com.mojang.serialization.MapCodec;

public class NoneAdaptation extends EnhancedTerrainAdaptation {
    private static final NoneAdaptation INSTANCE = new NoneAdaptation();
    public static final MapCodec<NoneAdaptation> CODEC = MapCodec.unit(() -> INSTANCE);

    public NoneAdaptation() {
        super(0, 0, false, false);
    }

    public EnhancedTerrainAdaptationType<?> type() {
        return EnhancedTerrainAdaptationType.NONE;
    }

    public double computeDensityFactor(int xDistance, int yDistance, int zDistance, int yDistanceToBeardBase) {
        return (double)0.0F;
    }
}
