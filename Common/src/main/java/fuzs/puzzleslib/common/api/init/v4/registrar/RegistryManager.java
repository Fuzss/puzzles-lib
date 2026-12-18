package fuzs.puzzleslib.common.api.init.v4.registrar;

import com.google.common.collect.ImmutableSet;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import fuzs.puzzleslib.common.api.init.v4.menu.MenuSupplierWithData;
import fuzs.puzzleslib.common.impl.core.ModContext;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.IntegerArgument;
import net.minecraft.commands.arguments.SerializableArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.dispenser.DispenseBehaviorIds;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRuleType;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.Collections;
import java.util.Objects;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * Handles registering to built-in registries.
 *
 * @see net.minecraft.core.registries.BuiltInRegistries
 */
public interface RegistryManager extends BuiltInRegistrar, ConditionalRegistrar<RegistryManager> {
    /**
     * Retrieves the registry manager for the provided id.
     *
     * @param modId the namespace used for registration
     * @return the id-bound registry manager
     */
    static RegistryManager from(String modId) {
        return ModContext.get(modId).getRegistryManager();
    }

    /**
     * Register a block.
     *
     * @param path                    the registered name
     * @param blockPropertiesSupplier the supplier for the block properties
     * @return the holder reference
     */
    default Holder.Reference<Block> registerBlock(String path, Supplier<BlockBehaviour.Properties> blockPropertiesSupplier) {
        return this.registerBlock(path, Block::new, blockPropertiesSupplier);
    }

    /**
     * Register a block.
     *
     * @param path                    the registered name
     * @param blockFactory            the factory creating the block from its properties
     * @param blockPropertiesSupplier the supplier for the block properties
     * @return the holder reference
     */
    default Holder.Reference<Block> registerBlock(String path, Function<BlockBehaviour.Properties, Block> blockFactory, Supplier<BlockBehaviour.Properties> blockPropertiesSupplier) {
        return this.register(Registries.BLOCK,
                path,
                () -> blockFactory.apply(blockPropertiesSupplier.get().setId(this.key(Registries.BLOCK, path))));
    }

    /**
     * Register an item.
     *
     * @param path the registered name
     * @return the holder reference
     */
    default Holder.Reference<Item> registerItem(String path) {
        return this.registerItem(path, Item.Properties::new);
    }

    /**
     * Register an item.
     *
     * @param path                   the registered name
     * @param itemPropertiesSupplier the supplier for the item properties
     * @return the holder reference
     */
    default Holder.Reference<Item> registerItem(String path, Supplier<Item.Properties> itemPropertiesSupplier) {
        return this.registerItem(path, Item::new, itemPropertiesSupplier);
    }

    /**
     * Register an item.
     *
     * @param path        the registered name
     * @param itemFactory the factory creating the item from its properties
     * @return the holder reference
     */
    default Holder.Reference<Item> registerItem(String path, Function<Item.Properties, Item> itemFactory) {
        return this.registerItem(path, itemFactory, Item.Properties::new);
    }

    /**
     * Register an item.
     *
     * @param path                   the registered name
     * @param itemFactory            the factory creating the item from its properties
     * @param itemPropertiesSupplier the supplier for the item properties
     * @return the holder reference
     */
    default Holder.Reference<Item> registerItem(String path, Function<Item.Properties, Item> itemFactory, Supplier<Item.Properties> itemPropertiesSupplier) {
        return this.register(Registries.ITEM,
                path,
                () -> itemFactory.apply(itemPropertiesSupplier.get().setId(this.key(Registries.ITEM, path))));
    }

    /**
     * Registers a block item for a block.
     *
     * @param block the block to register the item for
     * @return the holder reference
     */
    default Holder.Reference<Item> registerBlockItem(Holder<Block> block) {
        return this.registerBlockItem(block, Item.Properties::new);
    }

    /**
     * Registers a block item for a block.
     *
     * @param block                  the block to register the item for
     * @param itemPropertiesSupplier the supplier for the item properties
     * @return the holder reference
     */
    default Holder.Reference<Item> registerBlockItem(Holder<Block> block, Supplier<Item.Properties> itemPropertiesSupplier) {
        return this.registerBlockItem(block, BlockItem::new, itemPropertiesSupplier);
    }

