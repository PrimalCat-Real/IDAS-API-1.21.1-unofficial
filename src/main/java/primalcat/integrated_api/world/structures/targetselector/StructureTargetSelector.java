package primalcat.integrated_api.world.structures.targetselector;

import java.util.List;
import primalcat.integrated_api.world.structures.conditions.StructureContext;
import primalcat.integrated_api.world.structures.pieces.assembler.PieceEntry;

public abstract class StructureTargetSelector {
    public abstract StructureTargetSelectorType<?> type();

    public abstract List<PieceEntry> apply(StructureContext ctx);
}
