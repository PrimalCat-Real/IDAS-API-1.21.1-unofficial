package primalcat.integrated_api.misc.maptrades;

import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import org.jetbrains.annotations.Nullable;

public class StructureSpecificMaps {
    public static class TreasureMapForEmeralds implements VillagerTrades.ItemListing {
        private final int emeraldCost;
        private final ResourceKey<Structure> destination;
        private final TagKey<Structure> destinationTag;
        private final String displayName;
        private final Holder<MapDecorationType> destinationType;
        private final int maxUses;
        private final int villagerXp;
        private final int spawnRegionSearchRadius;

        public TreasureMapForEmeralds(int emeraldCost, String csf, String displayName, Holder<MapDecorationType> mapIcon, int maxUse, int xp, int spawnRegionSearchRadius) {
            this.emeraldCost = emeraldCost;
            if (csf.startsWith("#")) {
                this.destination = null;
                this.destinationTag = TagKey.create(Registries.STRUCTURE, ResourceLocation.parse(csf.replaceFirst("#", "")));
            } else {
                this.destination = ResourceKey.create(Registries.STRUCTURE, ResourceLocation.parse(csf));
                this.destinationTag = null;
            }

            this.displayName = displayName;
            this.destinationType = mapIcon;
            this.maxUses = maxUse;
            this.villagerXp = xp;
            this.spawnRegionSearchRadius = spawnRegionSearchRadius;
        }

        @Override
        public @Nullable MerchantOffer getOffer(Entity entity, RandomSource random) {
            Level level = entity.level();
            if (level instanceof ServerLevel serverlevel) {
                return this.getOffer(serverlevel, entity);
            } else {
                return null;
            }
        }

        private HolderSet<Structure> getHolderSet(ServerLevel level) {
            Registry<Structure> registry = level.registryAccess().registryOrThrow(Registries.STRUCTURE);
            return HolderSet.direct(registry.getHolderOrThrow(this.destination));
        }

        private boolean mapValid(ServerLevel level) {
            HolderSet<Structure> holderSet;
            if (this.destinationTag == null) {
                holderSet = this.getHolderSet(level);
            } else {
                Optional<HolderSet.Named<Structure>> optionalHolders = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getTag(this.destinationTag);
                if (optionalHolders.isEmpty()) {
                    return false;
                }

                holderSet = optionalHolders.get();
            }

            boolean isValidSpawning = true;

            for(Holder<Structure> structureHolder : holderSet) {
                // Check if structure has valid placements
                if (level.getChunkSource().getGeneratorState().getPlacementsForStructure(structureHolder).isEmpty()) {
                    isValidSpawning = false;
                    break;
                }

                // Check if biome source contains biomes where structure can spawn
                if (level.getChunkSource().getGenerator().getBiomeSource().possibleBiomes().stream()
                        .noneMatch(biomeHolder -> structureHolder.value().biomes().contains(biomeHolder))) {
                    isValidSpawning = false;
                    break;
                }
            }

            return isValidSpawning;
        }

        private MerchantOffer getOffer(ServerLevel level, Entity entity) {
            if (!this.mapValid(level)) {
                return null;
            } else if (this.destinationTag == null) {
                HolderSet<Structure> holderSet = this.getHolderSet(level);
                return MerchantMapUpdating.updateMapAsync(entity, this.emeraldCost, this.displayName, this.destinationType, this.maxUses, this.villagerXp, holderSet, this.spawnRegionSearchRadius);
            } else {
                return MerchantMapUpdating.updateMapAsync(entity, this.emeraldCost, this.displayName, this.destinationType, this.maxUses, this.villagerXp, this.destinationTag, this.spawnRegionSearchRadius);
            }
        }
    }
}
