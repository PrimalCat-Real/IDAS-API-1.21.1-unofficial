package primalcat.integrated_api.world.condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import primalcat.integrated_api.world.structures.conditions.StructureContext;

public class AlwaysTrueCondition extends StructureCondition {
    private static final AlwaysTrueCondition INSTANCE = new AlwaysTrueCondition();
    public static final MapCodec<AlwaysTrueCondition> CODEC = MapCodec.unit(() -> INSTANCE);

    public StructureConditionType<?> type() {
        return StructureConditionType.ALWAYS_TRUE;
    }

    public boolean passes(StructureContext ctx) {
        return true;
    }
}
