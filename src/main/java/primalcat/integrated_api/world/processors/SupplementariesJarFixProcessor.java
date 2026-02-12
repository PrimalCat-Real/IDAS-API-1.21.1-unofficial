package primalcat.integrated_api.world.processors;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import primalcat.integrated_api.IntegratedAPI;
import primalcat.integrated_api.modinit.IAProcessors;

/**
 * Processor that fixes NBT data for Supplementaries/Moonlight blocks that have old fluid format.
 * In 1.21, Moonlight changed the SoftFluidStack format to require an "id" field.
 * Old structures have the old format which causes crashes on load.
 * This processor clears the problematic fluid data so containers are placed empty.
 */
public class SupplementariesJarFixProcessor extends StructureProcessor {
    public static final SupplementariesJarFixProcessor INSTANCE = new SupplementariesJarFixProcessor();
    public static final MapCodec<SupplementariesJarFixProcessor> CODEC = MapCodec.unit(() -> INSTANCE);

    private SupplementariesJarFixProcessor() {}

    @Override
    public StructureTemplate.StructureBlockInfo processBlock(
            LevelReader worldView,
            BlockPos pos,
            BlockPos blockPos,
            StructureTemplate.StructureBlockInfo structureBlockInfoLocal,
            StructureTemplate.StructureBlockInfo structureBlockInfoWorld,
            StructurePlaceSettings structurePlacementData
    ) {
        CompoundTag nbt = structureBlockInfoWorld.nbt();
        if (nbt == null) {
            return structureBlockInfoWorld;
        }

        Block block = structureBlockInfoWorld.state().getBlock();
        ResourceLocation blockId = BuiltInRegistries.BLOCK.getKey(block);

        // Check if this is a Supplementaries block or any block with problematic fluid NBT
        boolean isSupplementaries = blockId.getNamespace().equals("supplementaries");
        boolean hasProblemNbt = hasOldFluidFormat(nbt);

        if (isSupplementaries || hasProblemNbt) {
            if (hasProblemNbt) {
                // Create a new NBT without the problematic fluid data
                CompoundTag fixedNbt = fixNbt(nbt);
                IntegratedAPI.LOGGER.info("Fixed old fluid NBT format for block {} at {}", blockId, structureBlockInfoWorld.pos());
                return new StructureTemplate.StructureBlockInfo(
                        structureBlockInfoWorld.pos(),
                        structureBlockInfoWorld.state(),
                        fixedNbt
                );
            }
        }

        return structureBlockInfoWorld;
    }

    private boolean hasOldFluidFormat(CompoundTag nbt) {
        // Check FluidHolder compound (used by jars, etc.)
        if (nbt.contains("FluidHolder", Tag.TAG_COMPOUND)) {
            CompoundTag fluidHolder = nbt.getCompound("FluidHolder");
            // Old format: {CachedColor:0,Count:0,Fluid:"minecraft:empty"} - no "id" field
            if (fluidHolder.contains("Fluid") && !fluidHolder.contains("id")) {
                return true;
            }
            if (fluidHolder.contains("Count") && fluidHolder.contains("CachedColor") && !fluidHolder.contains("id")) {
                return true;
            }
        }

        // Check for SoftFluidTank data directly
        if (nbt.contains("SoftFluidTank", Tag.TAG_COMPOUND)) {
            CompoundTag tank = nbt.getCompound("SoftFluidTank");
            if (tank.contains("Fluid") && !tank.contains("id")) {
                return true;
            }
        }

        // Check for direct fluid data at root level
        if ((nbt.contains("Fluid") || nbt.contains("Count") || nbt.contains("CachedColor")) && !nbt.contains("id")) {
            // Only if it looks like fluid data (has Count which is typical for fluid stacks)
            if (nbt.contains("Count") || nbt.contains("CachedColor")) {
                return true;
            }
        }

        return false;
    }

    private CompoundTag fixNbt(CompoundTag nbt) {
        CompoundTag fixed = nbt.copy();

        // Remove problematic fluid data - container will be empty
        fixed.remove("FluidHolder");
        fixed.remove("SoftFluidTank");

        // If there's direct fluid data in old format, remove it
        if ((fixed.contains("Fluid") || fixed.contains("Count") || fixed.contains("CachedColor")) && !fixed.contains("id")) {
            fixed.remove("Fluid");
            fixed.remove("Count");
            fixed.remove("CachedColor");
        }

        return fixed;
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return IAProcessors.SUPPLEMENTARIES_JAR_FIX_PROCESSOR.get();
    }
}
