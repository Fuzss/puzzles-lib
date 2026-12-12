package fuzs.puzzleslib.neoforge.impl.client.init;

import fuzs.puzzleslib.common.api.client.init.v2.registry.BuiltInClientRegistryFactory;
import fuzs.puzzleslib.neoforge.impl.init.NeoForgeBuiltInRegistryFactory;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jspecify.annotations.Nullable;

public class NeoForgeClientBuiltInRegistryFactory extends NeoForgeBuiltInRegistryFactory implements BuiltInClientRegistryFactory {
    @Override
    public <T> Registry<T> createSynced(ResourceKey<Registry<T>> registryKey, @Nullable Identifier defaultKey) {
        throw new UnsupportedOperationException();
    }

    @Override
    public Identifier getRootRegistryName() {
        return BuiltInClientRegistryFactory.super.getRootRegistryName();
    }
}
