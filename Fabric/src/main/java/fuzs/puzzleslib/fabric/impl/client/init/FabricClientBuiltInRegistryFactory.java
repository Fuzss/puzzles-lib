package fuzs.puzzleslib.fabric.impl.client.init;

import fuzs.puzzleslib.common.api.client.init.v1.registry.BuiltInClientRegistryFactory;
import fuzs.puzzleslib.common.api.init.v3.registry.RegistryFactory;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public final class FabricClientBuiltInRegistryFactory implements BuiltInClientRegistryFactory {
    @Override
    public <T> Registry<T> create(ResourceKey<Registry<T>> registryKey, @Nullable Identifier defaultKey) {
        if (true) {
            throw new UnsupportedOperationException("Client registries are not supported on Fabric yet");
        }

        Objects.requireNonNull(registryKey, "registry key is null");
        RegistryFactory.validateRootRegistry(registryKey, this.getRootRegistryName());
        return this.builder(registryKey, defaultKey).buildAndRegister();
    }

    private <T> FabricRegistryBuilder<T, ? extends Registry<T>> builder(ResourceKey<Registry<T>> registryKey, @Nullable Identifier defaultKey) {
        // TODO: Fabric has no client registry event yet, use FabricClientRegistryBuilder when merged
        if (defaultKey != null) {
            return FabricRegistryBuilder.createDefaulted(registryKey, defaultKey).attribute(RegistryAttribute.OPTIONAL);
        } else {
            return FabricRegistryBuilder.create(registryKey).attribute(RegistryAttribute.OPTIONAL);
        }
    }
}
