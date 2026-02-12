package primalcat.integrated_api.world.condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import primalcat.integrated_api.world.structures.conditions.StructureContext;

public class AnyOfCondition extends StructureCondition {
    public static final MapCodec<AnyOfCondition> CODEC = RecordCodecBuilder.mapCodec((builder) -> builder.group(StructureConditionType.CONDITION_CODEC.listOf().fieldOf("conditions").forGetter((condition) -> condition.conditions)).apply(builder, AnyOfCondition::new));
    private final List<StructureCondition> conditions;

    public AnyOfCondition(List<StructureCondition> conditions) {
        this.conditions = conditions;
    }

    public StructureConditionType<?> type() {
        return StructureConditionType.ANY_OF;
    }

    public boolean passes(StructureContext ctx) {
        return this.conditions.stream().anyMatch((condition) -> condition.passes(ctx));
    }
}
