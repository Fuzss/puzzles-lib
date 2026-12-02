package fuzs.puzzleslib.fabric.api.event.v1;

import fuzs.puzzleslib.common.api.event.v1.core.EventResult;
import fuzs.puzzleslib.common.api.event.v1.level.*;
import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;
import net.minecraft.world.level.Explosion;

/**
 * Events originally found on Forge in the <code>net.minecraftforge.event.level</code> package.
 */
public final class FabricLevelEvents {
    /**
     * Fires when a block is about to drop experience after being broken.
     */
    public static final Event<BlockEvents.DropExperience> DROP_BLOCK_EXPERIENCE = EventFactory.create(BlockEvents.DropExperience.class);
    /**
     * Called just before an {@link Explosion} is about to be executed for a level, allows for preventing that
     * explosion.
     */
    public static final Event<ExplosionEvents.Start> EXPLOSION_START = EventFactory.createArrayBacked(ExplosionEvents.Start.class,
            EventFactory.invokerUntil(ExplosionEvents.Start.class,
                    EventResult.PASS,
                    EventFactory.ExceptionHandling.PROPAGATE));
    /**
     * Called just before entities affected by an ongoing explosion are processed, meaning before they are hurt and
     * knocked back.
     */
    public static final Event<ExplosionEvents.Detonate> EXPLOSION_DETONATE = EventFactory.create(ExplosionEvents.Detonate.class);
    /**
     * Called when a sound event is played at a specific position in the world, allows for cancelling the sound.
     */
    public static final Event<PlaySoundEvents.AtPosition> PLAY_SOUND_AT_POSITION = EventFactory.createArrayBacked(
            PlaySoundEvents.AtPosition.class,
            EventFactory.invokerUntil(PlaySoundEvents.AtPosition.class,
                    EventResult.PASS,
                    EventFactory.ExceptionHandling.PROPAGATE));
    /**
     * Called when a sound event is played at a specific entity, allows for cancelling the sound.
     */
    public static final Event<PlaySoundEvents.AtEntity> PLAY_SOUND_AT_ENTITY = EventFactory.createArrayBacked(
            PlaySoundEvents.AtEntity.class,
            EventFactory.invokerUntil(PlaySoundEvents.AtEntity.class,
                    EventResult.PASS,
                    EventFactory.ExceptionHandling.PROPAGATE));
    /**
     * Fires when building a list of all possible entities that can spawn at the specified location.
     */
    public static final Event<GatherPotentialSpawnsCallback> GATHER_POTENTIAL_SPAWNS = EventFactory.create(
            GatherPotentialSpawnsCallback.class);
    /**
     * Fires when a server player begins watching a chunk, and it has just been sent to a client.
     */
    public static final Event<ServerChunkEvents.Watch> WATCH_CHUNK = EventFactory.create(ServerChunkEvents.Watch.class);
    /**
     * Fires when a server player stops watching a chunk.
     */
    public static final Event<ServerChunkEvents.Unwatch> UNWATCH_CHUNK = EventFactory.create(ServerChunkEvents.Unwatch.class);
    /**
     * Called when a bone meal is used on a block by the player, a dispenser, or a farmer villager.
     */
    public static final Event<UseBoneMealCallback> USE_BONE_MEAL = EventFactory.createArrayBacked(UseBoneMealCallback.class,
            EventFactory.invokerUntil(UseBoneMealCallback.class,
                    EventResult.PASS,
                    EventFactory.ExceptionHandling.PROPAGATE));

    private FabricLevelEvents() {
        // NO-OP
    }
}
