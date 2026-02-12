package primalcat.integrated_api.world.processors;

import com.google.common.collect.ImmutableList;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import primalcat.integrated_api.IntegratedAPI;
import primalcat.integrated_api.modinit.IAProcessors;
import primalcat.integrated_api.utils.PlatformHooks;


public class IntegratedBlockReplaceProcessor extends StructureProcessor {
    public static final MapCodec<IntegratedBlockReplaceProcessor> CODEC = RecordCodecBuilder.mapCodec((instance) -> instance.group(
            BuiltInRegistries.BLOCK.byNameCodec().fieldOf("input_block").forGetter((config) -> config.inputBlock),
            Codec.STRING.fieldOf("required_mod").forGetter((config) -> config.requiredMod),
            Codec.STRING.optionalFieldOf("output_block").forGetter((config) -> config.outputBlockId),
            Codec.STRING.listOf().optionalFieldOf("output_blocks", ImmutableList.of()).forGetter((config) -> config.outputBlockIds),
            Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter((config) -> config.probability),
            Codec.STRING.optionalFieldOf("otherwise_block").forGetter((config) -> config.otherwiseBlockId)
    ).apply(instance, instance.stable(IntegratedBlockReplaceProcessor::new)));

    private final Block inputBlock;
    private final String requiredMod;
    private final Optional<String> outputBlockId;
    private final List<String> outputBlockIds;
    private final float probability;
    private final Optional<String> otherwiseBlockId;

    private IntegratedBlockReplaceProcessor(Block inputBlock, String requiredMod, Optional<String> outputBlockId, List<String> outputBlockIds, float probability, Optional<String> otherwiseBlockId) {
        this.inputBlock = inputBlock;
        this.requiredMod = requiredMod;
        this.outputBlockId = outputBlockId;
        this.outputBlockIds = outputBlockIds;
        this.probability = probability;
        this.otherwiseBlockId = otherwiseBlockId;
    }

    private Optional<Block> getBlockFromId(String blockId) {
        ResourceLocation resourceLocation = ResourceLocation.tryParse(blockId);
        if (resourceLocation == null) {
            return Optional.empty();
        }
        if (BuiltInRegistries.BLOCK.containsKey(resourceLocation)) {
            return Optional.of(BuiltInRegistries.BLOCK.get(resourceLocation));
        }
        return Optional.empty();
    }

    @Override
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader worldView, BlockPos pos, BlockPos blockPos, StructureTemplate.StructureBlockInfo structureBlockInfoLocal, StructureTemplate.StructureBlockInfo structureBlockInfoWorld, StructurePlaceSettings structurePlacementData) {
        if (structureBlockInfoWorld.state().getBlock() == this.inputBlock) {
            if (PlatformHooks.isModLoaded(this.requiredMod)) {
                RandomSource random = RandomSource.create();
                if (random.nextFloat() < this.probability) {
                    if (this.outputBlockId.isPresent()) {
                        Optional<Block> outputBlock = getBlockFromId(this.outputBlockId.get());
                        if (outputBlock.isPresent()) {
                            BlockState newBlockState = outputBlock.get().defaultBlockState();
                            return new StructureTemplate.StructureBlockInfo(structureBlockInfoWorld.pos(), newBlockState, structureBlockInfoWorld.nbt());
                        } else {
                            IntegratedAPI.LOGGER.warn("Integrated API: Block {} not found in registry", this.outputBlockId.get());
                        }
                    }

                    if (!this.outputBlockIds.isEmpty()) {
                        String selectedBlockId = this.outputBlockIds.get(random.nextInt(this.outputBlockIds.size()));
                        Optional<Block> outputBlock = getBlockFromId(selectedBlockId);
                        if (outputBlock.isPresent()) {
                            BlockState newBlockState = outputBlock.get().defaultBlockState();
                            return new StructureTemplate.StructureBlockInfo(structureBlockInfoWorld.pos(), newBlockState, structureBlockInfoWorld.nbt());
                        } else {
                            IntegratedAPI.LOGGER.warn("Integrated API: Block {} not found in registry", selectedBlockId);
                        }
                    }

                    IntegratedAPI.LOGGER.warn("Integrated API: integrated_api:integrated_block_replace_processor in a processor file has no replacement block of any kind.");
                }
            } else if (this.otherwiseBlockId.isPresent()) {
                Optional<Block> otherwiseBlock = getBlockFromId(this.otherwiseBlockId.get());
                if (otherwiseBlock.isPresent()) {
                    BlockState newBlockState = otherwiseBlock.get().defaultBlockState();
                    return new StructureTemplate.StructureBlockInfo(structureBlockInfoWorld.pos(), newBlockState, structureBlockInfoWorld.nbt());
                }
            }
        }

        return structureBlockInfoWorld;
    }

    @Override
    protected StructureProcessorType<?> getType() {
        return IAProcessors.INTEGRATED_BLOCK_REPLACE_PROCESSOR.get();
    }
}
