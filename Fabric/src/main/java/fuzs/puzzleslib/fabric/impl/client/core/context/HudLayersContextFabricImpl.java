package fuzs.puzzleslib.fabric.impl.client.core.context;

import com.google.common.collect.ImmutableMap;
import fuzs.puzzleslib.common.api.client.core.v2.context.HudLayersContext;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudStatusBarHeightRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

import java.util.Map;
import java.util.Objects;
import java.util.function.ToIntFunction;
import java.util.function.UnaryOperator;

public final class HudLayersContextFabricImpl implements HudLayersContext {
    private static final Map<Identifier, Identifier> VANILLA_GUI_LAYERS = ImmutableMap.<Identifier, Identifier>builder()
            .put(CAMERA_OVERLAYS, VanillaHudElements.MISC_OVERLAYS)
            .put(CROSSHAIR, VanillaHudElements.CROSSHAIR)
            .put(HOTBAR, VanillaHudElements.HOTBAR)
            .put(INFO_BAR, VanillaHudElements.INFO_BAR)
            .put(PLAYER_HEALTH, VanillaHudElements.HEALTH_BAR)
            .put(ARMOR_LEVEL, VanillaHudElements.ARMOR_BAR)
            .put(FOOD_LEVEL, VanillaHudElements.FOOD_BAR)
            .put(VEHICLE_HEALTH, VanillaHudElements.MOUNT_HEALTH)
            .put(AIR_LEVEL, VanillaHudElements.AIR_BAR)
            .put(HELD_ITEM_TOOLTIP, VanillaHudElements.HELD_ITEM_TOOLTIP)
            .put(EXPERIENCE_LEVEL, VanillaHudElements.EXPERIENCE_LEVEL)
            .put(SPECTATOR_TOOLTIP, VanillaHudElements.SPECTATOR_TOOLTIP)
            .put(STATUS_EFFECTS, VanillaHudElements.MOB_EFFECTS)
            .put(BOSS_BAR, VanillaHudElements.BOSS_BAR)
            .put(SLEEP_OVERLAY, VanillaHudElements.SLEEP)
            .put(DEMO_TIMER, VanillaHudElements.DEMO_TIMER)
            .put(SCOREBOARD, VanillaHudElements.SCOREBOARD)
            .put(OVERLAY_MESSAGE, VanillaHudElements.OVERLAY_MESSAGE)
            .put(TITLE, VanillaHudElements.TITLE_AND_SUBTITLE)
            .put(CHAT, VanillaHudElements.CHAT)
            .put(PLAYER_LIST, VanillaHudElements.PLAYER_LIST)
            .put(SUBTITLES, VanillaHudElements.SUBTITLES)
            .build();

    public static Identifier getVanillaLayerId(Identifier layerId) {
        return VANILLA_GUI_LAYERS.getOrDefault(layerId, layerId);
    }

    private static HudElement toHudElement(HudLayersContext.Layer layer) {
        return new HudElement() {
            @Override
            public void extractRenderState(GuiGraphicsExtractor graphics) {
                layer.extractRenderState(graphics);
            }

            @Override
            public void update(DeltaTracker deltaTracker) {
                layer.update(deltaTracker);
            }
        };
    }

    @Override
    public void registerHudLayer(Identifier layerId, HudLayersContext.Layer layer) {
        Objects.requireNonNull(layerId, "layer id is null");
        Objects.requireNonNull(layer, "layer is null");
        HudElementRegistry.addLast(layerId, toHudElement(layer));
    }

    @Override
    public void registerHudLayer(Identifier layerId, Identifier otherLayerId, HudLayersContext.Layer layer) {
        Objects.requireNonNull(layerId, "layer id is null");
        Objects.requireNonNull(otherLayerId, "other layer id is null");
        Objects.requireNonNull(layer, "layer is null");
        // only check for vanilla layers, it simplifies the implementation and is all we need
        if (VANILLA_GUI_LAYERS.containsKey(layerId)) {
            HudElementRegistry.attachElementAfter(VANILLA_GUI_LAYERS.get(layerId), otherLayerId, toHudElement(layer));
        } else if (VANILLA_GUI_LAYERS.containsKey(otherLayerId)) {
            HudElementRegistry.attachElementBefore(VANILLA_GUI_LAYERS.get(otherLayerId), layerId, toHudElement(layer));
        } else {
            throw new IllegalArgumentException("Unknown layers: " + layerId + ", " + otherLayerId);
        }
    }

    @Override
    public void replaceHudLayer(Identifier layerId, UnaryOperator<HudLayersContext.Layer> factory) {
        Objects.requireNonNull(layerId, "layer id is null");
        Objects.requireNonNull(factory, "layer factory is null");
        // only check for vanilla layers, it simplifies the implementation and is all we need
        if (VANILLA_GUI_LAYERS.containsKey(layerId)) {
            HudElementRegistry.replaceElement(VANILLA_GUI_LAYERS.get(layerId), (HudElement hudElement) -> {
                return toHudElement(factory.apply(hudElement::extractRenderState));
            });
        } else {
            throw new IllegalArgumentException("Unknown layer: " + layerId);
        }
    }

    @Override
    public void addLeftHeightProvider(Identifier layerId, ToIntFunction<Player> heightProvider) {
        Objects.requireNonNull(layerId, "layer id is null");
        Objects.requireNonNull(heightProvider, "height provider is null");
        Identifier vanillaLayerId = getVanillaLayerId(layerId);
        HudStatusBarHeightRegistry.addLeft(vanillaLayerId, heightProvider::applyAsInt);
    }

    @Override
    public void addRightHeightProvider(Identifier layerId, ToIntFunction<Player> heightProvider) {
        Objects.requireNonNull(layerId, "layer id is null");
        Objects.requireNonNull(heightProvider, "height provider is null");
        Identifier vanillaLayerId = getVanillaLayerId(layerId);
        HudStatusBarHeightRegistry.addRight(vanillaLayerId, heightProvider::applyAsInt);
    }
}
