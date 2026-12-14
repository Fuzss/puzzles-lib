package fuzs.puzzleslib.neoforge.impl.client.init;

import fuzs.puzzleslib.common.api.client.core.v1.context.BuiltInClientContentContext;
import fuzs.puzzleslib.common.api.client.init.v2.registry.ClientRegistryManager;
import fuzs.puzzleslib.neoforge.impl.init.NeoForgeRegistryManager;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;

import java.util.Objects;
import java.util.function.Supplier;

public class NeoForgeClientRegistryManager extends NeoForgeRegistryManager implements ClientRegistryManager, BuiltInClientContentContext {

    public NeoForgeClientRegistryManager(String modId) {
        super(modId);
    }

    @Override
    public <T extends ParticleOptions> void registerParticleProvider(Holder<? extends ParticleType<? extends T>> holder, ParticleResources.SpriteParticleRegistration<T> factory) {
        Objects.requireNonNull(holder, "particle type holder is null");
        Objects.requireNonNull(factory, "particle provider factory is null");
        String pathName = holder.unwrapKey().orElseThrow().identifier().getPath();
        this.register(ClientRegistries.PARTICLE_PROVIDER, pathName, (Supplier<ParticleProvider<?>>) () -> {
            return ParticleResources.instantiateSpriteParticleRegistration((ParticleType<T>) holder.value(), factory);
        });
    }
}
