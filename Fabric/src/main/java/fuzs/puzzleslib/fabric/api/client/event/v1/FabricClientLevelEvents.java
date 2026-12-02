package fuzs.puzzleslib.fabric.api.client.event.v1;

import fuzs.puzzleslib.common.api.client.event.v1.level.ClientLevelEvents;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public final class FabricClientLevelEvents {
    /**
     * Fires before a client level is loaded.
     */
    public static final Event<ClientLevelEvents.Load> LOAD_LEVEL = EventFactory.create(ClientLevelEvents.Load.class);
    /**
     * Fires before a client level is unloaded.
     */
    public static final Event<ClientLevelEvents.Unload> UNLOAD_LEVEL = EventFactory.create(ClientLevelEvents.Unload.class);

    private FabricClientLevelEvents() {
        // NO-OP
    }
}
