package fuzs.puzzleslib.fabric.api.client.event.v1;

import fuzs.puzzleslib.common.api.client.event.v1.entity.ClientEntityEvents;
import fuzs.puzzleslib.common.api.event.v1.core.EventResult;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public final class FabricClientEntityEvents {
    /**
     * Fired when an entity is added to the level on the client.
     * <p>
     * We do not use {@link net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents#ENTITY_LOAD} as it does
     * not allow for preventing the entity from being added.
     */
    public static final Event<ClientEntityEvents.Load> ENTITY_LOAD = EventFactory.createArrayBacked(ClientEntityEvents.Load.class,
            EventFactory.invokerUntil(ClientEntityEvents.Load.class,
                    EventResult.PASS,
                    EventFactory.ExceptionHandling.PROPAGATE));

    private FabricClientEntityEvents() {
        // NO-OP
    }
}
