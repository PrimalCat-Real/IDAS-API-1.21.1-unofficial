package primalcat.integrated_api.utils;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.mojang.datafixers.util.Pair;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.FrontAndTop;
import net.minecraft.core.Vec3i;
import net.minecraft.core.Direction.Plane;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.FallbackResourceManager;
import net.minecraft.server.packs.resources.IoSupplier;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.NoiseColumn;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.JigsawBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.PoolElementStructurePiece;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import primalcat.integrated_api.IntegratedAPI;
import primalcat.integrated_api.mixins.resources.NamespaceResourceManagerAccessor;
import primalcat.integrated_api.mixins.resources.ReloadableResourceManagerImplAccessor;
import primalcat.integrated_api.mixins.structures.JigsawJunctionAccessor;

public final class GeneralUtils {
    private static final Map<BlockState, Boolean> IS_FULLCUBE_MAP = new ConcurrentHashMap<>();

    private GeneralUtils() {
    }

    public static <T> T getRandomEntry(List<Pair<T, Integer>> rlList, RandomSource random) {
        double totalWeight = 0.0;

        for(Pair<T, Integer> pair : rlList) {
            totalWeight += (double)pair.getSecond();
        }

        int index = 0;

        for(double randomWeightPicked = random.nextFloat() * totalWeight; index < rlList.size() - 1; ++index) {
            randomWeightPicked -= (double)rlList.get(index).getSecond();
            if (randomWeightPicked <= 0.0) {
                break;
            }
        }

        return rlList.get(index).getFirst();
    }

    public static boolean isFullCube(BlockGetter world, BlockPos pos, BlockState state) {
        return state == null ? false : IS_FULLCUBE_MAP.computeIfAbsent(state, (stateIn) -> Block.isShapeFullBlock(stateIn.getShape(world, pos)));
    }

    public static BlockState orientateChest(ServerLevelAccessor blockView, BlockPos blockPos, BlockState blockState) {
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        Direction wallDirection = blockState.getValue(HorizontalDirectionalBlock.FACING);

        for(Direction facing : Plane.HORIZONTAL) {
            mutable.set(blockPos).move(facing);
            if (isFullCube(blockView, mutable, blockView.getBlockState(mutable))) {
                wallDirection = facing;
                mutable.move(facing.getOpposite(), 2);
                if (!blockView.getBlockState(mutable).isSolid()) {
                    break;
                }
            }
        }

        return blockState.setValue(HorizontalDirectionalBlock.FACING, wallDirection.getOpposite());
    }

    /**
     * Enchants an item randomly with a given chance.
     * Updated for 1.21.1 enchantment system which uses registry-based Holder system.
     *
     * @param random The random source
     * @param itemToEnchant The item to enchant
     * @param chance The chance (0.0-1.0) to apply an enchantment
     * @param registryAccess The registry access for looking up enchantments
     * @return The (possibly enchanted) item
     */
    public static ItemStack enchantRandomly(RandomSource random, ItemStack itemToEnchant, float chance, RegistryAccess registryAccess) {
        if (itemToEnchant.isEmpty()) {
            return itemToEnchant;
        }

        if (random.nextFloat() < chance) {
            // In 1.21.1, enchantments are accessed via RegistryAccess and use Holder system
            var enchantmentRegistry = registryAccess.registryOrThrow(Registries.ENCHANTMENT);

            // Filter enchantments that can be applied to this item and are discoverable
            List<Holder.Reference<Enchantment>> applicableEnchantments = enchantmentRegistry.holders()
                    .filter(holder -> holder.value().canEnchant(itemToEnchant))
                    .toList();

            if (!applicableEnchantments.isEmpty()) {
                Holder.Reference<Enchantment> selectedEnchantment = applicableEnchantments.get(random.nextInt(applicableEnchantments.size()));
                Enchantment enchantment = selectedEnchantment.value();
                int minLevel = enchantment.getMinLevel();
                int maxLevel = enchantment.getMaxLevel();
                int enchantmentLevel = Mth.randomBetweenInclusive(random, minLevel, maxLevel);
                itemToEnchant.enchant(selectedEnchantment, enchantmentLevel);
            }
        }

        return itemToEnchant;
    }

    /**
     * @deprecated Use {@link #enchantRandomly(RandomSource, ItemStack, float, RegistryAccess)} instead.
     * This overload exists for backwards compatibility but does nothing without RegistryAccess.
     */
    @Deprecated
    public static ItemStack enchantRandomly(RandomSource random, ItemStack itemToEnchant, float chance) {
        // Cannot enchant without RegistryAccess in 1.21.1
        // Log warning if this method is actually called with a chance to enchant
        if (!itemToEnchant.isEmpty() && chance > 0) {
            IntegratedAPI.LOGGER.warn("enchantRandomly called without RegistryAccess - enchantment skipped. Update caller to use the new method signature.");
        }
        return itemToEnchant;
    }

