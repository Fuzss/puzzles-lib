package fuzs.puzzleslib.neoforge.impl.data;

import fuzs.puzzleslib.common.api.core.v1.ModLoaderEnvironment;
import fuzs.puzzleslib.common.api.data.v3.core.DataProviderContext;
import fuzs.puzzleslib.common.api.data.v3.metadata.ModPackMetadataProvider;
import fuzs.puzzleslib.common.api.resources.v2.PackResourcesHelper;
import fuzs.puzzleslib.common.impl.data.DataGenerationScopes;
import fuzs.puzzleslib.neoforge.api.core.v1.NeoForgeModContainerHelper;
import fuzs.puzzleslib.neoforge.api.data.v3.core.DataProviderBuilder;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.MultiRegistryBootstrap;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.SingleRegistryBootstrap;
import net.minecraft.data.PackOutput;
import net.minecraft.data.advancements.AdvancementProvider;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.PackType;
import net.minecraft.util.context.ContextKeySet;
import net.minecraft.world.item.crafting.Recipe;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.data.event.*;

import java.nio.file.Path;
import java.util.*;
import java.util.function.BiFunction;
import java.util.stream.Stream;

/**
 * The shared implementation of {@link DataProviderBuilder}, handling both generation for the mod itself and for
 * built-in packs bundled with the mod.
 */
public abstract class AbstractDataProviderBuilder implements DataProviderBuilder {
    /**
     * The mod id used for looking up the mod event bus.
     */
    private final String modId;
    /**
     * The data provider factories to be created.
     */
    private final List<DataProviderContext.Factory> dataProviders = new ArrayList<>();
    /**
     * The registry bootstrap entries for the world layer.
     */
    private final List<RegistryEntry> worldRegistryEntries = new ArrayList<>();
    /**
     * The registry bootstrap entries for the reloadable layer.
     */
    private final List<RegistryEntry> reloadableRegistryEntries = new ArrayList<>();
    /**
     * The loot table sub-providers accumulated into a single loot table provider.
     */
    private final List<SubProviderEntry> lootTableSubProviders = new ArrayList<>();
    /**
     * Additional namespaces for which registry entries are generated besides the mod id.
     */
    private final Set<String> generatedNamespaces = new LinkedHashSet<>();

    AbstractDataProviderBuilder(String modId) {
        this.modId = Objects.requireNonNull(modId, "mod id is null");
    }

    /**
     * Creates a new builder generating for the given mod.
     *
     * @param modId the mod id
     * @return the new builder instance
     */
    public static DataProviderBuilder of(String modId) {
        return of(modId, new DataProviderContext.Factory[0]);
    }

    /**
     * Creates a new builder generating for the given mod, adding the given data provider factories.
     *
     * @param modId         the mod id
     * @param dataProviders the data provider factories
     * @return the new builder instance
     */
    public static DataProviderBuilder of(String modId, DataProviderContext.Factory... dataProviders) {
        AbstractDataProviderBuilder builder = new RootDataProviderBuilder(modId);
        builder.addProvider(dataProviders);
        builder.registerEventListener();
        return builder;
    }

    /**
     * Creates a new builder generating for a built-in pack bundled with the mod.
     * <ul>
     *     <li>Data pack path: {@code data/<modId>/datapacks/<path>}</li>
     *     <li>Resource pack path: {@code assets/<modId>/resourcepacks/<path>}</li>
     * </ul>
     * A {@link ModPackMetadataProvider} is added automatically.
     *
     * @param id       the pack id
     * @param packType the pack type
     * @return the new builder instance
     */
    public static DataProviderBuilder ofBuiltIn(Identifier id, PackType packType) {
        return ofBuiltIn(id, packType, new DataProviderContext.Factory[0]);
    }

    /**
     * Creates a new builder generating for a built-in pack bundled with the mod, adding the given data provider
     * factories.
     * <ul>
     *     <li>Data pack path: {@code data/<modId>/datapacks/<path>}</li>
     *     <li>Resource pack path: {@code assets/<modId>/resourcepacks/<path>}</li>
     * </ul>
     * A {@link ModPackMetadataProvider} is added automatically.
     *
     * @param id            the pack id
     * @param packType      the pack type
     * @param dataProviders the data provider factories
     * @return the new builder instance
     */
    public static DataProviderBuilder ofBuiltIn(Identifier id, PackType packType, DataProviderContext.Factory... dataProviders) {
        AbstractDataProviderBuilder builder = new BuiltInDataProviderBuilder(id, packType);
        builder.addProvider((DataProviderContext context) -> new ModPackMetadataProvider(packType, context));
        builder.addProvider(dataProviders);
        builder.registerEventListener();
        return builder;
    }

