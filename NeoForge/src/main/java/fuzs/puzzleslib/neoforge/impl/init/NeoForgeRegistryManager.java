package fuzs.puzzleslib.neoforge.impl.init;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;
import fuzs.puzzleslib.common.api.init.v4.menu.MenuSupplierWithData;
import fuzs.puzzleslib.common.impl.init.LazyHolder;
import fuzs.puzzleslib.common.impl.init.RegistryManagerImpl;
import fuzs.puzzleslib.neoforge.api.core.v1.NeoForgeModContainerHelper;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class NeoForgeRegistryManager extends RegistryManagerImpl {
    private Map<ResourceKey<? extends Registry<?>>, List<Consumer<RegisterEvent>>> registrars = new LinkedHashMap<>();

    public NeoForgeRegistryManager(String modId) {
        super(modId);
    }

    @Override
    public <T> Holder.Reference<T> registerLazily(ResourceKey<? extends Registry<? super T>> registryKey, String path) {
        this.isWritableOrThrow();
        return new LazyHolder<>(registryKey,
                DeferredHolder.create((ResourceKey<? extends Registry<T>>) registryKey, this.key(registryKey, path)));
    }

    @SuppressWarnings("unchecked")
    @Override
    protected <T> Holder.Reference<T> getHolderReference(ResourceKey<? extends Registry<? super T>> registryKey, String path, Supplier<T> supplier, boolean skipRegistration) {
        if (!skipRegistration) {
            this.submitRegistrar(registryKey, (RegisterEvent event) -> {
                event.register((ResourceKey<? extends Registry<T>>) registryKey, this.id(path), () -> {
                    T value = supplier.get();
                    Objects.requireNonNull(value, "value is null");
                    return value;
                });
            });
        }

        return this.registerLazily(registryKey, path);
    }

    private void submitRegistrar(ResourceKey<? extends Registry<?>> registryKey, Consumer<RegisterEvent> registrar) {
        if (this.registrars.isEmpty()) {
            NeoForgeModContainerHelper.getModEventBus(this.modId).addListener(this::registerForEvent);
        }

        this.registrars.computeIfAbsent(registryKey, (ResourceKey<? extends Registry<?>> key) -> new ArrayList<>())
                .add(registrar);
    }

    private void registerForEvent(RegisterEvent event) {
        List<Consumer<RegisterEvent>> registrars = this.registrars.getOrDefault(event.getRegistryKey(), List.of());
        for (Consumer<RegisterEvent> registrar : registrars) {
            registrar.accept(event);
        }
    }

    @Override
    public void freeze() {
        super.freeze();
        this.registrars = ImmutableMap.copyOf(this.registrars);
    }

    @Override
    public CreativeModeTab.Builder getCreativeModeTabBuilder(boolean hasSearchBar) {
        return hasSearchBar ? CreativeModeTab.builder().withSearchBar() : CreativeModeTab.builder();
    }

    @Override
    public <T extends BlockEntity> Holder.Reference<BlockEntityType<T>> registerBlockEntityType(String path, BiFunction<BlockPos, BlockState, T> blockEntityFactory, Supplier<Set<Block>> validBlocks) {
        return this.register((ResourceKey<Registry<BlockEntityType<T>>>) (ResourceKey<?>) Registries.BLOCK_ENTITY_TYPE,
                path,
                () -> new BlockEntityType<>(blockEntityFactory::apply, ImmutableSet.copyOf(validBlocks.get())));
    }

    @Override
    public <T extends AbstractContainerMenu, S> Holder.Reference<MenuType<T>> registerMenuType(String path, MenuSupplierWithData<T, S> menuSupplier, StreamCodec<? super RegistryFriendlyByteBuf, S> streamCodec) {
        return this.register((ResourceKey<Registry<MenuType<T>>>) (ResourceKey<?>) Registries.MENU,
                path,
                () -> new MenuTypeWithData<>(menuSupplier, streamCodec));
    }

    @Override
    public Holder.Reference<PoiType> registerPoiType(String path, int maxTickets, int validRange, Supplier<Set<BlockState>> matchingBlockStates) {
        return this.register(Registries.POINT_OF_INTEREST_TYPE,
                path,
                () -> new PoiType(matchingBlockStates.get(), maxTickets, validRange));
    }

    @Override
    public <A extends SerializableArgument<?>> Holder.Reference<SerializableArgument.Type<?>> registerArgumentType(String path, SerializableArgument.Type<A> type) {
        return this.register(Registries.COMMAND_ARGUMENT_TYPE, path, () -> type);
    }

    @Override
    public <T> Holder.Reference<EntityDataSerializer<T>> registerEntityDataSerializer(String path, Supplier<EntityDataSerializer<T>> entityDataSerializerSupplier) {
        return this.register(NeoForgeRegistries.Keys.ENTITY_DATA_SERIALIZERS, path, entityDataSerializerSupplier);
    }

    @Override
    public <T> void bootstrap(TagKey<T> key) {
        this.isWritableOrThrow();
        Objects.requireNonNull(key, "key is null");
        this.submitRegistrar(key.registry(), (RegisterEvent event) -> {
            Registry<T> registry = event.getRegistry(key.registry());
            if (registry != null) {
                ((WritableRegistry<T>) registry).createRegistrationLookup().getOrThrow(key);
            }
        });
    }
}
