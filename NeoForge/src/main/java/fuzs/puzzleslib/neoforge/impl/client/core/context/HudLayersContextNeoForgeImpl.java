package fuzs.puzzleslib.neoforge.impl.client.core.context;

import com.google.common.collect.ImmutableMap;
import fuzs.puzzleslib.common.api.client.core.v1.context.HudLayersContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.components.Updatable;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.GuiLayer;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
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
            .put(CAMERA_OVERLAYS, VanillaGuiLayers.CAMERA_OVERLAYS)
            .put(CROSSHAIR, VanillaGuiLayers.CROSSHAIR)
            .put(HOTBAR, VanillaGuiLayers.HOTBAR)
            .put(INFO_BAR, VanillaGuiLayers.CONTEXTUAL_INFO_BAR_BACKGROUND)
            .put(PLAYER_HEALTH, VanillaGuiLayers.PLAYER_HEALTH)
            .put(ARMOR_LEVEL, VanillaGuiLayers.ARMOR_LEVEL)
            .put(FOOD_LEVEL, VanillaGuiLayers.FOOD_LEVEL)
            .put(VEHICLE_HEALTH, VanillaGuiLayers.VEHICLE_HEALTH)
            .put(AIR_LEVEL, VanillaGuiLayers.AIR_LEVEL)
            .put(HELD_ITEM_TOOLTIP, VanillaGuiLayers.SELECTED_ITEM_NAME)
            .put(EXPERIENCE_LEVEL, VanillaGuiLayers.EXPERIENCE_LEVEL)
            .put(SPECTATOR_TOOLTIP, VanillaGuiLayers.SPECTATOR_TOOLTIP)
            .put(STATUS_EFFECTS, VanillaGuiLayers.EFFECTS)
            .put(BOSS_BAR, VanillaGuiLayers.BOSS_OVERLAY)
            .put(SLEEP_OVERLAY, VanillaGuiLayers.SLEEP_OVERLAY)
            .put(DEMO_TIMER, VanillaGuiLayers.DEMO_OVERLAY)
            .put(SCOREBOARD, VanillaGuiLayers.SCOREBOARD_SIDEBAR)
            .put(OVERLAY_MESSAGE, VanillaGuiLayers.OVERLAY_MESSAGE)
            .put(TITLE, VanillaGuiLayers.TITLE)
            .put(CHAT, VanillaGuiLayers.CHAT)
            .put(PLAYER_LIST, VanillaGuiLayers.TAB_LIST)
            .put(SUBTITLES, VanillaGuiLayers.SUBTITLE_OVERLAY)
            .build();
    private final RegisterGuiLayersEvent event;
    private final Map<Identifier, Consumer<RenderGuiEvent.Pre>> updatableLayers = new LinkedHashMap<>();
    private final Map<Identifier, Consumer<RenderGuiLayerEvent.Post>> heightProviders = new LinkedHashMap<>();

    public HudLayersContextNeoForgeImpl(RegisterGuiLayersEvent event) {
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
            boolean isSleepOverlay = vanillaLayerId.equals(VanillaGuiLayers.SLEEP_OVERLAY);
            this.event.wrapLayer(vanillaLayerId, (GuiLayer layer) -> {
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
            NeoForge.EVENT_BUS.addListener((RenderGuiEvent.Pre event) -> {
                this.updatableLayers.values().forEach((Consumer<RenderGuiEvent.Pre> consumer) -> {
                    consumer.accept(event);
                });
            });
        }

        this.updatableLayers.put(layerId, (RenderGuiEvent.Pre event) -> {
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
            NeoForge.EVENT_BUS.addListener((RenderGuiLayerEvent.Post event) -> {
                this.heightProviders.values().forEach((Consumer<RenderGuiLayerEvent.Post> consumer) -> {
                    consumer.accept(event);
                });
            });
        }

        this.heightProviders.put(layerId, (RenderGuiLayerEvent.Post event) -> {
            if (event.getName().equals(layerId)) {
                Hud hud = Minecraft.getInstance().gui.hud;
                if (hud.getCameraPlayer() != null) {
                    heightConsumer.accept(hud, heightProvider.applyAsInt(hud.getCameraPlayer()));
                }
            }
        });
    }
}
