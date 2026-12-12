package fuzs.puzzleslib.common.api.client.core.v2.context;

import net.minecraft.core.Registry;

/**
 * Register built-in static client registries.
 * <p>
 * For creating client registries see
 * {@link fuzs.puzzleslib.common.api.client.init.v2.registry.BuiltInClientRegistryFactory}.
 * <p>
 * Client registries cannot be synchronized, and do not support using tags.
 * <p>
 * Keys must be rooted at {@link net.minecraft.client.core.registries.ClientRegistries#ROOT_REGISTRY_NAME}.
 */
public interface ClientGameRegistriesContext {
    /**
     * Register an already constructed static client registry.
     *
     * @param registry the registry
     * @param <T>      registry values type
     * @throws UnsupportedOperationException if the current mod loader does not support client registries yet
     */
    <T> void registerRegistry(Registry<T> registry);
}
