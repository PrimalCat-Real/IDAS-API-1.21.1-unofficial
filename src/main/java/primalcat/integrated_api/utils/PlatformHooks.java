package primalcat.integrated_api.utils;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.Contract;

public class PlatformHooks {

    @Contract(pure = true)
    public static boolean isModLoaded(String modid) {
        return ModList.get().isLoaded(modid);
    }

    @Contract(pure = true)
    public static boolean isDevEnvironment() {
        return !FMLEnvironment.production;
    }
}
