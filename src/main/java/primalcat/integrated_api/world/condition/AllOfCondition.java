package primalcat.integrated_api.world.condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import primalcat.integrated_api.world.structures.conditions.StructureContext;

public class AllOfCondition extends StructureCondition {
    public static final MapCodec<AllOfCondition> CODEC = RecordCodecBuilder.mapCodec((builder) -> builder.group(StructureConditionType.CONDITION_CODEC.listOf().fieldOf("conditions").forGetter((condition) -> condition.conditions)).apply(builder, AllOfCondition::new));
    private final List<StructureCondition> conditions;

    public AllOfCondition(List<StructureCondition> conditions) {
        this.conditions = conditions;
    }

    public StructureConditionType<?> type() {
        return StructureConditionType.ALL_OF;
    }

    public boolean passes(StructureContext ctx) {
        return this.conditions.stream().allMatch((condition) -> condition.passes(ctx));
    }
}
