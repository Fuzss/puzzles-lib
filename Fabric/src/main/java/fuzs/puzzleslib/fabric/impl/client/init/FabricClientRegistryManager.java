package fuzs.puzzleslib.fabric.impl.client.init;

import fuzs.puzzleslib.common.api.client.core.v1.context.BuiltInClientContentContext;
import fuzs.puzzleslib.common.api.client.init.v2.registry.ClientRegistryManager;
import fuzs.puzzleslib.fabric.impl.init.FabricRegistryManager;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.minecraft.client.particle.ParticleResources;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;

import java.util.Objects;

public class FabricClientRegistryManager extends FabricRegistryManager implements ClientRegistryManager, BuiltInClientContentContext {

    public FabricClientRegistryManager(String modId) {
        super(modId);
    }

    @Override
    public <T extends ParticleOptions> void registerParticleProvider(Holder<? extends ParticleType<? extends T>> holder, ParticleResources.SpriteParticleRegistration<T> factory) {
        Objects.requireNonNull(holder, "particle type holder is null");
        Objects.requireNonNull(factory, "particle provider factory is null");
        ParticleProviderRegistry.getInstance().register((ParticleType<T>) holder.value(), factory::create);
    }
}
