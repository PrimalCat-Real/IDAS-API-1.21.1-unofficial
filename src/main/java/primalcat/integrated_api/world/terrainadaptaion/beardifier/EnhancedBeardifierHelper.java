package primalcat.integrated_api.world.terrainadaptaion.beardifier;

import primalcat.integrated_api.world.structures.JigsawStructure;
import primalcat.integrated_api.world.structures.pieces.IAPoolElement;
import primalcat.integrated_api.world.terrainadaptaion.EnhancedTerrainAdaptation;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.levelgen.Beardifier;
import net.minecraft.world.level.levelgen.DensityFunction;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pools.JigsawJunction;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool.Projection;

public class EnhancedBeardifierHelper {
    public static Beardifier forStructuresInChunk(StructureManager structureManager, ChunkPos chunkPos, Beardifier original) {
        ObjectList<EnhancedBeardifierRigid> enhancedBeardifierRigidList = new ObjectArrayList<>(10);
        ObjectList<EnhancedJigsawJunction> enhancedJunctionList = new ObjectArrayList<>(10);
        int chunkMinBlockX = chunkPos.getMinBlockX();
        int chunkMinBlockZ = chunkPos.getMinBlockZ();

        for(StructureStart structureStart : structureManager.startsForStructure(chunkPos, (structure) -> structure instanceof JigsawStructure)) {
            EnhancedTerrainAdaptation structureTerrainAdaptation = ((JigsawStructure)structureStart.getStructure()).enhancedTerrainAdaptation;
            int kernelRadius = structureTerrainAdaptation.getKernelRadius();

            for(StructurePiece structurePiece : structureStart.getPieces()) {
                if (structurePiece instanceof PoolElementStructurePiece poolPiece) {
                    StructurePoolElement element = poolPiece.getElement();
                    if (element instanceof IAPoolElement iaElement) {
                        if (iaElement.getEnhancedTerrainAdaptation().isPresent()) {
                            kernelRadius = Math.max(kernelRadius, iaElement.getEnhancedTerrainAdaptation().get().getKernelRadius());
                        }
                    }
                }
            }

            if (kernelRadius > 0) {
                int finalKernelRadius = kernelRadius;
                for(StructurePiece nearbyPiece : structureStart.getPieces().stream().filter((structurePiecex) -> structurePiecex.isCloseToChunk(chunkPos, finalKernelRadius)).toList()) {
                    if (nearbyPiece instanceof PoolElementStructurePiece poolElementPiece) {
                        StructureTemplatePool.Projection projection = poolElementPiece.getElement().getProjection();
                        EnhancedTerrainAdaptation pieceTerrainAdaptation = structureTerrainAdaptation;
                        StructurePoolElement poolElement = poolElementPiece.getElement();
                        if (poolElement instanceof IAPoolElement iaElement) {
                            if (iaElement.getEnhancedTerrainAdaptation().isPresent()) {
                                pieceTerrainAdaptation = iaElement.getEnhancedTerrainAdaptation().get();
                            }
                        }

                        if (pieceTerrainAdaptation != EnhancedTerrainAdaptation.NONE) {
                            int pieceKernelRadius = pieceTerrainAdaptation.getKernelRadius();
                            if (projection == Projection.RIGID) {
                                enhancedBeardifierRigidList.add(new EnhancedBeardifierRigid(poolElementPiece.getBoundingBox(), pieceTerrainAdaptation, poolElementPiece.getGroundLevelDelta()));
                            }

                            for(JigsawJunction jigsawJunction : poolElementPiece.getJunctions()) {
                                int sourceX = jigsawJunction.getSourceX();
                                int sourceZ = jigsawJunction.getSourceZ();
                                if (sourceX > chunkMinBlockX - pieceKernelRadius && sourceZ > chunkMinBlockZ - pieceKernelRadius && sourceX < chunkMinBlockX + 15 + pieceKernelRadius && sourceZ < chunkMinBlockZ + 15 + pieceKernelRadius) {
                                    enhancedJunctionList.add(new EnhancedJigsawJunction(jigsawJunction, pieceTerrainAdaptation));
                                }
                            }
                        }
                    } else if (structureTerrainAdaptation != EnhancedTerrainAdaptation.NONE) {
                        enhancedBeardifierRigidList.add(new EnhancedBeardifierRigid(nearbyPiece.getBoundingBox(), structureTerrainAdaptation, 0));
                    }
                }
            }
        }

        // Set enhanced iterators on the original beardifier via the mixin interface
        ((EnhancedBeardifierData)original).setEnhancedRigidIterator(enhancedBeardifierRigidList.iterator());
        ((EnhancedBeardifierData)original).setEnhancedJunctionIterator(enhancedJunctionList.iterator());
        return original;
    }

    public static double computeDensity(DensityFunction.FunctionContext ctx, double density, EnhancedBeardifierData data) {
        int x = ctx.blockX();
        int y = ctx.blockY();

        int z;
        double densityFactor;
        for(z = ctx.blockZ(); data.getEnhancedRigidIterator() != null && data.getEnhancedRigidIterator().hasNext(); density += densityFactor) {
            EnhancedBeardifierRigid rigid = data.getEnhancedRigidIterator().next();
            BoundingBox pieceBoundingBox = rigid.pieceBoundingBox();
            int adjustedPieceMinY = pieceBoundingBox.minY();
            EnhancedTerrainAdaptation pieceTerrainAdaptation = rigid.pieceTerrainAdaptation();
            int xDistanceToBoundingBox = Math.max(0, Math.max(pieceBoundingBox.minX() - x, x - pieceBoundingBox.maxX()));
            int yDistanceToBoundingBox = Math.max(0, Math.max(adjustedPieceMinY - y, y - pieceBoundingBox.maxY()));
            int zDistanceToBoundingBox = Math.max(0, Math.max(pieceBoundingBox.minZ() - z, z - pieceBoundingBox.maxZ()));
            int yDistanceToAdjustedPieceBottom = y - adjustedPieceMinY;
            densityFactor = 0.0;
            if (pieceTerrainAdaptation != EnhancedTerrainAdaptation.NONE) {
                densityFactor = pieceTerrainAdaptation.computeDensityFactor(xDistanceToBoundingBox, yDistanceToBoundingBox, zDistanceToBoundingBox, yDistanceToAdjustedPieceBottom) * 0.8;
            }
        }

        data.getEnhancedRigidIterator().back(Integer.MAX_VALUE);

        while(data.getEnhancedJunctionIterator() != null && data.getEnhancedJunctionIterator().hasNext()) {
            EnhancedJigsawJunction enhancedJigsawJunction = data.getEnhancedJunctionIterator().next();
            JigsawJunction jigsawJunction = enhancedJigsawJunction.jigsawJunction();
            EnhancedTerrainAdaptation pieceTerrainAdaptation = enhancedJigsawJunction.pieceTerrainAdaptation();
            int xDistanceToJunction = x - jigsawJunction.getSourceX();
            int yDistanceToJunction = y - jigsawJunction.getSourceGroundY();
            int zDistanceToJunction = z - jigsawJunction.getSourceZ();
            density += pieceTerrainAdaptation.computeDensityFactor(xDistanceToJunction, yDistanceToJunction, zDistanceToJunction, yDistanceToJunction) * 0.4;
        }

        data.getEnhancedJunctionIterator().back(Integer.MAX_VALUE);
        return density;
    }
}
