package primalcat.integrated_api.world.condition;


import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import primalcat.integrated_api.world.structures.conditions.StructureContext;

public class NotCondition extends StructureCondition {
    public static final MapCodec<NotCondition> CODEC = RecordCodecBuilder.mapCodec((builder) -> builder.group(StructureConditionType.CONDITION_CODEC.fieldOf("condition").forGetter((condition) -> condition.condition)).apply(builder, NotCondition::new));
    private final StructureCondition condition;

    public NotCondition(StructureCondition condition) {
        this.condition = condition;
    }

    public StructureConditionType<?> type() {
        return StructureConditionType.NOT;
    }

    public boolean passes(StructureContext ctx) {
        return !this.condition.passes(ctx);
    }
}