    /**
     * Registers a block item for a block.
     *
     * @param block       the block to register the item for
     * @param itemFactory the factory creating the block item
     * @return the holder reference
     */
    default Holder.Reference<Item> registerBlockItem(Holder<Block> block, BiFunction<Block, Item.Properties, ? extends BlockItem> itemFactory) {
        return this.registerBlockItem(block, itemFactory, Item.Properties::new);
    }

    /**
     * Registers a block item for a block.
     *
     * @param block                  the block to register the item for
     * @param itemFactory            the factory creating the block item
     * @param itemPropertiesSupplier the supplier for the item properties
     * @return the holder reference
     */
    default Holder.Reference<Item> registerBlockItem(Holder<Block> block, BiFunction<Block, Item.Properties, ? extends BlockItem> itemFactory, Supplier<Item.Properties> itemPropertiesSupplier) {
        return this.registerItem(block.unwrapKey().orElseThrow().identifier().getPath(),
                (Item.Properties itemProperties) -> {
                    return itemFactory.apply(block.value(), itemProperties);
                },
                () -> itemPropertiesSupplier.get().useBlockDescriptionPrefix());
    }

    /**
     * Registers a spawn egg item for an entity type.
     *
     * @param entityTypeHolder the entity type holder
     * @return the holder reference
     *
     * @see Items#registerSpawnEgg(ResourceKey, EntityType)
     */
    default Holder.Reference<Item> registerSpawnEggItem(Holder<? extends EntityType<? extends Mob>> entityTypeHolder) {
        return this.registerItem(entityTypeHolder.unwrapKey().orElseThrow().identifier().getPath() + "_spawn_egg",
                SpawnEggItem::new,
                () -> new Item.Properties().spawns(entityTypeHolder.value()).dispensed(DispenseBehaviorIds.SPAWN_EGG));
    }

    /**
     * Registers a boat item for an entity type.
     *
     * @param path             the registered name
     * @param entityTypeHolder the entity type holder
     * @return the holder reference
     *
     * @see Items#registerBoat(ResourceKey, EntityType)
     */
    default Holder.Reference<Item> registerBoatItem(String path, Holder<? extends EntityType<? extends AbstractBoat>> entityTypeHolder) {
        return this.registerItem(path,
                BoatItem::new,
                () -> new Item.Properties().cookingFuel(ContextIntProviders.COOKING_TIME_BOATS)
                        .stacksTo(1)
                        .spawns(entityTypeHolder.value())
                        .dispensed(DispenseBehaviorIds.BOAT));
    }

    /**
     * Registers a minecart item for an entity type.
     *
     * @param path             the registered name
     * @param entityTypeHolder the entity type holder
     * @return the holder reference
     *
     * @see Items#registerMinecart(ResourceKey, EntityType)
     */
    default Holder.Reference<Item> registerMinecartItem(String path, Holder<? extends EntityType<? extends AbstractMinecart>> entityTypeHolder) {
        return this.registerItem(path,
                MinecartItem::new,
                () -> new Item.Properties().stacksTo(1)
                        .spawns(entityTypeHolder.value())
                        .dispensed(DispenseBehaviorIds.MINECART));
    }

    /**
     * Register a creative mode tab.
     *
     * @param iconHolder the item providing the tab icon
     * @return the holder reference
     */
    default Holder.Reference<CreativeModeTab> registerCreativeModeTab(Holder<? extends ItemLike> iconHolder) {
        return this.registerCreativeModeTab(() -> new ItemStack(iconHolder.value()));
    }

    /**
     * Register a creative mode tab.
     *
     * @param iconSupplier the supplier for the tab icon stack
     * @return the holder reference
     */
    default Holder.Reference<CreativeModeTab> registerCreativeModeTab(Supplier<ItemStack> iconSupplier) {
        return this.registerCreativeModeTab(iconSupplier, UnaryOperator.identity());
    }

