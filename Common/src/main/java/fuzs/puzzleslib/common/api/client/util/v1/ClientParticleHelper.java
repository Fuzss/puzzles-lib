package fuzs.puzzleslib.common.api.client.util.v1;

import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.CrashReportUtil;
import net.minecraft.ReportedException;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ParticleStatus;
import org.jspecify.annotations.Nullable;

/**
 * A helper class for particle-related methods found in {@link net.minecraft.client.multiplayer.ClientLevel} returning
 * the created particle.
 * <p>
 * Particles will only be spawned when a client-level instance is provided.
 */
public final class ClientParticleHelper {

    private ClientParticleHelper() {
        // NO-OP
    }

    /**
     * @see net.minecraft.client.multiplayer.ClientLevel#addParticle(ParticleOptions, double, double, double, double,
     *         double, double)
     */
    @Nullable
    public static Particle addParticle(ClientLevel clientLevel, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd) {
        return addParticle(clientLevel, particle, particle.getType().getOverrideLimiter(), false, x, y, z, xd, yd, zd);
    }

    /**
     * @see net.minecraft.client.multiplayer.ClientLevel#addParticle(ParticleOptions, boolean, boolean, double,
     *         double, double, double, double, double)
     */
    @Nullable
    public static Particle addParticle(ClientLevel clientLevel, ParticleOptions particle, boolean forceAlwaysRender, double x, double y, double z, double xd, double yd, double zd) {
        return addParticle(clientLevel,
                particle,
                particle.getType().getOverrideLimiter() || forceAlwaysRender,
                false,
                x,
                y,
                z,
                xd,
                yd,
                zd);
    }

    /**
     * @see net.minecraft.client.multiplayer.ClientLevel#addAlwaysVisibleParticle(ParticleOptions, double, double,
     *         double, double, double, double)
     */
    @Nullable
    public static Particle addAlwaysVisibleParticle(ClientLevel clientLevel, ParticleOptions particle, double x, double y, double z, double xd, double yd, double zd) {
        return addParticle(clientLevel, particle, false, true, x, y, z, xd, yd, zd);
    }

    /**
     * @see net.minecraft.client.multiplayer.ClientLevel#addAlwaysVisibleParticle(ParticleOptions, boolean, double,
     *         double, double, double, double, double)
     */
    @Nullable
    public static Particle addAlwaysVisibleParticle(ClientLevel clientLevel, ParticleOptions particle, boolean alwaysShowParticles, double x, double y, double z, double xd, double yd, double zd) {
        return addParticle(clientLevel,
                particle,
                particle.getType().getOverrideLimiter() || alwaysShowParticles,
                true,
                x,
                y,
                z,
                xd,
                yd,
                zd);
    }

    /**
     * @see net.minecraft.client.multiplayer.ClientLevel#doAddParticle(ParticleOptions, boolean, boolean, double,
     *         double, double, double, double, double)
     */
    @Nullable
    public static Particle addParticle(ClientLevel clientLevel, ParticleOptions particle, boolean overrideLimiter, boolean alwaysShowParticles, double x, double y, double z, double xd, double yd, double zd) {
        try {
            Camera camera = clientLevel.minecraft.gameRenderer.mainCamera();
            ParticleStatus particleStatus = clientLevel.calculateParticleLevel(alwaysShowParticles);
            if (overrideLimiter) {
                return clientLevel.minecraft.particleEngine.createParticle(particle, x, y, z, xd, yd, zd);
            } else if (!(camera.position().distanceToSqr(x, y, z) > 1024.0)) {
                if (particleStatus != ParticleStatus.MINIMAL) {
                    return clientLevel.minecraft.particleEngine.createParticle(particle, x, y, z, xd, yd, zd);
                }
            }
        } catch (Throwable throwable) {
            CrashReport report = CrashReport.forThrowable(throwable, "Exception while adding particle");
            CrashReportCategory category = report.addCategory("Particle being added");
            category.setDetail("ID", BuiltInRegistries.PARTICLE_TYPE.getKey(particle.getType()));
            category.setDetail("Parameters",
                    () -> ParticleTypes.CODEC.encodeStart(clientLevel.registryAccess()
                            .createSerializationContext(NbtOps.INSTANCE), particle).toString());
            category.setDetail("Position", () -> CrashReportUtil.formatLocation(clientLevel, x, y, z));
            throw new ReportedException(report);
        }

        return null;
    }
}
