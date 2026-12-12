package fuzs.puzzleslib.neoforge.impl.client.core.context;

import fuzs.puzzleslib.common.api.client.core.v1.context.ClientGameRegistriesContext;
import net.minecraft.core.Registry;
import net.neoforged.neoforge.client.registries.NewClientRegistryEvent;

import java.util.Objects;

public record ClientGameRegistriesContextNeoForgeImpl(NewClientRegistryEvent event) implements ClientGameRegistriesContext {
    @Override
    public <T> void registerRegistry(Registry<T> registry) {
        Objects.requireNonNull(registry, "registry is null");
        this.event.register(registry);
    }
}
