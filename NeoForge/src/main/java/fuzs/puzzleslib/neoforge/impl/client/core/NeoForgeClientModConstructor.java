package fuzs.puzzleslib.neoforge.impl.client.core;

import fuzs.puzzleslib.common.api.client.core.v1.ClientModConstructor;
import fuzs.puzzleslib.common.api.client.core.v1.context.BuiltInClientContentContext;
import fuzs.puzzleslib.common.impl.core.ModContext;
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
    public void construct(ModContext context, ClientModConstructor constructor) {
        NeoForgeModContainerHelper.getOptionalModEventBus(context.modId()).ifPresent((IEventBus eventBus) -> {
            constructor.onConstructMod();
            constructor.onRegisterBuiltInClientContent((BuiltInClientContentContext) context.getRegistryManager());
            eventBus.addListener((FMLClientSetupEvent event) -> {
                event.enqueueWork(constructor::onClientSetup);
            });
            eventBus.addListener((NewClientRegistryEvent event) -> {
                constructor.onRegisterClientGameRegistries(new ClientGameRegistriesContextNeoForgeImpl(event));
            });
            eventBus.addListener((RegisterClientTooltipComponentFactoriesEvent event) -> {
                constructor.onRegisterClientTooltipComponents(new ClientTooltipComponentsContextNeoForgeImpl(event));
            });
            eventBus.addListener((RegisterParticleGroupsEvent event) -> {
                constructor.onRegisterParticleGroups(new ParticleGroupsContextNeoForgeImpl(event));
            });
            eventBus.addListener((EntityRenderersEvent.RegisterLayerDefinitions event) -> {
                constructor.onRegisterLayerDefinitions(new LayerDefinitionsContextNeoForgeImpl(event));
            });
            eventBus.addListener((ModelEvent.ModifyBakingResult event) -> {
                constructor.onRegisterBlockStateResolver(new BlockStateResolverContextNeoForgeImpl(event));
            });
            eventBus.addListener((RegisterEntitySpectatorShadersEvent event) -> {
                constructor.onRegisterEntitySpectatorShaders(new EntitySpectatorShadersContextNeoForgeImpl(event));
            });
            eventBus.addListener((RegisterBlockModelsEvent event) -> {
                constructor.onRegisterBuiltInBlockModels(new BuiltInBlockModelsContextNeoForgeImpl(event));
            });
            eventBus.addListener((EntityRenderersEvent.CreateSkullModels event) -> {
                constructor.onRegisterSkullRenderers(new SkullRenderersContextNeoForgeImpl(event));
            });
            eventBus.addListener((RegisterKeyMappingsEvent event) -> {
                constructor.onRegisterKeyMappings(new KeyMappingsContextNeoForgeImpl(event));
            });
            eventBus.addListener((RegisterColorHandlersEvent.BlockTintSources event) -> {
                constructor.onRegisterBlockColorProviders(new BlockColorsContextNeoForgeImpl(event));
            });
            eventBus.addListener((AddPackFindersEvent event) -> {
                if (event.getPackType() == PackType.CLIENT_RESOURCES) {
                    constructor.onAddResourcePackFinders(new ResourcePackSourcesContextNeoForgeImpl(event));
                }
            });
            eventBus.addListener((RegisterRenderPipelinesEvent event) -> {
                constructor.onRegisterRenderPipelines(new RenderPipelinesContextNeoForgeImpl(event));
            });
            eventBus.addListener((RegisterHudLayersEvent event) -> {
                constructor.onRegisterHudLayers(new HudLayersContextNeoForgeImpl(event));
            });
            eventBus.addListener((RegisterPictureInPictureRenderersEvent event) -> {
                constructor.onRegisterPictureInPictureRenderers(new PictureInPictureRenderersContextNeoForgeImpl(event));
            });
            eventBus.addListener((AddClientReloadListenersEvent event) -> {
                constructor.onAddResourcePackReloadListeners(new ResourcePackReloadListenersContextNeoForgeImpl(event));
            });
        });
    }
}
