package fuzs.puzzleslib.fabric.api.event.v1;

import fuzs.puzzleslib.common.api.event.v1.LoadCompleteCallback;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public final class FabricLifecycleEvents {
    /**
     * Fires when mod loading is complete.
     */
    public static final Event<LoadCompleteCallback> LOAD_COMPLETE = EventFactory.create(LoadCompleteCallback.class);

    private FabricLifecycleEvents() {
        // NO-OP
    }
}
