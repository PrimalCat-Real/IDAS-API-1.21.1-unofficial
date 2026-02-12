package primalcat.integrated_api.events.lifecycle;

import net.minecraft.server.MinecraftServer;
import primalcat.integrated_api.events.base.EventHandler;

public record ServerGoingToStartEvent(MinecraftServer server) {
    public static final EventHandler<ServerGoingToStartEvent> EVENT = new EventHandler<>();

    public MinecraftServer getServer() {
        return this.server;
    }
}
