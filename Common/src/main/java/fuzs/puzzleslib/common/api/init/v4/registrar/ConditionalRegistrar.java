package fuzs.puzzleslib.common.api.init.v4.registrar;

import com.google.common.base.Preconditions;
import fuzs.puzzleslib.common.api.core.v1.ModLoader;

import java.util.Arrays;
import java.util.EnumSet;

/**
 * A builder template that can be configured based on the current mod loader environment.
 *
 * @param <R> type of builder instance
 */
public interface ConditionalRegistrar<R> {

    /**
     * Allows for registering content in the common project for only Fabric-like mod loaders.
     *
     * @return this manager as a builder
     */
    default R whenOnFabricLike() {
        return this.whenOn(ModLoader.getFabricLike());
    }

    /**
     * Allows for registering content in the common project for only Forge-like mod loaders.
     *
     * @return this manager as a builder
     */
    default R whenOnForgeLike() {
        return this.whenOn(ModLoader.getForgeLike());
    }

    /**
     * Allows for registering content in the common project for only a few mod loaders.
     *
     * @param forbiddenModLoaders the mod loaders to not register on
     * @return this manager as a builder
     */
    default R whenNotOn(ModLoader... forbiddenModLoaders) {
        Preconditions.checkState(forbiddenModLoaders.length > 0, "mod loaders is empty");
        return this.whenOn(EnumSet.complementOf(EnumSet.copyOf(Arrays.asList(forbiddenModLoaders)))
                .toArray(ModLoader[]::new));
    }

    /**
     * Allows for registering content in the common project for only a few mod loaders.
     *
     * @param allowedModLoaders the mod loaders to register on, every mod loader not registered to should handle this in
     *                          the loader specific subproject
     * @return this manager as a builder
     */
    R whenOn(ModLoader... allowedModLoaders);
}
