package primalcat.integrated_api.misc.maptrades;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;
import net.minecraft.world.level.saveddata.maps.MapDecorationTypes;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
import primalcat.integrated_api.IntegratedAPI;

public final class StructureMapTradesEvents {
    private StructureMapTradesEvents() {
    }

    public static void addVillagerTrades(VillagerTradesEvent event) {
        ResourceLocation currentVillager = BuiltInRegistries.VILLAGER_PROFESSION.getKey(event.getType());
        if (currentVillager != null && StructureMapManager.STRUCTURE_MAP_MANAGER.VILLAGER_MAP_TRADES.containsKey(currentVillager.toString())) {
            for(VillagerMapObj mapTrade : StructureMapManager.STRUCTURE_MAP_MANAGER.VILLAGER_MAP_TRADES.get(currentVillager.toString())) {
                Holder<MapDecorationType> icon = getMapDecorationIcon(mapTrade.mapIcon);
                event.getTrades().get(mapTrade.tradeLevel).add(new StructureSpecificMaps.TreasureMapForEmeralds(mapTrade.emeraldsRequired, mapTrade.structure, mapTrade.mapName, icon, mapTrade.tradesAllowed, mapTrade.xpReward, mapTrade.spawnRegionSearchRadius));
            }
        }
    }

    public static void addWanderingTrades(WandererTradesEvent event) {
        for(Map.Entry<WanderingTraderMapObj.TRADE_TYPE, List<WanderingTraderMapObj>> tradeEntry : StructureMapManager.STRUCTURE_MAP_MANAGER.WANDERING_TRADER_MAP_TRADES.entrySet()) {
            for(WanderingTraderMapObj mapTrade : tradeEntry.getValue()) {
                Holder<MapDecorationType> icon = getMapDecorationIcon(mapTrade.mapIcon);
                if (tradeEntry.getKey() == WanderingTraderMapObj.TRADE_TYPE.RARE) {
                    event.getRareTrades().add(new StructureSpecificMaps.TreasureMapForEmeralds(mapTrade.emeraldsRequired, mapTrade.structure, mapTrade.mapName, icon, mapTrade.tradesAllowed, mapTrade.xpReward, mapTrade.spawnRegionSearchRadius));
                } else if (tradeEntry.getKey() == WanderingTraderMapObj.TRADE_TYPE.COMMON) {
                    event.getGenericTrades().add(new StructureSpecificMaps.TreasureMapForEmeralds(mapTrade.emeraldsRequired, mapTrade.structure, mapTrade.mapName, icon, mapTrade.tradesAllowed, mapTrade.xpReward, mapTrade.spawnRegionSearchRadius));
                }
            }
        }
    }

    private static Holder<MapDecorationType> getMapDecorationIcon(String iconName) {
        try {
            String normalized = iconName.toLowerCase(Locale.ROOT);
            return switch (normalized) {
                case "mansion" -> MapDecorationTypes.WOODLAND_MANSION;
                case "monument", "ocean_monument" -> MapDecorationTypes.OCEAN_MONUMENT;
                case "village" -> MapDecorationTypes.PLAINS_VILLAGE; // Default village type
                case "trial_chambers" -> MapDecorationTypes.TRIAL_CHAMBERS;
                case "target_x" -> MapDecorationTypes.TARGET_X;
                case "red_x" -> MapDecorationTypes.RED_X;
                case "banner_white" -> MapDecorationTypes.WHITE_BANNER;
                default -> MapDecorationTypes.RED_MARKER;
            };
        } catch (Exception e) {
            IntegratedAPI.LOGGER.error("Failed to parse map icon: {}", iconName, e);
            return MapDecorationTypes.RED_MARKER;
        }
    }
}
