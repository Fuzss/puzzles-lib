package fuzs.puzzleslib.neoforge.impl.core.context;

import com.google.common.base.Preconditions;
import com.google.common.base.Supplier;
import fuzs.puzzleslib.common.api.core.v1.context.GameplayContentContext;
import fuzs.puzzleslib.common.api.data.v3.core.DataProviderContext;
import fuzs.puzzleslib.neoforge.api.data.v3.core.DataProviderBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProviders;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.builtin.*;

import java.util.*;

public final class GameplayContentContextNeoForgeImpl implements GameplayContentContext {
    private final Map<Holder<? extends ItemLike>, ResourceKey<ContextIntProvider>> furnaceFuels = new LinkedHashMap<>();
    private final Map<Holder<? extends ItemLike>, ResourceKey<ContextIntProvider>> compostables = new LinkedHashMap<>();
    private final DataMapBuilder<Flammable> flammable;
    private final DataMapBuilder<Transformable> transformables;
    private final DataMapBuilder<Oxidizable> oxidizables;
    private final DataMapBuilder<Waxable> waxables;
    private final IEventBus eventBus;

    public GameplayContentContextNeoForgeImpl(String modId, IEventBus eventBus) {
        this.eventBus = eventBus;
        this.flammable = new DataMapBuilder<>(modId, NeoForgeDataMaps.FLAMMABLE);
        this.transformables = new DataMapBuilder<>(modId, NeoForgeDataMaps.TRANSFORMABLES);
        this.oxidizables = new DataMapBuilder<>(modId, NeoForgeDataMaps.OXIDIZABLES);
        this.waxables = new DataMapBuilder<>(modId, NeoForgeDataMaps.WAXABLES);
    }

    @Override
    public void registerFuel(Holder<? extends ItemLike> fuelItem, ResourceKey<ContextIntProvider> fuelValue) {
        Objects.requireNonNull(fuelItem, "fuel item is null");
        Objects.requireNonNull(fuelValue, "fuel value is null");
        if (this.furnaceFuels.isEmpty()) {
            this.eventBus.addListener((final ModifyDefaultComponentsEvent event) -> {
                this.furnaceFuels.forEach((Holder<? extends ItemLike> holder, ResourceKey<ContextIntProvider> key) -> {
                    event.modify(holder.value(),
                            (DataComponentMap.Builder builder, HolderLookup.Provider context, Item item) -> {
                                builder.set(DataComponents.COOKING_FUEL,
                                        new CookingFuel(key, ContextFloatProviders.COOKING_DEFAULT_SPEED_MULTIPLIER));
                            });
                });
            });
        }

        this.furnaceFuels.put(fuelItem, fuelValue);
    }

    @Override
    public void registerCompostable(Holder<? extends ItemLike> compostableItem, ResourceKey<ContextIntProvider> compostingChance) {
        Objects.requireNonNull(compostableItem, "compostable item is null");
        Objects.requireNonNull(compostingChance, "composting chance is null");
        if (this.compostables.isEmpty()) {
            this.eventBus.addListener((final ModifyDefaultComponentsEvent event) -> {
                this.compostables.forEach((Holder<? extends ItemLike> holder, ResourceKey<ContextIntProvider> key) -> {
                    event.modify(holder.value(),
                            (DataComponentMap.Builder builder, HolderLookup.Provider context, Item item) -> {
                                builder.set(DataComponents.COMPOSTABLE, new Compostable(key));
                            });
                });
            });
        }

        this.compostables.put(compostableItem, compostingChance);
    }

    @Override
    public void registerFlammable(Holder<Block> flammableBlock, int igniteOdds, int burnOdds) {
        Preconditions.checkArgument(igniteOdds > 0, "ignite odds are non-positive");
        Preconditions.checkArgument(burnOdds > 0, "burn odds are non-positive");
        Objects.requireNonNull(flammableBlock, "flammable block is null");
        this.flammable.register(flammableBlock, () -> {
            return new Flammable(igniteOdds, burnOdds);
        });
    }

    @Override
    public void registerStrippable(Holder<Block> unstrippedBlock, Holder<Block> strippedBlock) {
        Objects.requireNonNull(unstrippedBlock, "unstripped block is null");
        Objects.requireNonNull(strippedBlock, "stripped block is null");
        this.transformables.register(unstrippedBlock,
                () -> Transformable.stripping(unstrippedBlock.value(), strippedBlock.value()));
    }

    @Override
    public void registerFlattenable(Holder<Block> unflattenedBlock, Holder<Block> flattenedBlock) {
        Objects.requireNonNull(unflattenedBlock, "unflattened block is null");
        Objects.requireNonNull(flattenedBlock, "flattened block is null");
        this.transformables.register(unflattenedBlock,
                () -> Transformable.flattening(unflattenedBlock.value(), flattenedBlock.value()));
    }

    @Override
    public void registerTillable(Holder<Block> untilledBlock, Holder<Block> tilledBlock) {
        Objects.requireNonNull(untilledBlock, "untilled block is null");
        Objects.requireNonNull(tilledBlock, "tilled block is null");
        this.transformables.register(untilledBlock,
                () -> Transformable.tilling(untilledBlock.value(), tilledBlock.value()));
    }

    @Override
    public void registerOxidizable(Holder<Block> unoxidizedBlock, Holder<Block> oxidizedBlock) {
        Objects.requireNonNull(unoxidizedBlock, "unoxidized block is null");
        Objects.requireNonNull(oxidizedBlock, "oxidized block is null");
        this.oxidizables.register(unoxidizedBlock, () -> new Oxidizable(oxidizedBlock.value()));
    }

    @Override
    public void registerWaxable(Holder<Block> unwaxedBlock, Holder<Block> waxedBlock) {
        Objects.requireNonNull(unwaxedBlock, "unwaxed block is null");
        Objects.requireNonNull(waxedBlock, "waxed block is null");
        this.waxables.register(unwaxedBlock, () -> new Waxable(waxedBlock.value()));
    }

    static class DataMapBuilder<T> {
        private final List<BlockTransform<T>> values = new ArrayList<>();
        private final String modId;
        private final DataProviderContext.Factory factory;

        DataMapBuilder(String modId, DataMapType<Block, T> type) {
            this.modId = modId;
            this.factory = (DataProviderContext context) -> {
                return new DataMapProvider(context.getPackOutput(), context.getRegistries()) {
                    @Override
                    protected void gather(HolderLookup.Provider registries) {
                        Builder<T, Block> builder = this.builder(type);
                        for (BlockTransform<T> transform : DataMapBuilder.this.values) {
                            transform.build(builder);
                        }
                    }

                    @Override
                    public String getName() {
                        return super.getName() + " for " + ResourceKey.create(type.registryKey(), type.id());
                    }
                };
            };
        }

        void register(Holder<Block> input, Supplier<T> result) {
            if (this.values.isEmpty()) {
                DataProviderBuilder.of(this.modId, this.factory);
            }

            this.values.add(new BlockTransform<>(input, result));
        }

        record BlockTransform<T>(Holder<Block> block, Supplier<T> result) {
            void build(DataMapProvider.Builder<T, Block> builder) {
                builder.add(this.block(), this.result().get(), false);
            }
        }
    }
}
