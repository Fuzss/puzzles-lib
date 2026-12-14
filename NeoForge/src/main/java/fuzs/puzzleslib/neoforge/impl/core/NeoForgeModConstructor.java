package fuzs.puzzleslib.neoforge.impl.core;

import fuzs.puzzleslib.common.api.core.v1.ModConstructor;
import fuzs.puzzleslib.common.api.core.v1.context.BuiltInContentContext;
import fuzs.puzzleslib.common.impl.core.ModContext;
import fuzs.puzzleslib.common.impl.core.context.ModConstructorImpl;
import fuzs.puzzleslib.neoforge.api.core.v1.NeoForgeModContainerHelper;
import fuzs.puzzleslib.neoforge.impl.core.context.*;
import net.minecraft.server.packs.PackType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;

public final class NeoForgeModConstructor implements ModConstructorImpl<ModConstructor> {

    @Override
    public void construct(ModContext context, ModConstructor constructor) {
        NeoForgeModContainerHelper.getOptionalModEventBus(context.modId()).ifPresent((IEventBus eventBus) -> {
            EntityAttributesContextNeoForgeImpl[] entityAttributesStorage = new EntityAttributesContextNeoForgeImpl[1];
            constructor.onConstructMod();
            constructor.onRegisterBuiltInContent((BuiltInContentContext) context.getRegistryManager());
            // These need to run immediately, as they register content for data generation.
            // Adding during common setup does fail, as that does not run during data generation.
            constructor.onRegisterGameplayContent(new GameplayContentContextNeoForgeImpl(context.modId(), eventBus));
            constructor.onRegisterBiomeTransformations(new BiomeTransformationsContextNeoForgeImpl(context.modId(),
                    eventBus));
            eventBus.addListener((FMLCommonSetupEvent event) -> {
                event.enqueueWork(constructor::onCommonSetup);
            });
            eventBus.addListener((RegisterPayloadHandlersEvent event) -> {
                constructor.onRegisterPayloadTypes(NeoForgeProxy.get()
                        .createPayloadTypesContext(context.modId(), event));
            });
            eventBus.addListener((RegisterSpawnPlacementsEvent event) -> {
                constructor.onRegisterSpawnPlacements(new SpawnPlacementsContextNeoForgeImpl(event));
            });
            eventBus.addListener((EntityAttributeCreationEvent event) -> {
                AbstractNeoForgeContext.computeIfAbsent(entityAttributesStorage,
                        EntityAttributesContextNeoForgeImpl::new,
                        constructor::onRegisterEntityAttributes).registerForEvent(event);
            });
            eventBus.addListener((EntityAttributeModificationEvent event) -> {
                AbstractNeoForgeContext.computeIfAbsent(entityAttributesStorage,
                        EntityAttributesContextNeoForgeImpl::new,
                        constructor::onRegisterEntityAttributes).registerForEvent(event);
            });
            eventBus.addListener((AddPackFindersEvent event) -> {
                if (event.getPackType() == PackType.SERVER_DATA) {
                    constructor.onAddDataPackFinders(new DataPackSourcesContextNeoForgeImpl(event));
                }
            });
            eventBus.addListener((NewRegistryEvent event) -> {
                constructor.onRegisterGameRegistries(new GameRegistriesContextNeoForgeImpl(event));
            });
            eventBus.addListener((NewDatapackRegistryEvent event) -> {
                constructor.onRegisterDataPackRegistries(new DataPackRegistriesContextNeoForgeImpl(event));
            });
            eventBus.addListener((ModifyDefaultComponentsEvent event) -> {
                constructor.onRegisterItemComponentPatches(new ItemComponentsContextNeoForgeImpl(event));
            });
        });
    }
}
