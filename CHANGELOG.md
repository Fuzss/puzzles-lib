# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [v26.4.6-mc26.4.x] - 2026-12-20

### Fixed

- Re-generate in-game config screen translations

## [v26.4.5-mc26.4.x] - 2026-12-20

### Changed

- Update to Minecraft 26.4.1

## [v26.4.4-mc26.4.x] - 2026-12-18

### Added

- Return `RegistryManager::bootstrap` for creating empty tags in a registry for data generation

## [v26.4.3-mc26.4.x] - 2026-12-18

### Added

- Add `TooltipBuilder::positioner` overload accepting `ClientTooltipPositioner`

### Changed

- Use translation keys for all custom configuration screen components
- Set translation keys on all config builder categories and entries
- Disable tab navigation inside `AbstractMenuSelectionList`
- Widen `RenderPipelines::finishDynamicPipeline` methods

### Fixed

- Add `ValueSerializationHelper::save` and `load` overloads for `HolderGetter.Provider` and deprecate the old ones
- Prevent valid config translations from being replaced with empty placeholder strings

## [v26.4.2-mc26.4.x] - 2026-12-14

### Added

- Add `BuiltInContentContext` and `BuiltInClientContentContext` for registering content to built-in registries
- Widen some new `AbstractContainerScreen` methods

## [v26.4.1-mc26.4.x] - 2026-12-13

### Changed

- Update for NeoForge 26.4.0.24-beta
- Move `common.api.init.v3` to `v4`

### Removed

- Remove `TransformingForwardingList`

## [v26.4.0-mc26.4.x] - 2026-12-12

### Added

- Add `ClientRegistryManager` for registering to client registries
- Add `BuiltInClientRegistryFactory` and `ClientGameRegistriesContext` for creating new client registries
- Split `ParticleGroupsContext` from the old `ParticleProvidersContext` for registering particle groups

### Changed

- Update to Minecraft 26.4.x
- Rename `GuiLayersContext` to `HudLayersContext` and adapt it to the new HUD layer API
- Rework `RegistryFactory` into `BuiltInRegistryFactory` for creating built-in registries
- Rework `RegistryManager` around `BuiltInRegistrar`, renaming `makeKey` to `id` and `makeResourceKey` to `key`
- Rework `RegistryManager::registerArgumentType` around the new `SerializableArgument` API
- Rework `TooltipBuilder` around vanilla widget tooltip properties, adding item tooltip support
- Rework `RenderPipelinesContext` for the new render pipeline API
- Rework `DataProviderBuilder` for NeoForge's new registry gathering events, adding
  `DataProviderBuilder::addGeneratedNamespace`
- Update `ScreenEvents` callbacks by removing mouse position and partial tick arguments
- Migrate biome selectors and transformers to `RegistryAccess`
- Update `GameplayContentContext` to use the new `FLAMMABLE` data map on NeoForge
- Generate config screen translations via a separate language provider instead of hardcoding them
- Allow `LookupHelper` to resolve client registries

### Removed

- Remove `RenderGuiEvents` in favor of `HudLayersContext`
- Remove `EntityRenderersContext`, `BlockEntityRenderersContext`, `MenuScreensContext` and `ParticleProvidersContext`
  in favor of `ClientRegistryManager`
- Remove `ItemModelsContext`
- Remove `TagFactory` while moving its helpers to `ContentRegistrationHelper`
- Remove `DataPackReloadListenersContext`
- Remove `ShapesHelper`, `NbtSerializable`, `MutableSoundType`, `HolderBackedSoundType` and `ListBackedContainer`
- Remove `FabricEventFactory` in favor of Fabric API's `EventFactory`
- Remove remaining deprecated methods from `DataProviderBuilder`, `DataProviderContext`, `BlockSetFamily` and
  `ContainerMenuHelper`
