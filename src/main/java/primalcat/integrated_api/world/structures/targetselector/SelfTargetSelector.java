package primalcat.integrated_api.world.structures.targetselector;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import java.util.ArrayList;
import java.util.List;
import primalcat.integrated_api.world.structures.conditions.StructureContext;
import primalcat.integrated_api.world.structures.pieces.assembler.PieceEntry;

public class SelfTargetSelector extends StructureTargetSelector {
    private static final SelfTargetSelector INSTANCE = new SelfTargetSelector();
    
    public static final MapCodec<SelfTargetSelector> CODEC = MapCodec.unit(() -> INSTANCE);

    @Override
    public StructureTargetSelectorType<?> type() {
        return StructureTargetSelectorType.SELF;
    }

    @Override
    public List<PieceEntry> apply(StructureContext ctx) {
        List<PieceEntry> list = new ArrayList<>();
        if (ctx.pieceEntry() != null) {
            list.add(ctx.pieceEntry());
        }

        return list;
    }
}