    @Override
    public <T> DataProviderBuilder addWorldBootstrap(ResourceKey<? extends Registry<T>> key, SingleRegistryBootstrap<T> bootstrap) {
        this.worldRegistryEntries.add(new SingleRegistryEntry<>(key, bootstrap));
        return this;
    }

    @Override
    public DataProviderBuilder addWorldBootstrap(MultiRegistryBootstrap bootstrap) {
        this.worldRegistryEntries.add(new MultiRegistryEntry(bootstrap));
        return this;
    }

    @Override
    public <T> DataProviderBuilder addReloadableBootstrap(ResourceKey<? extends Registry<T>> key, SingleRegistryBootstrap<T> bootstrap) {
        this.reloadableRegistryEntries.add(new SingleRegistryEntry<>(key, bootstrap));
        return this;
    }

    @Override
    public DataProviderBuilder addReloadableBootstrap(MultiRegistryBootstrap bootstrap) {
        this.reloadableRegistryEntries.add(new MultiRegistryEntry(bootstrap));
        return this;
    }

    @Override
    public DataProviderBuilder addGeneratedNamespace(String namespace) {
        this.generatedNamespaces.add(Objects.requireNonNull(namespace, "namespace is null"));
        return this;
    }

    @Override
    public DataProviderBuilder addGeneratedNamespace(String... namespaces) {
        for (String namespace : namespaces) {
            this.addGeneratedNamespace(namespace);
        }

        return this;
    }

    @Override
    public DataProviderBuilder addProvider(DataProviderContext.Factory dataProvider) {
        this.dataProviders.add(Objects.requireNonNull(dataProvider, "data provider is null"));
        return this;
    }

    @Override
    public DataProviderBuilder addProvider(DataProviderContext.Factory... dataProviders) {
        for (DataProviderContext.Factory dataProvider : dataProviders) {
            this.addProvider(dataProvider);
        }

        return this;
    }

    @Override
    public DataProviderBuilder addLootProvider(LootTableSubProvider.Factory provider, ContextKeySet paramSet) {
        Objects.requireNonNull(provider, "loot table sub-provider is null");
        Objects.requireNonNull(paramSet, "context key set is null");
        return this.addLootProvider(provider, BuiltInRegistries.CONTEXT_KEY_SET.wrapAsHolder(paramSet));
    }

    @Override
    public DataProviderBuilder addLootProvider(LootTableSubProvider.Factory provider, Holder<ContextKeySet> paramSet) {
        Objects.requireNonNull(provider, "loot table sub-provider is null");
        Objects.requireNonNull(paramSet, "context key set is null");
        this.lootTableSubProviders.add(new SubProviderEntry((LootTableSubProvider.Context context) -> {
            return ScopedValue.where(DataGenerationScopes.MOD_ID, this.modId).call(() -> provider.create(context));
        }, paramSet));
        return this;
    }

    @Override
    public DataProviderBuilder addAdvancementProvider(AdvancementSubProvider.Factory provider) {
        Objects.requireNonNull(provider, "advancement sub-provider is null");
        return this.addReloadableBootstrap(Registries.ADVANCEMENT, new AdvancementProvider(List.of(provider)));
    }

    @Override
    public DataProviderBuilder addAdvancementProvider(AdvancementSubProvider.Factory... providers) {
        for (AdvancementSubProvider.Factory provider : providers) {
            this.addAdvancementProvider(provider);
        }

        return this;
    }

    @Override
    public DataProviderBuilder addRecipeProvider(BiFunction<BootstrapContext<Recipe<?>>, BootstrapContext<Advancement>, ? extends Runnable> provider) {
        Objects.requireNonNull(provider, "recipe provider is null");
        return this.addReloadableBootstrap(new MultiRegistryBootstrap() {
            @Override
            public Set<ResourceKey<? extends Registry<?>>> requestedRegistries() {
                return Set.of(Registries.RECIPE, Registries.ADVANCEMENT);
            }

            @Override
            public void run(BootstrapGetter registries) {
                ScopedValue.where(DataGenerationScopes.MOD_ID, AbstractDataProviderBuilder.this.modId)
                        .run(() -> provider.apply(registries.get(Registries.RECIPE),
                                registries.get(Registries.ADVANCEMENT)).run());
            }
        });
    }

    /**
     * Creates the pack gatherer responsible for adding providers to the target output.
     *
     * @param event the event
     * @return the pack gatherer targeting the output
     */
    abstract PackGatherer.WithRegistries createPackGatherer(GatherDataEvent event);

    /**
     * Whether registry entries are added to the global registry set via {@link GatherDataRegistryEntriesEvent} instead
     * of being generated into this builder's own pack.
     *
     * @return whether registry entries are gathered globally
     */
    abstract boolean generatesGlobalRegistryEntries();