    /**
     * Register a creative mode tab.
     *
     * @param iconSupplier the supplier for the tab icon stack
     * @param displayItems the display items generating all registered items; allows for overriding item order by
     *                     passing individual items beforehand
     * @return the holder reference
     */
    default Holder.Reference<CreativeModeTab> registerCreativeModeTab(Supplier<ItemStack> iconSupplier, UnaryOperator<CreativeModeTab.DisplayItemsGenerator> displayItems) {
        return this.registerCreativeModeTab("main", iconSupplier, displayItems, false);
    }

    /**
     * Register a creative mode tab.
     *
     * @param path         the registered name
     * @param iconSupplier the supplier for the tab icon stack
     * @param displayItems the display items generating all registered items; allows for overriding item order by
     *                     passing individual items beforehand
     * @param hasSearchBar whether the tab includes a search bar (NeoForge only)
     * @return the holder reference
     */
    Holder.Reference<CreativeModeTab> registerCreativeModeTab(String path, Supplier<ItemStack> iconSupplier, UnaryOperator<CreativeModeTab.DisplayItemsGenerator> displayItems, boolean hasSearchBar);

    /**
     * Register a data component type.
     *
     * @param path     the registered name
     * @param operator the operator configuring the component type builder
     * @param <T>      the component type
     * @return the holder reference
     */
    default <T> Holder.Reference<DataComponentType<T>> registerDataComponentType(String path, UnaryOperator<DataComponentType.Builder<T>> operator) {
        return this.register(Registries.DATA_COMPONENT_TYPE,
                path,
                () -> operator.apply(DataComponentType.builder()).build());
    }

    /**
     * Register a fluid.
     *
     * @param path          the registered name
     * @param fluidSupplier the supplier for the fluid
     * @return the holder reference
     */
    default Holder.Reference<Fluid> registerFluid(String path, Supplier<Fluid> fluidSupplier) {
        return this.register(Registries.FLUID, path, fluidSupplier);
    }

    /**
     * Register a mob effect.
     *
     * @param path              the registered name
     * @param mobEffectSupplier the supplier for the mob effect
     * @return the holder reference
     */
    default Holder.Reference<MobEffect> registerMobEffect(String path, Supplier<MobEffect> mobEffectSupplier) {
        return this.register(Registries.MOB_EFFECT, path, mobEffectSupplier);
    }

    /**
     * Register a sound event.
     *
     * @param path the registered name
     * @return the holder reference
     */
    default Holder.Reference<SoundEvent> registerSoundEvent(String path) {
        return this.register(Registries.SOUND_EVENT, path, () -> {
            return SoundEvent.createVariableRangeEvent(this.id(path));
        });
    }

    /**
     * Register a potion.
     *
     * @param path           the registered name
     * @param potionSupplier the supplier for the potion
     * @return the holder reference
     */
    default Holder.Reference<Potion> registerPotion(String path, Supplier<Potion> potionSupplier) {
        return this.registerPotion(path, (String name) -> potionSupplier.get());
    }

    /**
     * Register a potion.
     *
     * @param path          the registered name
     * @param potionFactory the factory creating the potion from the registered path
     * @return the holder reference
     */
    default Holder.Reference<Potion> registerPotion(String path, Function<String, Potion> potionFactory) {
        return this.register(Registries.POTION, path, () -> potionFactory.apply(path));
    }

    /**
     * Register an enchantment effect component type.
     *
     * @param path     the registered name
     * @param operator the operator configuring the component type builder
     * @param <T>      the component type
     * @return the holder reference
     */
    default <T> Holder.Reference<DataComponentType<T>> registerEnchantmentEffectComponentType(String path, UnaryOperator<DataComponentType.Builder<T>> operator) {
        return this.register(Registries.ENCHANTMENT_EFFECT_COMPONENT_TYPE,
                path,
                () -> operator.apply(DataComponentType.builder()).build());
    }

    /**
     * Register an entity type.
     *
     * @param path               the registered name
     * @param entityTypeSupplier the supplier for the entity type builder
     * @param <T>                the entity type
     * @return the holder reference
     */
    @SuppressWarnings("unchecked")
    default <T extends Entity> Holder.Reference<EntityType<T>> registerEntityType(String path, Supplier<EntityType.Builder<T>> entityTypeSupplier) {
        return this.register((ResourceKey<Registry<EntityType<T>>>) (ResourceKey<?>) Registries.ENTITY_TYPE,
                path,
                () -> {
                    return entityTypeSupplier.get().build(this.key(Registries.ENTITY_TYPE, path));
                });
    }

