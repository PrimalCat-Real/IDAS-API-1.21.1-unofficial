package primalcat.integrated_api.world.condition;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import net.minecraft.util.ExtraCodecs;
import primalcat.integrated_api.world.structures.conditions.StructureContext;

public class DepthCondition extends StructureCondition {
    public static final MapCodec<DepthCondition> CODEC = RecordCodecBuilder.mapCodec((builder) -> builder.group(ExtraCodecs.POSITIVE_INT.optionalFieldOf("min_required_depth").forGetter((condition) -> condition.minRequiredDepth), ExtraCodecs.POSITIVE_INT.optionalFieldOf("max_possible_depth").forGetter((condition) -> condition.maxPossibleDepth)).apply(builder, DepthCondition::new));
    public final Optional<Integer> minRequiredDepth;
    public final Optional<Integer> maxPossibleDepth;

    public DepthCondition(Optional<Integer> minRequiredDepth, Optional<Integer> maxPossibleDepth) {
        this.minRequiredDepth = minRequiredDepth;
        this.maxPossibleDepth = maxPossibleDepth;
    }

    public StructureConditionType<?> type() {
        return StructureConditionType.DEPTH;
    }

    public boolean passes(StructureContext ctx) {
        int depth = ctx.depth();
        boolean isAtMinRequiredDepth = this.minRequiredDepth.isEmpty() || (Integer)this.minRequiredDepth.get() <= depth;
        boolean isAtMaxAllowableDepth = this.maxPossibleDepth.isEmpty() || (Integer)this.maxPossibleDepth.get() >= depth;
        return isAtMinRequiredDepth && isAtMaxAllowableDepth;
    }
}
