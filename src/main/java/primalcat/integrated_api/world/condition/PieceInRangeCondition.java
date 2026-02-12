package primalcat.integrated_api.world.condition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.pools.SinglePoolElement;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import primalcat.integrated_api.IntegratedAPI;
import primalcat.integrated_api.mixins.structures.SinglePoolElementAccessor;
import primalcat.integrated_api.world.structures.pieces.IASinglePoolElement;
import primalcat.integrated_api.world.structures.conditions.StructureContext;
import primalcat.integrated_api.world.structures.pieces.assembler.PieceEntry;

public class PieceInRangeCondition extends StructureCondition {
    private static final ResourceLocation ALL = ResourceLocation.fromNamespaceAndPath("integrated_api", "all");
    public static final MapCodec<PieceInRangeCondition> CODEC = RecordCodecBuilder.mapCodec((builder) -> builder.group(ResourceLocation.CODEC.listOf().optionalFieldOf("pieces", new ArrayList<>()).forGetter((conditon) -> conditon.matchPieces), Codec.INT.optionalFieldOf("above_range", 0).forGetter((conditon) -> conditon.aboveRange), Codec.INT.optionalFieldOf("horizontal_range", 0).forGetter((conditon) -> conditon.horizontalRange), Codec.INT.optionalFieldOf("below_range", 0).forGetter((conditon) -> conditon.belowRange)).apply(builder, PieceInRangeCondition::new));
    private final List<ResourceLocation> matchPieces;
    private final Integer aboveRange;
    private final Integer horizontalRange;
    private final Integer belowRange;

    public PieceInRangeCondition(List<ResourceLocation> pieces, int aboveRange, int horizontalRange, int belowRange) {
        this.matchPieces = new ArrayList<>(pieces);
        this.aboveRange = aboveRange;
        this.horizontalRange = horizontalRange;
        this.belowRange = belowRange;
        if (this.matchPieces.isEmpty()) {
            this.matchPieces.add(ALL);
        }
    }

    @Override
    public StructureConditionType<?> type() {
        return StructureConditionType.PIECE_IN_RANGE;
    }

    @Override
    public boolean passes(StructureContext ctx) {
        StructureTemplateManager templateManager = ctx.structureTemplateManager();
        List<PieceEntry> pieces = ctx.pieces();
        PieceEntry pieceEntry = ctx.pieceEntry();
        if (templateManager == null) {
            IntegratedAPI.LOGGER.error("Missing required field 'structureTemplateManager' for piece_in_range condition!");
        }

        if (pieces == null) {
            IntegratedAPI.LOGGER.error("Missing required field 'pieces' for piece_in_range condition!");
        }

        if (pieceEntry == null) {
            IntegratedAPI.LOGGER.error("Missing required field 'pieceEntry' for piece_in_horizontal_direction condition!");
        }

        if (templateManager != null && pieces != null && pieceEntry != null) {
            PoolElementStructurePiece piece = pieceEntry.getPiece();
            BoundingBox searchBox = new BoundingBox(piece.getBoundingBox().minX() - this.horizontalRange, piece.getBoundingBox().minY() - this.belowRange, piece.getBoundingBox().minZ() - this.horizontalRange, piece.getBoundingBox().maxX() + this.horizontalRange, piece.getBoundingBox().maxY() + this.aboveRange, piece.getBoundingBox().maxZ() + this.horizontalRange);

            for(PieceEntry otherPieceEntry : pieces) {
                PoolElementStructurePiece otherPiece = otherPieceEntry.getPiece();
                if ((otherPiece.getElement() instanceof SinglePoolElement || otherPiece.getElement() instanceof IASinglePoolElement) && !otherPiece.getBoundingBox().equals(piece.getBoundingBox())) {
                    StructureTemplate otherStructureTemplate;
                    if (otherPiece.getElement() instanceof IASinglePoolElement iaElement) {
                        otherStructureTemplate = iaElement.getTemplate(templateManager);
                    } else {
                        otherStructureTemplate = ((SinglePoolElementAccessor)otherPiece.getElement()).callGetTemplate(templateManager);
                    }

                    for(ResourceLocation matchPieceId : this.matchPieces) {
                        StructureTemplate structureTemplate = templateManager.getOrCreate(matchPieceId);
                        if ((otherStructureTemplate == structureTemplate || matchPieceId.equals(ALL)) && otherPiece.getBoundingBox().intersects(searchBox) && !otherPiece.getBoundingBox().intersects(piece.getBoundingBox())) {
                            return true;
                        }
                    }
                }
            }

            return false;
        } else {
            return false;
        }
    }
}
