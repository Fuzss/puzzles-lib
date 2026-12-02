package fuzs.puzzleslib.fabric.api.client.event.v1;

import fuzs.puzzleslib.common.api.client.event.v1.ClientInputEvents;
import fuzs.puzzleslib.common.api.client.event.v1.gui.ChatMessageReceivedCallback;
import fuzs.puzzleslib.common.api.event.v1.core.EventResult;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public final class FabricClientEvents {
    /**
     * Called before a mouse button is clicked or released without a screen being open.
     */
    public static final Event<ClientInputEvents.MouseClick> MOUSE_CLICK = EventFactory.createArrayBacked(
            ClientInputEvents.MouseClick.class,
            EventFactory.invokerUntil(ClientInputEvents.MouseClick.class,
                    EventResult.PASS,
                    EventFactory.ExceptionHandling.PROPAGATE));
    /**
     * Called before a mouse has scrolled without a screen being open.
     */
    public static final Event<ClientInputEvents.MouseScroll> MOUSE_SCROLL = EventFactory.createArrayBacked(
            ClientInputEvents.MouseScroll.class,
            EventFactory.invokerUntil(ClientInputEvents.MouseScroll.class,
                    EventResult.PASS,
                    EventFactory.ExceptionHandling.PROPAGATE));
    /**
     * Called before a key press, release or repeat action is handled.
     */
    public static final Event<ClientInputEvents.KeyPress> KEY_PRESS = EventFactory.createArrayBacked(ClientInputEvents.KeyPress.class,
            EventFactory.invokerUntil(ClientInputEvents.KeyPress.class,
                    EventResult.PASS,
                    EventFactory.ExceptionHandling.PROPAGATE));
    /**
     * Runs in {@link net.minecraft.client.multiplayer.chat.ChatListener} when a new chat message is about to be added
     * to the client chat. Allows for filtering out or adjusting received messages.
     */
    public static final Event<ChatMessageReceivedCallback> CHAT_MESSAGE_RECEIVED = EventFactory.createArrayBacked(
            ChatMessageReceivedCallback.class,
            EventFactory.invokerUntil(ChatMessageReceivedCallback.class,
                    EventResult.PASS,
                    EventFactory.ExceptionHandling.PROPAGATE));

    private FabricClientEvents() {
        // NO-OP
    }
}
