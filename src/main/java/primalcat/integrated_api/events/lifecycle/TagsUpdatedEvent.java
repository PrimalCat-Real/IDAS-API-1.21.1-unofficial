package primalcat.integrated_api.events.lifecycle;

import net.minecraft.core.RegistryAccess;
import primalcat.integrated_api.events.base.EventHandler;

public record TagsUpdatedEvent(RegistryAccess registryAccess, boolean fromPacket) {
    public static final EventHandler<TagsUpdatedEvent> EVENT = new EventHandler<>();
}