    private void registerEventListener() {
        if (!ModLoaderEnvironment.INSTANCE.isDataGeneration()) {
            return;
        }

        NeoForgeModContainerHelper.getOptionalModEventBus(this.modId).ifPresent((IEventBus eventBus) -> {
            if (this.generatesGlobalRegistryEntries()) {
                eventBus.addListener((GatherDataRegistryEntriesEvent event) -> {
                    this.addRegistryEntries(event);
                });
            }

            eventBus.addListener((GatherDataEvent.Client event) -> {
                this.addDataProviders(event);
            });
        });
    }

    void addRegistryEntries(GlobalDatapackRegistryGatherer globalGatherer) {
        this.addLootTableProvider();
        if (this.worldRegistryEntries.isEmpty() && this.reloadableRegistryEntries.isEmpty()) {
            return;
        }

        DatapackRegistryGatherer gatherer = this.getDatapackRegistryGatherer(globalGatherer);
        for (RegistryEntry entry : this.worldRegistryEntries) {
            entry.add(gatherer);
        }

        for (RegistryEntry entry : this.reloadableRegistryEntries) {
            entry.add(gatherer);
        }
    }

    private DatapackRegistryGatherer getDatapackRegistryGatherer(GlobalDatapackRegistryGatherer globalGatherer) {
        // This replaces the default mod gatherer for serialization, so the id set is the complete namespace filter.
        // Must include the mod's own namespace, otherwise none of these entries would be written.
        String[] namespaces = Stream.concat(Stream.of(this.modId), this.generatedNamespaces.stream())
                .toArray(String[]::new);
        return globalGatherer.gatherFor(namespaces[0], Arrays.copyOfRange(namespaces, 1, namespaces.length));
    }

    private void addLootTableProvider() {
        if (this.lootTableSubProviders.isEmpty()) {
            return;
        }

        // Accumulated loot table sub-providers are materialized into a single loot table provider right before the
        // reloadable layer is built, so they share one random sequence collision map.
        List<LootTableProvider.SubProviderEntry> providers = this.lootTableSubProviders.stream()
                .map(SubProviderEntry::repack)
                .toList();
        this.addReloadableBootstrap(Registries.LOOT_TABLE, new LootTableProvider(Set.of(), providers));
    }

    private void addDataProviders(GatherDataEvent event) {
        PackGatherer.WithRegistries packGatherer = this.createPackGatherer(event);

        for (DataProviderContext.Factory dataProvider : this.dataProviders) {
            packGatherer.addProvider((PackOutput packOutput) -> {
                return dataProvider.apply(new EventBackedDataProviderContext(event,
                        packOutput.withModId(this.modId),
                        packGatherer));
            });
        }
    }

    private sealed interface RegistryEntry {
        void add(DatapackRegistryGatherer gatherer);
    }

    private record SingleRegistryEntry<T>(ResourceKey<? extends Registry<T>> key,
                                          SingleRegistryBootstrap<T> bootstrap) implements RegistryEntry {
        @Override
        public void add(DatapackRegistryGatherer gatherer) {
            gatherer.add(this.key, this.bootstrap);
        }
    }

    private record MultiRegistryEntry(MultiRegistryBootstrap bootstrap) implements RegistryEntry {
        @Override
        public void add(DatapackRegistryGatherer gatherer) {
            gatherer.add(this.bootstrap);
        }
    }

    private record SubProviderEntry(LootTableSubProvider.Factory bootstrap, Holder<ContextKeySet> paramSet) {
        public LootTableProvider.SubProviderEntry repack() {
            return new LootTableProvider.SubProviderEntry(this.bootstrap(), this.paramSet().value());
        }
    }

    private static final class RootDataProviderBuilder extends AbstractDataProviderBuilder {

        RootDataProviderBuilder(String modId) {
            super(modId);
        }

        @Override
        PackGatherer.WithRegistries createPackGatherer(GatherDataEvent event) {
            return event;
        }

        @Override
        boolean generatesGlobalRegistryEntries() {
            return true;
        }
    }

    private static final class BuiltInDataProviderBuilder extends AbstractDataProviderBuilder {
        private final Identifier packId;
        private final PackType packType;

        BuiltInDataProviderBuilder(Identifier id, PackType packType) {
            super(Objects.requireNonNull(id, "pack id is null").getNamespace());
            this.packId = id;
            this.packType = Objects.requireNonNull(packType, "pack type is null");
        }

        @Override
        PackGatherer.WithRegistries createPackGatherer(GatherDataEvent event) {
            return event.subpack(this.getOutputFolder().toString(), this::addRegistryEntries);
        }

        private Path getOutputFolder() {
            return Path.of(this.packType.getDirectory(),
                    this.packId.getNamespace(),
                    PackResourcesHelper.getBuiltInDomain(this.packType),
                    this.packId.getPath());
        }

        @Override
        boolean generatesGlobalRegistryEntries() {
            return false;
        }
    }
}
