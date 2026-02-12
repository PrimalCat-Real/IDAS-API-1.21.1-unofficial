package primalcat.integrated_api.world.structures.action;

import primalcat.integrated_api.world.structures.conditions.StructureContext;
import primalcat.integrated_api.world.structures.pieces.assembler.PieceEntry;

public abstract class StructureAction {
    public abstract StructureActionType<?> type();

    public abstract void apply(StructureContext ctx, PieceEntry pieceEntry);
}
