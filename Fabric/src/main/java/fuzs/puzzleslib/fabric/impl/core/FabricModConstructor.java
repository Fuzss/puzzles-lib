package fuzs.puzzleslib.fabric.impl.core;

import fuzs.puzzleslib.common.api.core.v1.ModConstructor;
import fuzs.puzzleslib.common.api.core.v1.context.BuiltInContentContext;
import fuzs.puzzleslib.common.impl.core.ModContext;
import fuzs.puzzleslib.common.impl.core.context.ModConstructorImpl;
import fuzs.puzzleslib.fabric.impl.core.context.*;

public final class FabricModConstructor implements ModConstructorImpl<ModConstructor> {

    @Override
    public void construct(ModContext context, ModConstructor constructor) {
        constructor.onConstructMod();
        constructor.onRegisterBuiltInContent((BuiltInContentContext) context.getRegistryManager());
        constructor.onCommonSetup();
        constructor.onRegisterPayloadTypes(FabricProxy.get().createPayloadTypesContext(context.modId()));
        constructor.onRegisterEntityAttributes(new EntityAttributesContextFabricImpl());
        constructor.onRegisterSpawnPlacements(new SpawnPlacementsContextFabricImpl());
        constructor.onRegisterGameplayContent(new GameplayContentContextFabricImpl());
        constructor.onRegisterBiomeTransformations(new BiomeTransformationsContextFabricImpl(context.modId()));
        constructor.onAddDataPackFinders(new DataPackSourcesContextFabricImpl());
        constructor.onRegisterGameRegistries(new GameRegistriesContextFabricImpl());
        constructor.onRegisterDataPackRegistries(new DataPackRegistriesContextFabricImpl());
        constructor.onRegisterItemComponentPatches(new ItemComponentsContextFabricImpl());
    }
}
