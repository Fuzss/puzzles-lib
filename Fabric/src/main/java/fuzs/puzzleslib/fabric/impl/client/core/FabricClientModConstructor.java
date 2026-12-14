package fuzs.puzzleslib.fabric.impl.client.core;

import fuzs.puzzleslib.common.api.client.core.v1.ClientModConstructor;
import fuzs.puzzleslib.common.api.client.core.v1.context.BuiltInClientContentContext;
import fuzs.puzzleslib.common.api.event.v1.LoadCompleteCallback;
import fuzs.puzzleslib.common.impl.core.ModContext;
import fuzs.puzzleslib.common.impl.core.context.ModConstructorImpl;
import fuzs.puzzleslib.fabric.impl.client.core.context.*;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.Minecraft;

public final class FabricClientModConstructor implements ModConstructorImpl<ClientModConstructor> {

    @Override
    public void construct(ModContext context, ClientModConstructor constructor) {
        constructor.onConstructMod();
        constructor.onRegisterBuiltInClientContent((BuiltInClientContentContext) context.getRegistryManager());
        constructor.onClientSetup();
        constructor.onRegisterClientGameRegistries(new ClientGameRegistriesContextFabricImpl());
        constructor.onRegisterParticleGroups(new ParticleGroupsContextFabricImpl());
        constructor.onRegisterClientTooltipComponents(new ClientTooltipComponentsContextFabricImpl());
        constructor.onRegisterLayerDefinitions(new LayerDefinitionsContextFabricImpl());
        LoadCompleteCallback.EVENT.register(() -> {
            constructor.onRegisterBlockStateResolver(new BlockStateResolverContextFabricImpl());
        });
        constructor.onRegisterEntitySpectatorShaders(new EntitySpectatorShadersContextFabricImpl());
        constructor.onRegisterBuiltInBlockModels(new BuiltInBlockModelsContextFabricImpl());
        constructor.onRegisterSkullRenderers(new SkullRenderersContextFabricImpl());
        constructor.onRegisterKeyMappings(new KeyMappingsContextFabricImpl());
        constructor.onAddResourcePackFinders(new ResourcePackSourcesContextFabricImpl());
        constructor.onRegisterRenderPipelines(new RenderPipelinesContextFabricImpl());
        constructor.onRegisterHudLayers(new HudLayersContextFabricImpl());
        constructor.onRegisterPictureInPictureRenderers(new PictureInPictureRenderersContextFabricImpl());
        constructor.onAddResourcePackReloadListeners(new ResourcePackReloadListenersContextFabricImpl());
        ClientLifecycleEvents.CLIENT_STARTED.register((Minecraft minecraft) -> {
            constructor.onRegisterBlockColorProviders(new BlockColorsContextFabricImpl());
        });
    }
}
