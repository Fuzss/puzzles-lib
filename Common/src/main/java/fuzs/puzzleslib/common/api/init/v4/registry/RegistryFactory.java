package fuzs.puzzleslib.common.api.init.v4.registry;

import com.google.common.base.Preconditions;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

import java.util.Objects;

/**
 * Create new {@link Registry Registries}.
 */
public interface RegistryFactory {
    /**
     * Validates that a registry key is rooted at the given root registry name.
     *
     * @param registryKey      the registry key
     * @param rootRegistryName the expected root registry name
     */
    static void validateRootRegistry(ResourceKey<? extends Registry<?>> registryKey, Identifier rootRegistryName) {
        Objects.requireNonNull(registryKey, "registry key is null");
        Objects.requireNonNull(rootRegistryName, "root registry name is null");
        Preconditions.checkArgument(registryKey.registry().equals(rootRegistryName),
                "Registry key must be rooted at %s",
                rootRegistryName);
    }

    /**
     * Create an un-synchronized {@link net.minecraft.core.DefaultedMappedRegistry}.
     *
     * @param registryKey the registry key
     * @param <T>         the registry value type
     * @return the new registry
     */
    default <T> Registry<T> create(ResourceKey<Registry<T>> registryKey) {
        return this.create(registryKey, (String) null);
    }

    /**
     * Create an un-synchronized {@link net.minecraft.core.DefaultedMappedRegistry}.
     *
     * @param registryKey the registry key
     * @param defaultKey  the default value key
     * @param <T>         the registry value type
     * @return the new registry
     */
    default <T> Registry<T> create(ResourceKey<Registry<T>> registryKey, @Nullable String defaultKey) {
        return this.create(registryKey, defaultKey != null ? registryKey.identifier().withPath(defaultKey) : null);
    }

    /**
     * Create an un-synchronized {@link net.minecraft.core.DefaultedMappedRegistry}.
     *
     * @param registryKey the registry key
     * @param defaultKey  the default value key
     * @param <T>         the registry value type
     * @return the new registry
     */
    <T> Registry<T> create(ResourceKey<Registry<T>> registryKey, @Nullable Identifier defaultKey);

    Identifier getRootRegistryName();
}
