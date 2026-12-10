package fuzs.puzzleslib.neoforge.impl.client.core.context;

import fuzs.puzzleslib.common.api.client.core.v1.context.ParticleGroupsContext;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleGroup;
import net.minecraft.client.particle.ParticleRenderType;
import net.neoforged.neoforge.client.event.RegisterParticleGroupsEvent;

import java.util.Objects;
import java.util.function.Function;

public record ParticleGroupsContextNeoForgeImpl(RegisterParticleGroupsEvent event) implements ParticleGroupsContext {
    @Override
    public void registerParticleGroup(ParticleRenderType type, Function<ParticleEngine, ParticleGroup<?>> factory) {
        Objects.requireNonNull(type, "particle render type is null");
        Objects.requireNonNull(factory, "particle group factory is null");
        this.event.register(type, factory);
    }
}
