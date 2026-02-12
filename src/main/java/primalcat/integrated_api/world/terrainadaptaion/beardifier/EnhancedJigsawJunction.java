package primalcat.integrated_api.world.terrainadaptaion.beardifier;

import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;
import primalcat.integrated_api.world.terrainadaptaion.EnhancedTerrainAdaptation;

public record EnhancedJigsawJunction(JigsawJunction jigsawJunction, EnhancedTerrainAdaptation pieceTerrainAdaptation) {
}
