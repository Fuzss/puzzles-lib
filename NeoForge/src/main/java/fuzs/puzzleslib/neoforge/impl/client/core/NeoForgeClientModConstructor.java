package fuzs.puzzleslib.neoforge.impl.client.core;

import fuzs.puzzleslib.common.api.client.core.v1.ClientModConstructor;
import fuzs.puzzleslib.common.impl.core.context.ModConstructorImpl;
import fuzs.puzzleslib.neoforge.api.core.v1.NeoForgeModContainerHelper;
import fuzs.puzzleslib.neoforge.impl.client.core.context.*;
import net.minecraft.server.packs.PackType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.registries.NewClientRegistryEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;

public final class NeoForgeClientModConstructor implements ModConstructorImpl<ClientModConstructor> {

    @Override
    public void construct(String modId, ClientModConstructor modConstructor) {
        NeoForgeModContainerHelper.getOptionalModEventBus(modId).ifPresent((IEventBus eventBus) -> {
            modConstructor.onConstructMod();
            eventBus.addListener((FMLClientSetupEvent event) -> {
                event.enqueueWork(modConstructor::onClientSetup);
            });
            eventBus.addListener((NewClientRegistryEvent event) -> {
                modConstructor.onRegisterClientGameRegistries(new ClientGameRegistriesContextNeoForgeImpl(event));
            });
            eventBus.addListener((RegisterClientTooltipComponentFactoriesEvent event) -> {
                modConstructor.onRegisterClientTooltipComponents(new ClientTooltipComponentsContextNeoForgeImpl(event));
            });
            eventBus.addListener((RegisterParticleGroupsEvent event) -> {
                modConstructor.onRegisterParticleGroups(new ParticleGroupsContextNeoForgeImpl(event));
            });
            eventBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> {
                modConstructor.onRegisterLayerDefinitions(new LayerDefinitionsContextNeoForgeImpl(event));
            });
            eventBus.addListener((ModelEvent.ModifyBakingResult event) -> {
                modConstructor.onRegisterBlockStateResolver(new BlockStateResolverContextNeoForgeImpl(event));
            });
            eventBus.addListener((RegisterEntitySpectatorShadersEvent event) -> {
                modConstructor.onRegisterEntitySpectatorShaders(new EntitySpectatorShadersContextNeoForgeImpl(event));
            });
            eventBus.addListener((RegisterBlockModelsEvent event) -> {
                modConstructor.onRegisterBuiltInBlockModels(new BuiltInBlockModelsContextNeoForgeImpl(event));
            });
            eventBus.addListener((EntityRenderersEvent.CreateSkullModels event) -> {
                modConstructor.onRegisterSkullRenderers(new SkullRenderersContextNeoForgeImpl(event));
            });
            eventBus.addListener((RegisterKeyMappingsEvent event) -> {
                modConstructor.onRegisterKeyMappings(new KeyMappingsContextNeoForgeImpl(event));
            });
            eventBus.addListener((RegisterColorHandlersEvent.BlockTintSources event) -> {
                modConstructor.onRegisterBlockColorProviders(new BlockColorsContextNeoForgeImpl(event));
            });
            eventBus.addListener((AddPackFindersEvent event) -> {
                if (event.getPackType() == PackType.CLIENT_RESOURCES) {
                    modConstructor.onAddResourcePackFinders(new ResourcePackSourcesContextNeoForgeImpl(event));
                }
            });
            eventBus.addListener((RegisterRenderPipelinesEvent event) -> {
                modConstructor.onRegisterRenderPipelines(new RenderPipelinesContextNeoForgeImpl(event));
            });
            eventBus.addListener((RegisterHudLayersEvent event) -> {
                modConstructor.onRegisterHudLayers(new HudLayersContextNeoForgeImpl(event));
            });
            eventBus.addListener((RegisterPictureInPictureRenderersEvent event) -> {
                modConstructor.onRegisterPictureInPictureRenderers(new PictureInPictureRenderersContextNeoForgeImpl(
                        event));
            });
            eventBus.addListener((AddClientReloadListenersEvent event) -> {
                modConstructor.onAddResourcePackReloadListeners(new ResourcePackReloadListenersContextNeoForgeImpl(event));
            });
        });
    }
}
