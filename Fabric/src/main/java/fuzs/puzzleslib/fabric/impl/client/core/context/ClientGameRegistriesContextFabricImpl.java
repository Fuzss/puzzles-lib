package fuzs.puzzleslib.fabric.impl.client.core.context;

import fuzs.puzzleslib.common.api.client.core.v1.context.ClientGameRegistriesContext;
import net.minecraft.core.Registry;

import java.util.Objects;

public final class ClientGameRegistriesContextFabricImpl implements ClientGameRegistriesContext {
    @Override
    public <T> void registerRegistry(Registry<T> registry) {
        Objects.requireNonNull(registry, "registry is null");
        // New registries are directly registered on Fabric upon construction.
    }
}
