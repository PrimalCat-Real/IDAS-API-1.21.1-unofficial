package primalcat.integrated_api.misc.mobspawners;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.random.WeightedEntry;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.world.entity.EntityType;
import primalcat.integrated_api.IntegratedAPI;

public class MobSpawnerManager extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().setLenient().disableHtmlEscaping().create();
    public static final MobSpawnerManager MOB_SPAWNER_MANAGER = new MobSpawnerManager();

    private Map<ResourceLocation, List<WeightedEntry.Wrapper<EntityType<?>>>> spawnerMobs = new HashMap<>();

    public MobSpawnerManager() {
        super(GSON, "integrated_api/spawner_mobs");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> resourceLocationJsonElementMap, ResourceManager resourceManager, ProfilerFiller profilerFiller) {
        Map<ResourceLocation, List<WeightedEntry.Wrapper<EntityType<?>>>> tempSpawnerMobs = new HashMap<>();

        for (Map.Entry<ResourceLocation, JsonElement> entry : resourceLocationJsonElementMap.entrySet()) {
            ResourceLocation spawnerRL = entry.getKey();
            try {
                SpawnerMobsObj spawnerMobsObj = SpawnerMobsObj.CODEC.parse(JsonOps.INSTANCE, entry.getValue())
                        .getOrThrow(msg -> {
                            IntegratedAPI.LOGGER.error(msg);
                            return new IllegalStateException(msg);
                        });

                List<WeightedEntry.Wrapper<EntityType<?>>> weightedMobs = spawnerMobsObj.mobs.stream()
                        .<WeightedEntry.Wrapper<EntityType<?>>>map(mobEntry -> {
                            EntityType<?> entityType = BuiltInRegistries.ENTITY_TYPE.get(mobEntry.entity);
                            return WeightedEntry.wrap(entityType, mobEntry.weight);
                        })
                        .toList();

                tempSpawnerMobs.put(spawnerRL, weightedMobs);
            } catch (Exception e) {
                IntegratedAPI.LOGGER.error("Integrated API: Error parsing spawner mobs for {}: {}", spawnerRL, e.getMessage());
            }
        }

        this.spawnerMobs = tempSpawnerMobs;
    }

    public EntityType<?> getSpawnerMob(ResourceLocation spawnerRL, RandomSource random) {
        List<WeightedEntry.Wrapper<EntityType<?>>> mobs = this.spawnerMobs.get(spawnerRL);
        if (mobs == null || mobs.isEmpty()) {
            return null;
        }
        return WeightedRandom.getRandomItem(random, mobs)
                .map(WeightedEntry.Wrapper::data)
                .orElse(null);
    }

    public record SpawnerMobsObj(List<MobEntry> mobs) {
        public static final Codec<SpawnerMobsObj> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
                MobEntry.CODEC.listOf().fieldOf("mobs").forGetter(SpawnerMobsObj::mobs)
        ).apply(instance, SpawnerMobsObj::new));
    }

    public record MobEntry(ResourceLocation entity, int weight) {
        public static final Codec<MobEntry> CODEC = RecordCodecBuilder.create((instance) -> instance.group(
                ResourceLocation.CODEC.fieldOf("entity").forGetter(MobEntry::entity),
                Codec.INT.optionalFieldOf("weight", 1).forGetter(MobEntry::weight)
        ).apply(instance, MobEntry::new));
    }
}
