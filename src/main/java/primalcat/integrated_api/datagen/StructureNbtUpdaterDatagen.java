package primalcat.integrated_api.datagen;

import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import primalcat.integrated_api.IntegratedAPI;

@EventBusSubscriber(
        modid = IntegratedAPI.MODID,
        bus = EventBusSubscriber.Bus.MOD
)
public class StructureNbtUpdaterDatagen {
    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        ExistingFileHelper exHelper = event.getExistingFileHelper();
        DataGenerator gen = event.getGenerator();
        PackOutput output = gen.getPackOutput();
        if (event.includeServer()) {
            gen.addProvider(true, new StructureNbtUpdater("structures", IntegratedAPI.MODID, exHelper, output));
        }
    }
}
