package fuzs.puzzleslib.common.api.core.v1.context;

import fuzs.puzzleslib.common.api.init.v4.registry.BuiltInRegistryFactory;
import net.minecraft.core.Registry;

/**
 * Register built-in static registries.
 * <p>
 * For creating static registries see {@link BuiltInRegistryFactory}.
 * <p>
 * Registries can be synchronized, and support using tags.
 * <p>
 * Keys must be rooted at {@link net.minecraft.core.registries.Registries#ROOT_REGISTRY_NAME}.
 */
public interface GameRegistriesContext {
    /**
     * Register an already constructed static registry.
     *
     * @param registry the registry
     * @param <T>      registry values type
     */
    <T> void registerRegistry(Registry<T> registry);
}
