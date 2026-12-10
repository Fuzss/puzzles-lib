package fuzs.puzzleslib.common.api.init.v3.registry;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;

import java.util.function.Supplier;

/**
 * The registration surface shared by the server and client registry managers.
 */
public interface BuiltInRegistrar {
    /**
     * Create a new {@link Identifier} for the set mod id.
     *
     * @param pathName path for location
     * @return identifier for set namespace
     */
    Identifier id(String pathName);

    /**
     * Creates a new {@link ResourceKey} for a provided registry from the given path.
     *
     * @param registryKey key for registry to create {@link ResourceKey} for
     * @param pathName    the registered name
     * @param <T>         registry type
     * @return {@link ResourceKey} for path
     */
    @SuppressWarnings("unchecked")
    default <T> ResourceKey<T> key(ResourceKey<? extends Registry<? super T>> registryKey, String pathName) {
        return ResourceKey.create((ResourceKey<Registry<T>>) registryKey, this.id(pathName));
    }

    /**
     * Creates a lazy holder reference that will update when used.
     *
     * @param registryKey key for registry to register to
     * @param pathName    the registered name
     * @param <T>         registry type
     * @return new placeholder registry object
     */
    <T> Holder.Reference<T> registerLazily(ResourceKey<? extends Registry<? super T>> registryKey, String pathName);

    /**
     * Register a supplied value to a given registry of that type returning a holder reference.
     *
     * @param registryKey   key for registry to register to
     * @param pathName      the registered name
     * @param valueSupplier supplier for entry to register
     * @param <T>           registry type
     * @return the holder reference
     */
    <T> Holder.Reference<T> register(ResourceKey<? extends Registry<? super T>> registryKey, String pathName, Supplier<T> valueSupplier);
}
