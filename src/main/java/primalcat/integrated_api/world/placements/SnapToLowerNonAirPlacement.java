package primalcat.integrated_api.world.placements;

import com.mojang.serialization.MapCodec;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementModifier;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import primalcat.integrated_api.modinit.IAPlacements;

public class SnapToLowerNonAirPlacement extends PlacementModifier {
    private static final SnapToLowerNonAirPlacement INSTANCE = new SnapToLowerNonAirPlacement();
    public static final MapCodec<SnapToLowerNonAirPlacement> CODEC = MapCodec.unit(() -> INSTANCE);

    public static SnapToLowerNonAirPlacement snapToLowerNonAir() {
        return INSTANCE;
    }

    @Override
    public final Stream<BlockPos> getPositions(PlacementContext placementContext, RandomSource random, BlockPos blockPos) {
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos().set(blockPos);

        while(placementContext.getBlockState(mutable).isAir() && mutable.getY() > placementContext.getMinBuildHeight()) {
            mutable.move(Direction.DOWN);
        }

        return Stream.of(mutable.immutable());
    }

    @Override
    public PlacementModifierType<?> type() {
        return IAPlacements.SNAP_TO_LOWER_NON_AIR_PLACEMENT.get();
    }
}
