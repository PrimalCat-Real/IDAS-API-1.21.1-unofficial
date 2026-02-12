package primalcat.integrated_api.world.placements;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;
import net.minecraft.world.level.levelgen.placement.RepeatingPlacement;
import primalcat.integrated_api.modinit.IAPlacements;

public class UnlimitedCountPlacement extends RepeatingPlacement {
    public static final MapCodec<UnlimitedCountPlacement> CODEC;
    private final IntProvider count;

    private UnlimitedCountPlacement(IntProvider intProvider) {
        this.count = intProvider;
    }

    public static UnlimitedCountPlacement of(IntProvider intProvider) {
        return new UnlimitedCountPlacement(intProvider);
    }

    public static UnlimitedCountPlacement of(int i) {
        return of(ConstantInt.of(i));
    }

    @Override
    protected int count(RandomSource random, BlockPos blockPos) {
        return this.count.sample(random);
    }

    @Override
    public PlacementModifierType<?> type() {
        return IAPlacements.UNLIMITED_COUNT.get();
    }

    static {
        CODEC = IntProvider.CODEC.fieldOf("count").xmap(UnlimitedCountPlacement::new, (countPlacement) -> countPlacement.count);
    }
}
