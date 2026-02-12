package primalcat.integrated_api.modinit;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import primalcat.integrated_api.IntegratedAPI;

public final class IATags {
    public static final TagKey<Structure> LARGER_LOCATE_SEARCH = TagKey.create(Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath(IntegratedAPI.MODID, "larger_locate_search"));
    public static final TagKey<Structure> NO_GEODES = TagKey.create(Registries.STRUCTURE,
            ResourceLocation.fromNamespaceAndPath(IntegratedAPI.MODID, "no_geodes"));

    public static void initTags() {
        // Called to force class loading
    }
}
