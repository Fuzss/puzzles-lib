package fuzs.puzzleslib.fabric.impl.client.core.context;

import fuzs.puzzleslib.common.api.client.core.v1.context.ParticleGroupsContext;
import net.fabricmc.fabric.api.client.particle.v1.ParticleGroupRegistry;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;

import java.util.Objects;
import java.util.function.Function;

public final class ParticleGroupsContextFabricImpl implements ParticleGroupsContext {
    @Override
    public void registerParticleGroup(ParticleRenderType type, Function<ParticleEngine, ParticleGroup<?>> factory) {
        Objects.requireNonNull(type, "particle render type is null");
        Objects.requireNonNull(factory, "particle group factory is null");
        ParticleGroupRegistry.register(type, factory);
    }
}
