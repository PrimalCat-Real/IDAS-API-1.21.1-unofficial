package primalcat.integrated_api.events.lifecycle;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import primalcat.integrated_api.events.base.EventHandler;

import java.util.function.BiConsumer;

public record RegisterReloadListenerEvent(BiConsumer<ResourceLocation, PreparableReloadListener> registrar) {
    public static final EventHandler<RegisterReloadListenerEvent> EVENT = new EventHandler<>();

    public void register(ResourceLocation id, PreparableReloadListener listener) {
        this.registrar.accept(id, listener);
    }
}
