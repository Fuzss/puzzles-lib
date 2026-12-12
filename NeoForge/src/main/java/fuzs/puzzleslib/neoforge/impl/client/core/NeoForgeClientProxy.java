package fuzs.puzzleslib.neoforge.impl.client.core;

import com.mojang.blaze3d.platform.InputConstants;
import fuzs.puzzleslib.common.api.client.core.v1.ClientModConstructor;
import fuzs.puzzleslib.common.api.client.init.v2.registry.BuiltInClientRegistryFactory;
import fuzs.puzzleslib.common.api.client.key.v1.KeyMappingHelper;
import fuzs.puzzleslib.common.api.client.renderer.v2.model.MutableBakedQuad;
import fuzs.puzzleslib.common.api.core.v1.context.PayloadTypesContext;
import fuzs.puzzleslib.common.impl.client.core.proxy.ClientProxyImpl;
import fuzs.puzzleslib.common.impl.core.context.ModConstructorImpl;
import fuzs.puzzleslib.common.impl.init.RegistryManagerImpl;
import fuzs.puzzleslib.neoforge.api.core.v1.NeoForgeModContainerHelper;
import fuzs.puzzleslib.neoforge.api.data.v3.core.DataProviderBuilder;
import fuzs.puzzleslib.neoforge.impl.client.config.NeoForgeConfigurationScreen;
import fuzs.puzzleslib.neoforge.impl.client.data.ConfigLanguageProvider;
import fuzs.puzzleslib.neoforge.impl.client.event.NeoForgeClientEventInvokers;
import fuzs.puzzleslib.neoforge.impl.client.init.NeoForgeClientBuiltInRegistryFactory;
import fuzs.puzzleslib.neoforge.impl.client.init.NeoForgeClientRegistryManager;
import fuzs.puzzleslib.neoforge.impl.client.key.NeoForgeKeyMappingHelper;
import fuzs.puzzleslib.neoforge.impl.client.renderer.NeoForgeMutableBakedQuad;
import fuzs.puzzleslib.neoforge.impl.core.NeoForgeCommonProxy;
import fuzs.puzzleslib.neoforge.impl.core.context.PayloadTypesContextNeoForgeImpl;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.resources.Identifier;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.extensions.IRenderStateExtension;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class NeoForgeClientProxy extends NeoForgeCommonProxy implements ClientProxyImpl {

    @Override
    public void registerAllLoadingHandlers() {
        super.registerAllLoadingHandlers();
        NeoForgeClientEventInvokers.registerLoadingHandlers();
    }

    @Override
    public void registerAllEventHandlers() {
        super.registerAllEventHandlers();
        NeoForgeClientEventInvokers.registerEventHandlers();
    }

    @Override
    public PayloadTypesContext createPayloadTypesContext(String modId, RegisterPayloadHandlersEvent event) {
        return new PayloadTypesContextNeoForgeImpl.ClientImpl(modId, event);
    }

    @Override
    public RegistryManagerImpl getRegistryManager(String modId) {
        return new NeoForgeClientRegistryManager(modId);
    }

    @Override
    public ModConstructorImpl<ClientModConstructor> getClientModConstructorImpl() {
        return new NeoForgeClientModConstructor();
    }

    @Override
    public BuiltInClientRegistryFactory getClientRegistryFactory() {
        return new NeoForgeClientBuiltInRegistryFactory();
    }

    @Override
    public KeyMappingHelper getKeyMappingActivationHelper() {
        return new NeoForgeKeyMappingHelper();
    }

    @Override
    public <T> @Nullable T getRenderStateData(Object state, ContextKey<T> key) {
        return ((IRenderStateExtension) state).getRenderData(key);
    }

    @Override
    public <T> void setRenderStateData(Object state, ContextKey<T> key, @Nullable T value) {
        ((IRenderStateExtension) state).setRenderData(key, value);
    }

    @Override
    public boolean isKeyActiveAndMatches(KeyMapping keyMapping, KeyEvent keyEvent) {
        return keyMapping.isActiveAndMatches(InputConstants.getKey(keyEvent));
    }

    @Override
    public ClientTooltipComponent createImageComponent(TooltipComponent imageComponent) {
        return ClientTooltipComponent.create(imageComponent);
    }

    @Override
    public boolean onRenderTooltip(GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY, List<ClientTooltipComponent> components, ClientTooltipPositioner positioner) {
        return ClientHooks.onRenderTooltipPre(ItemStack.EMPTY,
                graphics,
                mouseX,
                mouseY,
                graphics.guiWidth(),
                graphics.guiHeight(),
                components,
                font,
                positioner).isCanceled();
    }

    @Override
    public MutableBakedQuad getMutableBakedQuad(BakedQuad bakedQuad) {
        return new NeoForgeMutableBakedQuad(bakedQuad);
    }

    @Override
    public boolean isEffectVisibleInInventory(MobEffectInstance mobEffect) {
        return IClientMobEffectExtensions.of(mobEffect).isVisibleInInventory(mobEffect);
    }

    @Override
    public boolean isEffectVisibleInGui(MobEffectInstance mobEffect) {
        return IClientMobEffectExtensions.of(mobEffect).isVisibleInGui(mobEffect);
    }

    @Override
    public void registerConfigurationScreen(String modId, String... otherModIds) {
        NeoForgeModContainerHelper.getModContainer(modId)
                .registerExtensionPoint(IConfigScreenFactory.class, (ModContainer modContainer, Screen screen) -> {
                    return new NeoForgeConfigurationScreen(screen, modContainer.getModId(), otherModIds);
                });
    }

    @Override
    public void registerConfigLanguageProvider(String modId) {
        DataProviderBuilder.of(modId, ConfigLanguageProvider::new);
    }

    @Override
    public int getLeftStatusBarHeight(Identifier layerId) {
        return Minecraft.getInstance().gui.hud.leftHeight;
    }

    @Override
    public int getRightStatusBarHeight(Identifier layerId) {
        return Minecraft.getInstance().gui.hud.rightHeight;
    }
}