    /**
     * Register a block entity type.
     *
     * @param path               the registered name
     * @param blockEntityFactory the factory creating the block entity from its position and block state
     * @param validBlock         the block allowed to use this block entity
     * @param <T>                the block entity type
     * @return the holder reference
     */
    default <T extends BlockEntity> Holder.Reference<BlockEntityType<T>> registerBlockEntityType(String path, BiFunction<BlockPos, BlockState, T> blockEntityFactory, Holder<Block> validBlock) {
        return this.registerBlockEntityType(path, blockEntityFactory, () -> Collections.singleton(validBlock.value()));
    }

    /**
     * Register a block entity type.
     *
     * @param path               the registered name
     * @param blockEntityFactory the factory creating the block entity from its position and block state
     * @param validBlocks        the blocks allowed to use this block entity
     * @param <T>                the block entity type
     * @return the holder reference
     */
    <T extends BlockEntity> Holder.Reference<BlockEntityType<T>> registerBlockEntityType(String path, BiFunction<BlockPos, BlockState, T> blockEntityFactory, Supplier<Set<Block>> validBlocks);

    /**
     * Register a menu type.
     *
     * @param path         the registered name
     * @param menuSupplier the supplier creating the menu on the client
     * @param <T>          the menu type
     * @return the holder reference
     */
    @SuppressWarnings("unchecked")
    default <T extends AbstractContainerMenu> Holder.Reference<MenuType<T>> registerMenuType(String path, MenuType.MenuSupplier<T> menuSupplier) {
        return this.register((ResourceKey<Registry<MenuType<T>>>) (ResourceKey<?>) Registries.MENU, path, () -> {
            return new MenuType<>(menuSupplier, FeatureFlags.DEFAULT_FLAGS);
        });
    }

    /**
     * Register a menu type with additional data for constructing the menu on the client.
     *
     * @param path         the registered name
     * @param menuSupplier the supplier creating the menu from the synced data
     * @param streamCodec  the stream codec for additional data
     * @param <T>          the menu type
     * @param <S>          the data type
     * @return the holder reference
     */
    <T extends AbstractContainerMenu, S> Holder.Reference<MenuType<T>> registerMenuType(String path, MenuSupplierWithData<T, S> menuSupplier, StreamCodec<? super RegistryFriendlyByteBuf, S> streamCodec);

    /**
     * Register a poi type.
     *
     * @param path          the registered name
     * @param matchingBlock the block valid for this poi type
     * @return the holder reference
     */
    default Holder.Reference<PoiType> registerPoiType(String path, Holder<Block> matchingBlock) {
        return this.registerPoiType(path, () -> Collections.singleton(matchingBlock.value()));
    }

    /**
     * Register a poi type.
     *
     * @param path           the registered name
     * @param matchingBlocks the blocks valid for this poi type
     * @return the holder reference
     */
    default Holder.Reference<PoiType> registerPoiType(String path, Supplier<Set<Block>> matchingBlocks) {
        return this.registerPoiType(path, 0, 1, () -> {
            return matchingBlocks.get()
                    .stream()
                    .flatMap((Block block) -> block.getStateDefinition().getPossibleStates().stream())
                    .collect(ImmutableSet.toImmutableSet());
        });
    }

    /**
     * Register a poi type.
     *
     * @param path                the registered name
     * @param maxTickets          the maximum number of tickets this poi type provides
     * @param validRange          the distance in blocks to search for this poi type
     * @param matchingBlockStates the block states that count for this poi type
     * @return the holder reference
     */
    Holder.Reference<PoiType> registerPoiType(String path, int maxTickets, int validRange, Supplier<Set<BlockState>> matchingBlockStates);

    /**
     * Register an argument type.
     *
     * @param path the registered name
     * @param type the argument type to register
     * @param <A>  the argument type
     * @return the holder reference
     */
    <A extends SerializableArgument<?>> Holder.Reference<SerializableArgument.Type<?>> registerArgumentType(String path, SerializableArgument.Type<A> type);

