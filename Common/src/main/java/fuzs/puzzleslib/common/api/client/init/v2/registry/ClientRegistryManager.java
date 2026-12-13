package fuzs.puzzleslib.common.api.client.init.v2.registry;

import fuzs.puzzleslib.common.api.init.v4.registrar.BuiltInRegistrar;
import fuzs.puzzleslib.common.impl.core.ModContext;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jspecify.annotations.NonNull;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Handles registering to built-in client registries.
 *
 * @see net.minecraft.client.core.registries.BuiltInClientRegistries
 */
public interface ClientRegistryManager extends BuiltInRegistrar {
    /**
     * Retrieves the client registry manager for the provided id.
     *
     * @param modId the namespace used for registration
     * @return the id-bound client registry manager
     */
    static ClientRegistryManager from(String modId) {
        return (ClientRegistryManager) ModContext.get(modId).getRegistryManager();
    }

    /**
     * Register a value to a given registry of that type returning a holder reference.
     *
     * @param registryKey the registry to register to
     * @param pathName    the registered name
     * @param value       the value to register
     * @param <T>         the registry value type
     * @return the holder reference
     *
     * @see #register(ResourceKey, String, Supplier)
     */
    default <T> Holder.Reference<T> register(ResourceKey<? extends Registry<? super T>> registryKey, String pathName, T value) {
        return this.register(registryKey, pathName, (Supplier<T>) () -> value);
    }

    /**
     * Register an {@link net.minecraft.client.renderer.entity.EntityRenderer} for an entity.
     *
     * @param holder   the entity type holder
     * @param provider the entity renderer provider
     * @param <T>      the type of entity
     * @see net.minecraft.client.renderer.entity.EntityRenderers#register(Registry, EntityType,
     *         EntityRendererProvider)
     */
    default <T extends Entity> void registerEntityRenderer(Holder<? extends EntityType<? extends T>> holder, EntityRendererProvider<T> provider) {
        Objects.requireNonNull(holder, "entity type holder is null");
        Objects.requireNonNull(provider, "entity renderer provider is null");
        String pathName = holder.unwrapKey().orElseThrow().identifier().getPath();
        this.register(ClientRegistries.ENTITY_RENDERER, pathName, provider);
    }

    /**
     * Registers an {@link net.minecraft.client.renderer.blockentity.BlockEntityRenderer} for a given block entity.
     *
     * @param holder   the block entity type holder
     * @param provider the block entity renderer provider
     * @param <T>      the type of block entity
     * @see net.minecraft.client.renderer.blockentity.BlockEntityRenderers#register(WritableRegistry,
     *         BlockEntityType, BlockEntityRendererProvider)
     */
    default <T extends BlockEntity, S extends BlockEntityRenderState> void registerBlockEntityRenderer(Holder<? extends BlockEntityType<? extends T>> holder, BlockEntityRendererProvider<T, S> provider) {
        Objects.requireNonNull(holder, "block entity type holder is null");
        Objects.requireNonNull(provider, "block entity renderer provider is null");
        String pathName = holder.unwrapKey().orElseThrow().identifier().getPath();
        this.register(ClientRegistries.BLOCK_ENTITY_RENDERER, pathName, provider);
    }

    /**
     * Register a factory for creating a {@link net.minecraft.client.gui.screens.inventory.AbstractContainerScreen} for
     * a corresponding {@link MenuType}.
     *
     * @param holder      the menu type holder
     * @param constructor the screen factory
     * @param <M>         the type of menu
     * @param <S>         the type of screen
     * @see MenuScreens#register(WritableRegistry, MenuType, MenuScreens.ScreenConstructor)
     */
    default <M extends AbstractContainerMenu, S extends Screen & MenuAccess<M>> void registerMenuScreen(Holder<? extends MenuType<? extends M>> holder, MenuScreens.ScreenConstructor<M, @NonNull S> constructor) {
        Objects.requireNonNull(holder, "menu type holder is null");
        Objects.requireNonNull(constructor, "menu screen factory is null");
        String pathName = holder.unwrapKey().orElseThrow().identifier().getPath();
        this.register(ClientRegistries.MENU_SCREEN, pathName, constructor);
    }

    /**
     * Register a factory for a particle type.
     *
     * @param holder   the particle type holder
     * @param provider the particle provider
     * @param <T>      the type of particle
     */
    default <T extends ParticleOptions> void registerParticleProvider(Holder<? extends ParticleType<? extends T>> holder, ParticleProvider<T> provider) {
        Objects.requireNonNull(holder, "particle type holder is null");
        Objects.requireNonNull(provider, "particle provider is null");
        String pathName = holder.unwrapKey().orElseThrow().identifier().getPath();
        this.register(ClientRegistries.PARTICLE_PROVIDER, pathName, provider);
    }

    /**
     * Register a {@link net.minecraft.client.particle.SpriteSet}-based factory for a particle type.
     *
     * @param holder  the particle type holder
     * @param factory the factory producing the provider from the sprite set
     * @param <T>     the type of particle
     */
    <T extends ParticleOptions> void registerParticleProvider(Holder<? extends ParticleType<? extends T>> holder, ParticleResources.SpriteParticleRegistration<T> factory);
}
