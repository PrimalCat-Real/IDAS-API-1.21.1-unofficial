package primalcat.integrated_api.mixins.resources;

import java.util.List;
import net.minecraft.server.packs.resources.FallbackResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({FallbackResourceManager.class})
public interface NamespaceResourceManagerAccessor {
    // PackEntry is package-private - returns raw list, use reflection to access methods
    @Accessor("fallbacks")
    List<?> integratedapi_getFallbacks();
}
