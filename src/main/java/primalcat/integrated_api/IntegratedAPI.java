package primalcat.integrated_api;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
import org.slf4j.Logger;
import primalcat.integrated_api.misc.maptrades.StructureMapManager;
import primalcat.integrated_api.misc.maptrades.StructureMapTradesEvents;
import primalcat.integrated_api.misc.mobspawners.MobSpawnerManager;
import primalcat.integrated_api.misc.structurepiececounter.StructurePieceCountsManager;
import primalcat.integrated_api.modinit.*;
import primalcat.integrated_api.utils.AsyncLocator;

@Mod(IntegratedAPI.MODID)
public class IntegratedAPI {
    public static final String MODID = "integrated_api";
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final int NEW_STRUCTURE_SIZE = 512;

    public IntegratedAPI(IEventBus modEventBus, ModContainer modContainer) {
        // Register all deferred registers
        IAProcessors.register(modEventBus);
        IAPredicates.register(modEventBus);
        IAPlacements.register(modEventBus);
        IAStructures.register(modEventBus);
        IAStructurePieces.register(modEventBus);
        IAStructurePlacementType.register(modEventBus);
        IAConditionsRegistry.register(modEventBus);
        IABiomeModifiers.register(modEventBus);

        // Register custom registry
        modEventBus.addListener(IAConditionsRegistry::registerRegistry);

        modEventBus.addListener(this::commonSetup);

        NeoForge.EVENT_BUS.register(this);

        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);

        // Initialize tags
        IATags.initTags();
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("Integrated API common setup");
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("Integrated API: Server starting");
        AsyncLocator.handleServerAboutToStartEvent();
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        LOGGER.info("Integrated API: Server stopping");
        AsyncLocator.handleServerStoppingEvent();
    }

    @SubscribeEvent
    public void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(MobSpawnerManager.MOB_SPAWNER_MANAGER);
        event.addListener(StructureMapManager.STRUCTURE_MAP_MANAGER);
        event.addListener(StructurePieceCountsManager.STRUCTURE_PIECE_COUNTS_MANAGER);
        // Also register the manager package version used by PieceLimitedJigsawManager
        event.addListener(primalcat.integrated_api.world.structures.pieces.manager.StructurePieceCountsManager.STRUCTURE_PIECE_COUNTS_MANAGER);
    }

    @SubscribeEvent
    public void onAddVillagerTrades(VillagerTradesEvent event) {
        StructureMapTradesEvents.addVillagerTrades(event);
    }

    @SubscribeEvent
    public void onWanderingTrades(WandererTradesEvent event) {
        StructureMapTradesEvents.addWanderingTrades(event);
    }

    @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static class ClientModEvents {

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            LOGGER.info("Integrated API: Client setup");
            LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());
        }
    }
}
