package fuzs.puzzleslib.neoforge.impl.core;

import fuzs.puzzleslib.common.api.core.v1.ModConstructor;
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
    public void construct(String modId, ModConstructor modConstructor) {
        NeoForgeModContainerHelper.getOptionalModEventBus(modId).ifPresent((IEventBus eventBus) -> {
            EntityAttributesContextNeoForgeImpl[] entityAttributesStorage = new EntityAttributesContextNeoForgeImpl[1];
            modConstructor.onConstructMod();
            // these need to run immediately, as they register content for data generation,
            // which cannot be added during common setup, as it does not run during data generation
            modConstructor.onRegisterGameplayContent(new GameplayContentContextNeoForgeImpl(modId, eventBus));
            modConstructor.onRegisterBiomeTransformations(new BiomeTransformationsContextNeoForgeImpl(modId, eventBus));
            eventBus.addListener((FMLCommonSetupEvent event) -> {
                event.enqueueWork(modConstructor::onCommonSetup);
            });
            eventBus.addListener((RegisterPayloadHandlersEvent event) -> {
                modConstructor.onRegisterPayloadTypes(NeoForgeProxy.get().createPayloadTypesContext(modId, event));
            });
            eventBus.addListener((RegisterSpawnPlacementsEvent event) -> {
                modConstructor.onRegisterSpawnPlacements(new SpawnPlacementsContextNeoForgeImpl(event));
            });
            eventBus.addListener((EntityAttributeCreationEvent event) -> {
                AbstractNeoForgeContext.computeIfAbsent(entityAttributesStorage,
                        EntityAttributesContextNeoForgeImpl::new,
                        modConstructor::onRegisterEntityAttributes).registerForEvent(event);
            });
            eventBus.addListener((EntityAttributeModificationEvent event) -> {
                AbstractNeoForgeContext.computeIfAbsent(entityAttributesStorage,
                        EntityAttributesContextNeoForgeImpl::new,
                        modConstructor::onRegisterEntityAttributes).registerForEvent(event);
            });
            eventBus.addListener((AddPackFindersEvent event) -> {
                if (event.getPackType() == PackType.SERVER_DATA) {
                    modConstructor.onAddDataPackFinders(new DataPackSourcesContextNeoForgeImpl(event));
                }
            });
            eventBus.addListener((NewRegistryEvent event) -> {
                modConstructor.onRegisterGameRegistries(new GameRegistriesContextNeoForgeImpl(event));
            });
            eventBus.addListener((NewDatapackRegistryEvent event) -> {
                modConstructor.onRegisterDataPackRegistries(new DataPackRegistriesContextNeoForgeImpl(event));
            });
            eventBus.addListener((ModifyDefaultComponentsEvent event) -> {
                modConstructor.onRegisterItemComponentPatches(new ItemComponentsContextNeoForgeImpl(event));
            });
        });
    }
}
