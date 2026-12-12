package fuzs.puzzleslib.fabric.impl.client.core;

import fuzs.puzzleslib.common.api.client.core.v1.ClientModConstructor;
import fuzs.puzzleslib.common.api.event.v1.LoadCompleteCallback;
import fuzs.puzzleslib.common.impl.core.context.ModConstructorImpl;
import fuzs.puzzleslib.fabric.impl.client.core.context.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.Minecraft;

public final class FabricClientModConstructor implements ModConstructorImpl<ClientModConstructor> {

    @Override
    public void construct(String modId, ClientModConstructor modConstructor) {
        modConstructor.onConstructMod();
        modConstructor.onClientSetup();
        modConstructor.onRegisterClientGameRegistries(new ClientGameRegistriesContextFabricImpl());
        modConstructor.onRegisterParticleGroups(new ParticleGroupsContextFabricImpl());
        modConstructor.onRegisterClientTooltipComponents(new ClientTooltipComponentsContextFabricImpl());
        modConstructor.onRegisterLayerDefinitions(new LayerDefinitionsContextFabricImpl());
        LoadCompleteCallback.EVENT.register(() -> {
            modConstructor.onRegisterBlockStateResolver(new BlockStateResolverContextFabricImpl());
        });
        modConstructor.onRegisterEntitySpectatorShaders(new EntitySpectatorShadersContextFabricImpl());
        modConstructor.onRegisterBuiltInBlockModels(new BuiltInBlockModelsContextFabricImpl());
        modConstructor.onRegisterSkullRenderers(new SkullRenderersContextFabricImpl());
        modConstructor.onRegisterKeyMappings(new KeyMappingsContextFabricImpl());
        modConstructor.onAddResourcePackFinders(new ResourcePackSourcesContextFabricImpl());
        modConstructor.onRegisterRenderPipelines(new RenderPipelinesContextFabricImpl());
        modConstructor.onRegisterHudLayers(new HudLayersContextFabricImpl());
        modConstructor.onRegisterPictureInPictureRenderers(new PictureInPictureRenderersContextFabricImpl());
        modConstructor.onAddResourcePackReloadListeners(new ResourcePackReloadListenersContextFabricImpl());
        ClientLifecycleEvents.CLIENT_STARTED.register((Minecraft minecraft) -> {
            modConstructor.onRegisterBlockColorProviders(new BlockColorsContextFabricImpl());
        });
    }
}
