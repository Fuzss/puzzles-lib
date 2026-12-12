package fuzs.puzzleslib.neoforge.impl.init;

import fuzs.puzzleslib.common.api.init.v3.registry.BuiltInRegistryFactory;
import fuzs.puzzleslib.common.api.init.v3.registry.RegistryFactory;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.neoforge.registries.RegistryBuilder;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

public class NeoForgeBuiltInRegistryFactory implements BuiltInRegistryFactory {
    @Override
    public <T> Registry<T> create(ResourceKey<Registry<T>> registryKey, @Nullable Identifier defaultKey) {
        Objects.requireNonNull(registryKey, "registry key is null");
        RegistryFactory.validateRootRegistry(registryKey, this.getRootRegistryName());
        return this.builder(registryKey, defaultKey).create();
    }

    @Override
    public <T> Registry<T> createSynced(ResourceKey<Registry<T>> registryKey, @Nullable Identifier defaultKey) {
        Objects.requireNonNull(registryKey, "registry key is null");
        RegistryFactory.validateRootRegistry(registryKey, this.getRootRegistryName());
        return this.builder(registryKey, defaultKey).sync(true).create();
    }

    private <T> RegistryBuilder<T> builder(ResourceKey<Registry<T>> registryKey, @Nullable Identifier defaultKey) {
        RegistryBuilder<T> builder = new RegistryBuilder<>(registryKey);
        if (defaultKey != null) {
            builder.defaultKey(defaultKey);
        }

        return builder;
    }
}
