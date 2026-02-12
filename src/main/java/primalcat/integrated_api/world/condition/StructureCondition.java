package primalcat.integrated_api.world.condition;

import primalcat.integrated_api.world.structures.conditions.StructureContext;

public abstract class StructureCondition {
    public static final StructureCondition ALWAYS_TRUE = new AlwaysTrueCondition();

    public abstract StructureConditionType<?> type();

    public abstract boolean passes(StructureContext ctx);
}
