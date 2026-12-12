package fuzs.puzzleslib.neoforge.impl.client.core.context;

import com.google.common.collect.ImmutableMap;
import fuzs.puzzleslib.common.api.client.core.v2.context.HudLayersContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.Updatable;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.event.RenderHudEvent;
import net.neoforged.neoforge.client.event.RenderHudLayerEvent;
import net.neoforged.neoforge.client.gui.HudLayer;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;
import net.neoforged.neoforge.common.NeoForge;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;
import java.util.function.UnaryOperator;

public final class HudLayersContextNeoForgeImpl implements HudLayersContext {
    private static final Map<Identifier, Identifier> VANILLA_GUI_LAYERS = ImmutableMap.<Identifier, Identifier>builder()
            .put(CAMERA_OVERLAYS, VanillaHudLayers.CAMERA_OVERLAYS)
            .put(CROSSHAIR, VanillaHudLayers.CROSSHAIR)
            .put(HOTBAR, VanillaHudLayers.HOTBAR)
            .put(INFO_BAR, VanillaHudLayers.CONTEXTUAL_INFO_BAR_BACKGROUND)
            .put(PLAYER_HEALTH, VanillaHudLayers.PLAYER_HEALTH)
            .put(ARMOR_LEVEL, VanillaHudLayers.ARMOR_LEVEL)
            .put(FOOD_LEVEL, VanillaHudLayers.FOOD_LEVEL)
            .put(VEHICLE_HEALTH, VanillaHudLayers.VEHICLE_HEALTH)
            .put(AIR_LEVEL, VanillaHudLayers.AIR_LEVEL)
            .put(HELD_ITEM_TOOLTIP, VanillaHudLayers.SELECTED_ITEM_NAME)
            .put(EXPERIENCE_LEVEL, VanillaHudLayers.EXPERIENCE_LEVEL)
            .put(SPECTATOR_TOOLTIP, VanillaHudLayers.SPECTATOR_TOOLTIP)
            .put(STATUS_EFFECTS, VanillaHudLayers.EFFECTS)
            .put(BOSS_BAR, VanillaHudLayers.BOSS_OVERLAY)
            .put(SLEEP_OVERLAY, VanillaHudLayers.SLEEP_OVERLAY)
            .put(DEMO_TIMER, VanillaHudLayers.DEMO_OVERLAY)
            .put(SCOREBOARD, VanillaHudLayers.SCOREBOARD_SIDEBAR)
            .put(OVERLAY_MESSAGE, VanillaHudLayers.OVERLAY_MESSAGE)
            .put(TITLE, VanillaHudLayers.TITLE)
            .put(CHAT, VanillaHudLayers.CHAT)
            .put(PLAYER_LIST, VanillaHudLayers.TAB_LIST)
            .put(SUBTITLES, VanillaHudLayers.SUBTITLE_OVERLAY)
            .build();
    private final RegisterHudLayersEvent event;
    private final Map<Identifier, Consumer<RenderHudEvent.Pre>> updatableLayers = new LinkedHashMap<>();
    private final Map<Identifier, Consumer<RenderHudLayerEvent.Post>> heightProviders = new LinkedHashMap<>();

    public HudLayersContextNeoForgeImpl(RegisterHudLayersEvent event) {
        this.event = event;
    }

    @Override
    public void registerHudLayer(Identifier layerId, HudLayersContext.Layer layer) {
        Objects.requireNonNull(layerId, "layer id is null");
        Objects.requireNonNull(layer, "layer is null");
        this.event.registerAboveAll(layerId, layer::extractRenderState);
        this.submitUpdatableLayer(layerId, layer);
    }

    @Override
    public void registerHudLayer(Identifier layerId, Identifier otherLayerId, HudLayersContext.Layer layer) {
        Objects.requireNonNull(layerId, "layer id is null");
        Objects.requireNonNull(otherLayerId, "other layer id is null");
        Objects.requireNonNull(layer, "layer is null");
        // only check for vanilla layers, it simplifies the implementation and is all we need
        if (VANILLA_GUI_LAYERS.containsKey(layerId)) {
            this.event.registerAbove(VANILLA_GUI_LAYERS.get(layerId), otherLayerId, layer::extractRenderState);
            this.submitUpdatableLayer(otherLayerId, layer);
        } else if (VANILLA_GUI_LAYERS.containsKey(otherLayerId)) {
            this.event.registerBelow(VANILLA_GUI_LAYERS.get(otherLayerId), layerId, layer::extractRenderState);
            this.submitUpdatableLayer(layerId, layer);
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
            Identifier vanillaLayerId = VANILLA_GUI_LAYERS.get(layerId);
            boolean isSleepOverlay = vanillaLayerId.equals(VanillaHudLayers.SLEEP_OVERLAY);
            this.event.wrapLayer(vanillaLayerId, (HudLayer layer) -> {
                HudLayersContext.Layer replacedLayer = factory.apply(layer::render);
                this.submitUpdatableLayer(vanillaLayerId, replacedLayer);
                return (GuiGraphicsExtractor graphics) -> {
                    // render condition is not inherited from the parent, add it back manually,
                    // since all are known for vanilla layers
                    if (isSleepOverlay || !Minecraft.getInstance().gui.hud.isHidden()) {
                        replacedLayer.extractRenderState(graphics);
                    }
                };
            });
        } else {
            throw new IllegalArgumentException("Unknown layer: " + layerId);
        }
    }

    private void submitUpdatableLayer(Identifier layerId, Updatable layer) {
        if (this.updatableLayers.isEmpty()) {
            NeoForge.EVENT_BUS.addListener((RenderHudEvent.Pre event) -> {
                this.updatableLayers.values().forEach((Consumer<RenderHudEvent.Pre> consumer) -> {
                    consumer.accept(event);
                });
            });
        }

        this.updatableLayers.put(layerId, (RenderHudEvent.Pre event) -> {
            layer.update(event.getGuiGraphics().deltaTracker());
        });
    }

    @Override
    public void addLeftHeightProvider(Identifier layerId, ToIntFunction<Player> heightProvider) {
        this.submitHeightProvider(layerId, heightProvider, (Hud hud, Integer height) -> {
            hud.leftHeight += height;
        });
    }

    @Override
    public void addRightHeightProvider(Identifier layerId, ToIntFunction<Player> heightProvider) {
        this.submitHeightProvider(layerId, heightProvider, (Hud hud, Integer height) -> {
            hud.rightHeight += height;
        });
    }

    private void submitHeightProvider(Identifier layerId, ToIntFunction<Player> heightProvider, BiConsumer<Hud, Integer> heightConsumer) {
        Objects.requireNonNull(layerId, "layer id is null");
        Objects.requireNonNull(heightProvider, "height provider is null");
        if (this.heightProviders.isEmpty()) {
            NeoForge.EVENT_BUS.addListener((RenderHudLayerEvent.Post event) -> {
                this.heightProviders.values().forEach((Consumer<RenderHudLayerEvent.Post> consumer) -> {
                    consumer.accept(event);
                });
            });
        }

        this.heightProviders.put(layerId, (RenderHudLayerEvent.Post event) -> {
            if (event.getName().equals(layerId)) {
                Hud hud = Minecraft.getInstance().gui.hud;
                if (hud.getCameraPlayer() != null) {
                    heightConsumer.accept(hud, heightProvider.applyAsInt(hud.getCameraPlayer()));
                }
            }
        });
    }
}