    /**
     * Register a type of recipe.
     *
     * @param path the registered name
     * @param <T>  the recipe type
     * @return the holder reference
     */
    default <T extends Recipe<?>> Holder.Reference<RecipeType<T>> registerRecipeType(String path) {
        return this.register(Registries.RECIPE_TYPE, path, () -> {
            Identifier identifier = this.id(path);
            return new RecipeType<>() {
                @Override
                public String toString() {
                    return "RecipeType[" + identifier + "]";
                }
            };
        });
    }

    /**
     * Register a recipe book category.
     *
     * @param path the registered name
     * @return the holder reference
     */
    default Holder.Reference<RecipeBookCategory> registerRecipeBookCategory(String path) {
        return this.register(Registries.RECIPE_BOOK_CATEGORY, path, () -> {
            Identifier identifier = this.id(path);
            return new RecipeBookCategory() {
                @Override
                public String toString() {
                    return "RecipeBookCategory[" + identifier + "]";
                }
            };
        });
    }

    /**
     * Register a game event.
     *
     * @param path               the registered name
     * @param notificationRadius the range in blocks in which this event is listened to
     * @return the holder reference
     */
    default Holder.Reference<GameEvent> registerGameEvent(String path, int notificationRadius) {
        return this.register(Registries.GAME_EVENT, path, () -> {
            return new GameEvent(notificationRadius);
        });
    }

    /**
     * Register a simple particle type.
     *
     * @param path the registered name
     * @return the holder reference
     */
    default Holder.Reference<SimpleParticleType> registerParticleType(String path) {
        return this.register(Registries.PARTICLE_TYPE, path, () -> {
            return new SimpleParticleType(false);
        });
    }

