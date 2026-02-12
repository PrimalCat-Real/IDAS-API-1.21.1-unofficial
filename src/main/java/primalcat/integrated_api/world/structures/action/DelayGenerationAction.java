package primalcat.integrated_api.world.structures.action;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import primalcat.integrated_api.world.structures.conditions.StructureContext;
import primalcat.integrated_api.world.structures.pieces.assembler.PieceEntry;

public class DelayGenerationAction extends StructureAction {
    private static final DelayGenerationAction INSTANCE = new DelayGenerationAction();
    
    public static final MapCodec<DelayGenerationAction> CODEC = MapCodec.unit(() -> INSTANCE);

    @Override
    public StructureActionType<?> type() {
        return StructureActionType.DELAY_GENERATION;
    }

    @Override
    public void apply(StructureContext ctx, PieceEntry targetPieceEntry) {
        targetPieceEntry.setDelayGeneration(true);
    }
}
