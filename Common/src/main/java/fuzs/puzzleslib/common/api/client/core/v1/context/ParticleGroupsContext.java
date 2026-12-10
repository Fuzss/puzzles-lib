package fuzs.puzzleslib.common.api.client.core.v1.context;

import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;

import java.util.function.Function;

/**
 * Register a factory for a particle group, keyed by a {@link ParticleRenderType}.
 */
public interface ParticleGroupsContext {
    /**
     * @param type    the particle render type the group is created for
     * @param factory the factory producing the particle group
     */
    void registerParticleGroup(ParticleRenderType type, Function<ParticleEngine, ParticleGroup<?>> factory);
}
