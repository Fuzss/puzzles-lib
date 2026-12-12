package fuzs.puzzleslib.common.api.client.init.v2.family;

import fuzs.puzzleslib.common.api.client.init.v2.registry.ClientRegistryManager;
import fuzs.puzzleslib.common.api.init.v3.family.BlockSetFamily;
import fuzs.puzzleslib.common.api.init.v3.family.BlockSetVariant;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;

/**
 * Client side extension for the registration methods of {@link BlockSetFamily}.
 */
public final class ClientBlockSetFamily {

    private ClientBlockSetFamily() {
        // NO-OP
    }

    /**
     * Registers the entity renderers for the {@link BlockSetVariant#BOAT} and {@link BlockSetVariant#CHEST_BOAT} entity
     * types of the given block set family.
     *
     * @param blockSetFamily      the block set family
     * @param clientRegistries    the client registrations context
     * @param boatModelLayer      the model layer used for the boat renderer
     * @param chestBoatModelLayer the model layer used for the chest boat renderer
     */
    @SuppressWarnings("unchecked")
    public static void registerFor(BlockSetFamily blockSetFamily, ClientRegistryManager clientRegistries, ModelLayerLocation boatModelLayer, ModelLayerLocation chestBoatModelLayer) {
        clientRegistries.registerEntityRenderer((Holder<? extends EntityType<? extends AbstractBoat>>) (Holder<?>) blockSetFamily.getEntityType(
                        BlockSetVariant.BOAT),
                (EntityRendererProvider.Context context) -> new BoatRenderer(context, boatModelLayer));
        clientRegistries.registerEntityRenderer((Holder<? extends EntityType<? extends AbstractBoat>>) (Holder<?>) blockSetFamily.getEntityType(
                        BlockSetVariant.CHEST_BOAT),
                (EntityRendererProvider.Context context) -> new BoatRenderer(context, chestBoatModelLayer));
    }
}
