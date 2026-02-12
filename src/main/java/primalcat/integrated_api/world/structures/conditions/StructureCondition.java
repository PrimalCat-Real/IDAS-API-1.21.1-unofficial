package primalcat.integrated_api.world.structures.conditions;

public abstract class StructureCondition {
    public static final StructureCondition ALWAYS_TRUE = new AlwaysTrueCondition();

    public abstract StructureConditionType<?> type();

    public abstract boolean passes(StructureContext ctx);

    private static class AlwaysTrueCondition extends StructureCondition {
        @Override
        public StructureConditionType<?> type() {
            return StructureConditionType.ALWAYS_TRUE;
        }

        @Override
        public boolean passes(StructureContext ctx) {
            return true;
        }
    }
}
