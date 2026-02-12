package primalcat.integrated_api.world.terrainadaptaion.beardifier;

import net.minecraft.world.level.levelgen.structure.BoundingBox;
import primalcat.integrated_api.world.terrainadaptaion.EnhancedTerrainAdaptation;

public record EnhancedBeardifierRigid(BoundingBox pieceBoundingBox, EnhancedTerrainAdaptation pieceTerrainAdaptation, int pieceGroundLevelDelta) {
}
