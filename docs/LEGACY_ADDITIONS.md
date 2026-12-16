# Legacy (1.12.2) Additions Triage

Diff of `legacy` branch vs 1.7.10 original + current rewrite. Verdicts:
port-as-is / finish / cut-with-reason. Arbiter: pinned sources
(`/tmp/tc1710`, `origin/legacy`).

## Port as-is

- **World wind** (`capabilities/WorldWind.java`,
  `capabilities/CapabilityWorldWind.java`, `save/TCDimensionSaveData.java`,
  `event/TCEvents.java` wind tick, `tile/TileWindMill.java` consumer).
  Complete upstream: per-dimension persisted strength, random-walk every
  128 ticks, windmill generates `wind * 1` FE per 10 ticks.
  Modern form: `SavedData` (`TCWorldWind`), `LevelTickEvent` hook; the
  world capability wrapper is cut (sole consumer reads the data directly).
  Manifest: `parity:behavior:world_wind`.

## Finish

- None. The one half-built framework (JSON addons, below) cannot be
  finished by porting; it needs a fresh NeoForge design, out of scope.

## Cut with reason

- **JSON addon trains** (`api/TraincraftAddonLoader.java`,
  `api/WrapperRollingStock.java`, `api/WrapperSteamTrain.java`,
  `api/IWrapperAddon.java`, JTMT loading in `api/TCUtil.java`,
  `renderer/TraincraftModel.java`): incomplete upstream — `createItem()`
  returns null, diesel/electric types are `// todo` stubs — and built on
  Forge registry reflection with no NeoForge equivalent (registries
  freeze before datapacks load). Needs a fresh design (generic entity
  pool + datapack stats), not a port. Deferred past this release.
- **Compat manager** (`compat/CompatibilityManager.java`,
  `compat/ITraincraftCompatibility.java`,
  `compat/commoncapabilities/`, `api/ITemperatureSupplier.java`,
  `api/GenericTemperature.java`): sole consumer is the CommonCapabilities
  mod, dead on modern versions. Interop is covered by `TCapabilities`.
- **Entity packets** (`network/TCEntityPackets.java`,
  `network/PacketTraincraftEntity.java`, `network/EnumKeyEvent.java`):
  covered by the `TCPackets` superset (key/mtc/mtc-info/jukebox/lantern/
  recipe-book payloads).
- **Units / TCUtil** (`api/Units.java`, `api/TCUtil.java`): `kmhToMs`
  covered by `getSpeedKmh`; model loading covered by the TMT pipeline.
- **Rolling-stock renderer** (`renderer/RendererRollingStock.java`,
  `renderer/TraincraftModel.java`, `entity/.../ModelSteamSmall.java`):
  covered by `TCStockRenderer` + baked TMT assets.
- **GUI routing** (`network/GuiHandler.java`, `GuideGui.java`, `Gui*`):
  covered by menu/screen pairs.
- **Worldgen** (`WorldGenWorld.java`, `OreHandler.java`,
  `RetrogenHandler.java`): covered by `TCWorldGen`/`TCRetrogen`.
- **Legacy content** (40 items, 17 blocks, 0 active entities): strict
  subset of current registries, verified by registry-name diff.
