package fuzs.puzzleslib.common.api.init.v4.registrar;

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
     * Creates an identifier in this manager's namespace.
     *
     * @param pathName the identifier path
     * @return the identifier
     */
    Identifier id(String pathName);

    /**
     * Creates a resource key in the given registry.
     *
     * @param registryKey the registry
     * @param pathName    the identifier path
     * @param <T>         the registry value type
     * @return the resource key
     */
    @SuppressWarnings("unchecked")
    default <T> ResourceKey<T> key(ResourceKey<? extends Registry<? super T>> registryKey, String pathName) {
        return ResourceKey.create((ResourceKey<Registry<T>>) registryKey, this.id(pathName));
    }

    /**
     * Creates a holder reference that resolves the registered value on first use.
     *
     * @param registryKey the registry
     * @param pathName    the registered name
     * @param <T>         the registry value type
     * @return the lazily resolved holder
     */
    <T> Holder.Reference<T> registerLazily(ResourceKey<? extends Registry<? super T>> registryKey, String pathName);

    /**
     * Registers a supplied value under the given name.
     *
     * @param registryKey   the registry
     * @param pathName      the registered name
     * @param valueSupplier the supplier for the value to register
     * @param <T>           the registry value type
     * @return the holder reference
     */
    <T> Holder.Reference<T> register(ResourceKey<? extends Registry<? super T>> registryKey, String pathName, Supplier<T> valueSupplier);
}