    /**
     * Register a particle type.
     *
     * @param path              the registered name
     * @param overrideLimiter   whether this particle may spawn regardless of the global particle limit
     * @param codecGetter       the function providing the codec for the created particle type
     * @param streamCodecGetter the function providing the stream codec for the created particle type
     * @param <T>               the particle type
     * @return the holder reference
     */
    default <T extends ParticleOptions> Holder.Reference<ParticleType<T>> registerParticleType(String path, boolean overrideLimiter, Function<ParticleType<T>, MapCodec<T>> codecGetter, Function<ParticleType<T>, StreamCodec<? super RegistryFriendlyByteBuf, T>> streamCodecGetter) {
        return this.register(Registries.PARTICLE_TYPE, path, () -> new ParticleType<T>(overrideLimiter) {
            @Override
            public MapCodec<T> codec() {
                return codecGetter.apply(this);
            }

            @Override
            public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
                return streamCodecGetter.apply(this);
            }
        });
    }

    /**
     * Register an attribute.
     *
     * @param path         the registered name
     * @param defaultValue the default value when no base value is otherwise specified
     * @param minValue     the minimum attribute value
     * @param maxValue     the maximum attribute value
     * @return the holder reference
     */
    default Holder.Reference<Attribute> registerAttribute(String path, double defaultValue, double minValue, double maxValue) {
        return this.registerAttribute(path, defaultValue, minValue, maxValue, true, Attribute.Sentiment.POSITIVE);
    }

    /**
     * Register an attribute.
     *
     * @param path         the registered name
     * @param defaultValue the default value when no base value is otherwise specified
     * @param minValue     the minimum attribute value
     * @param maxValue     the maximum attribute value
     * @param syncable     whether the attribute is synced to clients
     * @param sentiment    the sentiment used for the attribute color on tooltips
     * @return the holder reference
     */
    default Holder.Reference<Attribute> registerAttribute(String path, double defaultValue, double minValue, double maxValue, boolean syncable, Attribute.Sentiment sentiment) {
        Objects.requireNonNull(sentiment, "sentiment is null");
        return this.register(Registries.ATTRIBUTE, path, () -> {
            String descriptionId = this.id(path).toLanguageKey(Registries.elementsDirPath(Registries.ATTRIBUTE));
            return new RangedAttribute(descriptionId, defaultValue, minValue, maxValue).setSyncable(syncable)
                    .setSentiment(sentiment);
        });
    }

    /**
     * Register a boolean based {@link GameRule}.
     *
     * @param path         the registered name
     * @param category     the category for the game rules screen shown during world creation
     * @param defaultValue the default value for the game rule
     * @return the holder reference
     */
    default Holder.Reference<GameRule<Boolean>> registerGameRule(String path, GameRuleCategory category, boolean defaultValue) {
        return this.register(Registries.GAME_RULE,
                path,
                () -> new GameRule<>(category,
                        GameRuleType.BOOL,
                        BooleanArgument.INSTANCE,
                        GameRuleTypeVisitor::visitBoolean,
                        Codec.BOOL,
                        (Boolean value) -> value ? 1 : 0,
                        defaultValue,
                        FeatureFlagSet.of()));
    }

    /**
     * Register an integer based {@link GameRule}.
     *
     * @param path         the registered name
     * @param category     the category for the game rules screen shown during world creation
     * @param defaultValue the default value for the game rule
     * @param min          the minimum value for this rule
     * @return the holder reference
     *
     * @see net.minecraft.world.level.gamerules.GameRules#registerInteger(String, GameRuleCategory, int, int)
     */
    default Holder.Reference<GameRule<Integer>> registerGameRule(String path, GameRuleCategory category, int defaultValue, int min) {
        return this.registerGameRule(path, category, defaultValue, MinMaxBounds.Bounds.atLeast(min));
    }

    /**
     * Register an integer based {@link GameRule}.
     *
     * @param path         the registered name
     * @param category     the category for the game rules screen shown during world creation
     * @param defaultValue the default value for the game rule
     * @param min          the minimum value for this rule
     * @param max          the maximum value for this rule
     * @return the holder reference
     *
     * @see net.minecraft.world.level.gamerules.GameRules#registerInteger(String, GameRuleCategory, int, int, int)
     */
    default Holder.Reference<GameRule<Integer>> registerGameRule(String path, GameRuleCategory category, int defaultValue, int min, int max) {
        return this.registerGameRule(path, category, defaultValue, MinMaxBounds.Bounds.between(min, max));
    }

    /**
     * Register an integer based {@link GameRule}.
     *
     * @param path         the registered name
     * @param category     the category for the game rules screen shown during world creation
     * @param defaultValue the default value for the game rule
     * @param bounds       the bounds for this rule
     * @return the holder reference
     *
     * @see net.minecraft.world.level.gamerules.GameRules#registerInteger(String, GameRuleCategory, int,
     *         MinMaxBounds.Bounds, FeatureFlagSet)
     */
    default Holder.Reference<GameRule<Integer>> registerGameRule(String path, GameRuleCategory category, int defaultValue, MinMaxBounds.Bounds<Integer> bounds) {
        return this.register(Registries.GAME_RULE,
                path,
                () -> new GameRule<>(category,
                        GameRuleType.INT,
                        new IntegerArgument(bounds),
                        GameRuleTypeVisitor::visitInteger,
                        ExtraCodecs.inRange(Codec.INT, bounds.asRange()),
                        (Integer integer) -> integer,
                        defaultValue,
                        FeatureFlagSet.of()));
    }

    /**
     * Register an entity data serializer.
     * <p>
     * Registration to a game registry is only required on NeoForge, therefore a direct holder is returned on other mod
     * loaders.
     *
     * @param path                         the registered name
     * @param entityDataSerializerSupplier the supplier for the entity data serializer
     * @return the holder reference
     */
    <T> Holder.Reference<EntityDataSerializer<T>> registerEntityDataSerializer(String path, Supplier<EntityDataSerializer<T>> entityDataSerializerSupplier);

    /**
     * Creates an empty tag in the corresponding registry, so that the tag can be used during data generation via
     * {@link net.minecraft.core.HolderGetter#get(TagKey)} and
     * {@link net.minecraft.core.HolderGetter#getOrThrow(TagKey)}.
     *
     * @param <T> the registry type
     * @param key the tag key
     */
    <T> void bootstrap(TagKey<T> key);
}
