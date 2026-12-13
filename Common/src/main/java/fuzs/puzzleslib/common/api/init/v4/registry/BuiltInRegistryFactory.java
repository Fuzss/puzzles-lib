package fuzs.puzzleslib.common.api.init.v4.registry;

import fuzs.puzzleslib.common.impl.core.proxy.ProxyImpl;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

/**
 * Create new {@link net.minecraft.core.registries.BuiltInRegistries}.
 * <p>
 * Registries can be synchronized, and support using tags.
 * <p>
 * Keys must be rooted at {@link net.minecraft.core.registries.Registries#ROOT_REGISTRY_NAME}.
 */
public interface BuiltInRegistryFactory extends RegistryFactory {
    /**
     * the instance
     */
    BuiltInRegistryFactory INSTANCE = ProxyImpl.get().getRegistryFactory();

    /**
     * Create a synchronized {@link net.minecraft.core.DefaultedMappedRegistry}, so that numeric registry ids can be
     * used in networking.
     *
     * @param registryKey the registry key
     * @param <T>         the registry value type
     * @return the new registry
     */
    default <T> Registry<T> createSynced(ResourceKey<Registry<T>> registryKey) {
        return this.createSynced(registryKey, (String) null);
    }

    /**
     * Create a synchronized {@link net.minecraft.core.DefaultedMappedRegistry}, so that numeric registry ids can be
     * used in networking.
     *
     * @param registryKey the registry key
     * @param defaultKey  the default value key
     * @param <T>         the registry value type
     * @return the new registry
     */
    default <T> Registry<T> createSynced(ResourceKey<Registry<T>> registryKey, @Nullable String defaultKey) {
        return this.createSynced(registryKey,
                defaultKey != null ? registryKey.identifier().withPath(defaultKey) : null);
    }

    /**
     * Create a synchronized {@link net.minecraft.core.DefaultedMappedRegistry}, so that numeric registry ids can be
     * used in networking.
     *
     * @param registryKey the registry key
     * @param defaultKey  the default value key
     * @param <T>         the registry value type
     * @return the new registry
     */
    <T> Registry<T> createSynced(ResourceKey<Registry<T>> registryKey, @Nullable Identifier defaultKey);

    @Override
    default Identifier getRootRegistryName() {
        return Registries.ROOT_REGISTRY_NAME;
    }
}