    public static int getMaxTerrainLimit(ChunkGenerator chunkGenerator) {
        return chunkGenerator.getMinY() + chunkGenerator.getGenDepth();
    }

    public static BlockPos getHighestLand(ChunkGenerator chunkGenerator, RandomState randomState, BoundingBox boundingBox, LevelHeightAccessor heightLimitView, boolean canBeOnLiquid) {
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos().set(boundingBox.getCenter().getX(), getMaxTerrainLimit(chunkGenerator) - 40, boundingBox.getCenter().getZ());
        NoiseColumn blockView = chunkGenerator.getBaseColumn(mutable.getX(), mutable.getZ(), heightLimitView, randomState);

        while(true) {
            if (mutable.getY() <= chunkGenerator.getSeaLevel()) {
                return mutable;
            }

            BlockState currentBlockstate = blockView.getBlock(mutable.getY());
            if (currentBlockstate.liquid()) {
                if (blockView.getBlock(mutable.getY() + 3).isAir()) {
                    if (canBeOnLiquid) {
                        if (!currentBlockstate.isAir()) {
                            break;
                        }
                    } else if (currentBlockstate.liquid()) {
                        break;
                    }
                }

                mutable.move(Direction.DOWN);
            } else {
                mutable.move(Direction.DOWN);
            }
        }

        return mutable;
    }

    public static BlockPos getLowestLand(ChunkGenerator chunkGenerator, RandomState randomState, BoundingBox boundingBox, LevelHeightAccessor heightLimitView, boolean canBeOnLiquid) {
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos().set(boundingBox.getCenter().getX(), chunkGenerator.getSeaLevel() + 1, boundingBox.getCenter().getZ());
        NoiseColumn blockView = chunkGenerator.getBaseColumn(mutable.getX(), mutable.getZ(), heightLimitView, randomState);

        for(BlockState currentBlockstate = blockView.getBlock(mutable.getY()); mutable.getY() <= getMaxTerrainLimit(chunkGenerator) - 40; currentBlockstate = blockView.getBlock(mutable.getY())) {
            label23: {
                if (canBeOnLiquid) {
                    if (currentBlockstate.isAir()) {
                        break label23;
                    }
                } else if (!currentBlockstate.liquid()) {
                    break label23;
                }

                if (blockView.getBlock(mutable.getY() + 1).isAir() && blockView.getBlock(mutable.getY() + 5).isAir()) {
                    mutable.move(Direction.UP);
                    return mutable;
                }
            }

            mutable.move(Direction.UP);
        }

        return mutable.set(mutable.getX(), chunkGenerator.getSeaLevel(), mutable.getZ());
    }

    public static int getFirstLandYFromPos(LevelReader worldView, BlockPos pos) {
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        mutable.set(pos);
        ChunkAccess currentChunk = worldView.getChunk(mutable);

        for(BlockState currentState = currentChunk.getBlockState(mutable); mutable.getY() >= worldView.getMinBuildHeight() && isReplaceableByStructures(currentState); currentState = currentChunk.getBlockState(mutable)) {
            mutable.move(Direction.DOWN);
        }

        return mutable.getY();
    }

    private static boolean isReplaceableByStructures(BlockState blockState) {
        return blockState.isAir() || !blockState.getFluidState().isEmpty() || blockState.is(BlockTags.REPLACEABLE);
    }

    public static void centerAllPieces(BlockPos targetPos, List<? extends StructurePiece> pieces) {
        if (!pieces.isEmpty()) {
            Vec3i structureCenter = pieces.get(0).getBoundingBox().getCenter();
            int xOffset = targetPos.getX() - structureCenter.getX();
            int zOffset = targetPos.getZ() - structureCenter.getZ();

            for(StructurePiece structurePiece : pieces) {
                structurePiece.move(xOffset, 0, zOffset);
            }

        }
    }

    public static void movePieceProperly(StructurePiece piece, int x, int y, int z) {
        piece.move(x, y, z);
        if (piece instanceof PoolElementStructurePiece poolElementStructurePiece) {
            poolElementStructurePiece.getJunctions().forEach((junction) -> {
                JigsawJunctionAccessor accessor = (JigsawJunctionAccessor)(Object)junction;
                accessor.setSourceX(junction.getSourceX() + x);
                accessor.setSourceGroundY(junction.getSourceGroundY() + y);
                accessor.setSourceZ(junction.getSourceZ() + z);
            });
        }
    }

