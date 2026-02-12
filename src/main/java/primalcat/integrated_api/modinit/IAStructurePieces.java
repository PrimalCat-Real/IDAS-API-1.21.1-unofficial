package primalcat.integrated_api.modinit;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.pools.StructurePoolElementType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import primalcat.integrated_api.IntegratedAPI;
import primalcat.integrated_api.world.structures.pieces.IASinglePoolElement;

public final class IAStructurePieces {
    public static final DeferredRegister<StructurePoolElementType<?>> STRUCTURE_POOL_ELEMENT =
            DeferredRegister.create(BuiltInRegistries.STRUCTURE_POOL_ELEMENT, IntegratedAPI.MODID);
    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECE =
            DeferredRegister.create(BuiltInRegistries.STRUCTURE_PIECE, IntegratedAPI.MODID);

    public static final DeferredHolder<StructurePoolElementType<?>, StructurePoolElementType<IASinglePoolElement>> IA_POOL_ELEMENT =
            STRUCTURE_POOL_ELEMENT.register("integrated_api_single_pool_element", () -> () -> IASinglePoolElement.CODEC);

    public static void register(IEventBus eventBus) {
        STRUCTURE_POOL_ELEMENT.register(eventBus);
        STRUCTURE_PIECE.register(eventBus);
    }
}
