package fuzs.puzzleslib.common.api.client.init.v2.registry;

import fuzs.puzzleslib.common.api.init.v3.registry.RegistryFactory;
import fuzs.puzzleslib.common.impl.client.core.proxy.ClientProxyImpl;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.resources.Identifier;

/**
 * Create new {@link net.minecraft.client.core.registries.BuiltInClientRegistries}.
 * <p>
 * Client registries cannot be synchronized, and do not support using tags.
 * <p>
 * Keys must be rooted at {@link net.minecraft.client.core.registries.ClientRegistries#ROOT_REGISTRY_NAME}.
 */
public interface BuiltInClientRegistryFactory extends RegistryFactory {
    /**
     * the instance
     */
    BuiltInClientRegistryFactory INSTANCE = ClientProxyImpl.get().getClientRegistryFactory();

    @Override
    default Identifier getRootRegistryName() {
        return ClientRegistries.ROOT_REGISTRY_NAME;
    }
}
