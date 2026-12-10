package fuzs.puzzleslib.common.api.init.v3.registry;

import fuzs.puzzleslib.common.impl.core.proxy.ProxyImpl;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelReader;

import java.util.Objects;
import java.util.Optional;

/**
 * Shortcuts for looking up registries and holders.
 */
public final class LookupHelper {

    private LookupHelper() {
        // NO-OP
    }

    /**
     * Finds a registry by key, checking the client registries before the server registries on the client.
     *
     * @param registry the registry key
     * @param <T>      the registry value type
     * @return the registry, or empty if no such registry is present
     */
    public static <T> Optional<Registry<T>> getRegistry(ResourceKey<? extends Registry<? super T>> registry) {
        return ProxyImpl.get().getRegistry(registry);
    }

    /**
     * Finds a registry by key in the given registry.
     *
     * @param baseRegistry the registry to search
     * @param registry     the registry key
     * @param <T>          the registry value type
     * @return the registry, or empty if it is not present
     */
    @SuppressWarnings("unchecked")
    public static <T> Optional<Registry<T>> getRegistry(Registry<? extends Registry<?>> baseRegistry, ResourceKey<? extends Registry<? super T>> registry) {
        Objects.requireNonNull(baseRegistry, "base registry key is null");
        Objects.requireNonNull(registry, "registry key is null");
        return ((Registry<Registry<T>>) baseRegistry).getOptional((ResourceKey<Registry<T>>) registry);
    }

    /**
     * Looks up a holder in the registry access of the given entity.
     *
     * @param entity      the entity providing the registry access
     * @param registryKey the registry key
     * @param resourceKey the value key
     * @param <T>         the registry value type
     * @return the holder
     */
    public static <T> Holder<T> lookup(Entity entity, ResourceKey<? extends Registry<? extends T>> registryKey, ResourceKey<T> resourceKey) {
        Objects.requireNonNull(entity, "entity is null");
        return lookup(entity.registryAccess(), registryKey, resourceKey);
    }

    /**
     * Looks up a holder in the registry access of the given level.
     *
     * @param level       the level providing the registry access
     * @param registryKey the registry key
     * @param resourceKey the value key
     * @param <T>         the registry value type
     * @return the holder
     */
    public static <T> Holder<T> lookup(LevelReader level, ResourceKey<? extends Registry<? extends T>> registryKey, ResourceKey<T> resourceKey) {
        Objects.requireNonNull(level, "level is null");
        return lookup(level.registryAccess(), registryKey, resourceKey);
    }

    /**
     * Looks up a holder in the given registry access.
     *
     * @param registries  the registry access
     * @param registryKey the registry key
     * @param resourceKey the value key
     * @param <T>         the registry value type
     * @return the holder
     */
    public static <T> Holder<T> lookup(HolderLookup.Provider registries, ResourceKey<? extends Registry<? extends T>> registryKey, ResourceKey<T> resourceKey) {
        Objects.requireNonNull(registries, "registries is null");
        Objects.requireNonNull(registryKey, "registry key is null");
        Objects.requireNonNull(resourceKey, "resource key is null");
        return registries.lookupOrThrow(registryKey).getOrThrow(resourceKey);
    }
}