    public static boolean canJigsawsAttach(StructureTemplate.StructureBlockInfo jigsaw1, StructureTemplate.StructureBlockInfo jigsaw2) {
        FrontAndTop prop1 = jigsaw1.state().getValue(JigsawBlock.ORIENTATION);
        FrontAndTop prop2 = jigsaw2.state().getValue(JigsawBlock.ORIENTATION);
        String joint = jigsaw1.nbt() != null ? jigsaw1.nbt().getString("joint") : "";
        if (joint.isEmpty()) {
            joint = prop1.front().getAxis().isHorizontal() ? "aligned" : "rollable";
        }

        boolean isRollable = joint.equals("rollable");
        String target1 = jigsaw1.nbt() != null ? jigsaw1.nbt().getString("target") : "";
        String name2 = jigsaw2.nbt() != null ? jigsaw2.nbt().getString("name") : "";
        return prop1.front() == prop2.front().getOpposite() && (isRollable || prop1.top() == prop2.top()) && target1.equals(name2);
    }

    // PackEntry is package-private - uses reflection to access resources() method
    public static List<InputStream> getAllFileStreams(ResourceManager resourceManager, ResourceLocation fileID) throws IOException {
        List<InputStream> fileStreams = new ArrayList<>();
        if (resourceManager instanceof MultiPackResourceManager multiPackResourceManager) {
            Map<String, FallbackResourceManager> namespacedManagers = ((ReloadableResourceManagerImplAccessor)multiPackResourceManager).integratedapi_getNamespacedManagers();
            FallbackResourceManager namespaceResourceManager = namespacedManagers.get(fileID.getNamespace());
            if (namespaceResourceManager != null) {
                List<?> fallbacks = ((NamespaceResourceManagerAccessor)namespaceResourceManager).integratedapi_getFallbacks();
                for (Object packEntryObj : fallbacks) {
                    try {
                        // Use reflection since PackEntry is package-private
                        java.lang.reflect.Method resourcesMethod = packEntryObj.getClass().getDeclaredMethod("resources");
                        resourcesMethod.setAccessible(true);
                        PackResources packResources = (PackResources) resourcesMethod.invoke(packEntryObj);
                        IoSupplier<InputStream> ioSupplier = packResources.getResource(PackType.SERVER_DATA, fileID);
                        if (ioSupplier != null) {
                            fileStreams.add(ioSupplier.get());
                        }
                    } catch (ReflectiveOperationException e) {
                        IntegratedAPI.LOGGER.error("Failed to access PackEntry via reflection", e);
                    }
                }
            }
        }
        return fileStreams;
    }

    public static Map<ResourceLocation, List<JsonElement>> getAllDatapacksJSONElement(ResourceManager resourceManager, Gson gson, String dataType, int fileSuffixLength) {
        Map<ResourceLocation, List<JsonElement>> map = new HashMap<>();
        int dataTypeLength = dataType.length() + 1;

        for(Map.Entry<ResourceLocation, List<Resource>> resourceStackEntry : resourceManager.listResourceStacks(dataType, (fileString) -> fileString.toString().endsWith(".json")).entrySet()) {
            String identifierPath = resourceStackEntry.getKey().getPath();
            ResourceLocation fileID = ResourceLocation.fromNamespaceAndPath(resourceStackEntry.getKey().getNamespace(), identifierPath.substring(dataTypeLength, identifierPath.length() - fileSuffixLength));

            try {
                for(Resource resource : resourceStackEntry.getValue()) {
                    InputStream fileStream = resource.open();

                    try (Reader bufferedReader = new BufferedReader(new InputStreamReader(fileStream, StandardCharsets.UTF_8))) {
                        JsonElement countsJSONElement = GsonHelper.fromJson(gson, bufferedReader, JsonElement.class);
                        if (countsJSONElement != null) {
                            if (!map.containsKey(fileID)) {
                                map.put(fileID, new ArrayList<>());
                            }

                            map.get(fileID).add(countsJSONElement);
                        } else {
                            IntegratedAPI.LOGGER.error("(Integrated API {} MERGER) Couldn't load data file {} from {} as it's null or empty", dataType, fileID, resourceStackEntry);
                        }
                    }
                }
            } catch (IOException | JsonParseException | IllegalArgumentException exception) {
                IntegratedAPI.LOGGER.error("(Integrated API {} MERGER) Couldn't parse data file {} from {}", dataType, fileID, resourceStackEntry, exception);
            }
        }

        return map;
    }
}
