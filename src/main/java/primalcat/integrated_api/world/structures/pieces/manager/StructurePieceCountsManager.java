package primalcat.integrated_api.world.structures.pieces.manager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import primalcat.integrated_api.IntegratedAPI;

public class StructurePieceCountsManager extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().setLenient().disableHtmlEscaping().create();
    public static final StructurePieceCountsManager STRUCTURE_PIECE_COUNTS_MANAGER = new StructurePieceCountsManager();

    private Map<ResourceLocation, Map<ResourceLocation, RequiredPieceNeeds>> requirePiecesPerStructure = new HashMap<>();
    private Map<ResourceLocation, Map<ResourceLocation, Integer>> maximumPiecesPerStructure = new HashMap<>();

    public StructurePieceCountsManager() {
        super(GSON, "integrated_api/structure_piece_counts");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> resourceLocationJsonElementMap, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        Map<ResourceLocation, Map<ResourceLocation, RequiredPieceNeeds>> tempRequirePiecesPerStructure = new HashMap<>();
        Map<ResourceLocation, Map<ResourceLocation, Integer>> tempMaximumPiecesPerStructure = new HashMap<>();

        for (Map.Entry<ResourceLocation, JsonElement> entry : resourceLocationJsonElementMap.entrySet()) {
            ResourceLocation structureRL = entry.getKey();
            try {
                PieceCountsObj pieceCountsObj = PieceCountsObj.CODEC.parse(JsonOps.INSTANCE, entry.getValue())
                        .getOrThrow(msg -> {
                            IntegratedAPI.LOGGER.error(msg);
                            return new IllegalStateException(msg);
                        });

                Map<ResourceLocation, RequiredPieceNeeds> requiredPieces = new HashMap<>();
                Map<ResourceLocation, Integer> maximumPieces = new HashMap<>();

                if (pieceCountsObj.requiredPieces != null) {
                    for (RequiredPieceEntry requiredEntry : pieceCountsObj.requiredPieces) {
                        requiredPieces.put(requiredEntry.nbtPiece, new RequiredPieceNeeds(requiredEntry.requiredAmount, requiredEntry.minDistanceFromCenter));
                    }
                }

                if (pieceCountsObj.maximumPieces != null) {
                    for (MaximumPieceEntry maxEntry : pieceCountsObj.maximumPieces) {
                        maximumPieces.put(maxEntry.nbtPiece, maxEntry.maximumAmount);
                    }
                }

                tempRequirePiecesPerStructure.put(structureRL, requiredPieces);
                tempMaximumPiecesPerStructure.put(structureRL, maximumPieces);
            } catch (Exception e) {
                IntegratedAPI.LOGGER.error("Integrated API: Error parsing structure piece counts for {}: {}", structureRL, e.getMessage());
            }
        }

        this.requirePiecesPerStructure = tempRequirePiecesPerStructure;
        this.maximumPiecesPerStructure = tempMaximumPiecesPerStructure;
    }

    public Map<ResourceLocation, RequiredPieceNeeds> getRequirePieces(ResourceLocation structureRL) {
        return this.requirePiecesPerStructure.getOrDefault(structureRL, new HashMap<>());
    }

    public Map<ResourceLocation, Integer> getMaximumCountForPieces(ResourceLocation structureRL) {
        return this.maximumPiecesPerStructure.getOrDefault(structureRL, new HashMap<>());
    }

    public static class RequiredPieceNeeds {
        private final int requiredAmount;
        private final int minDistanceFromCenter;

        public RequiredPieceNeeds(int requiredAmount, int minDistanceFromCenter) {
            this.requiredAmount = requiredAmount;
            this.minDistanceFromCenter = minDistanceFromCenter;
        }

        public int getRequiredAmount() {
            return this.requiredAmount;
        }

        public int getMinDistanceFromCenter() {
            return this.minDistanceFromCenter;
        }
    }

    public record PieceCountsObj(List<RequiredPieceEntry> requiredPieces, List<MaximumPieceEntry> maximumPieces) {
        public static final Codec<PieceCountsObj> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
                RequiredPieceEntry.CODEC.listOf().optionalFieldOf("required_pieces", List.of()).forGetter(PieceCountsObj::requiredPieces),
                MaximumPieceEntry.CODEC.listOf().optionalFieldOf("maximum_pieces", List.of()).forGetter(PieceCountsObj::maximumPieces)
        ).apply(instance, PieceCountsObj::new));
    }

    public record RequiredPieceEntry(ResourceLocation nbtPiece, int requiredAmount, int minDistanceFromCenter) {
        public static final Codec<RequiredPieceEntry> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
                ResourceLocation.CODEC.fieldOf("nbt_piece").forGetter(RequiredPieceEntry::nbtPiece),
                Codec.INT.fieldOf("required_amount").forGetter(RequiredPieceEntry::requiredAmount),
                Codec.INT.optionalFieldOf("min_distance_from_center", 0).forGetter(RequiredPieceEntry::minDistanceFromCenter)
        ).apply(instance, RequiredPieceEntry::new));
    }

    public record MaximumPieceEntry(ResourceLocation nbtPiece, int maximumAmount) {
        public static final Codec<MaximumPieceEntry> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
                ResourceLocation.CODEC.fieldOf("nbt_piece").forGetter(MaximumPieceEntry::nbtPiece),
                Codec.INT.fieldOf("maximum_amount").forGetter(MaximumPieceEntry::maximumAmount)
        ).apply(instance, MaximumPieceEntry::new));
    }
}
