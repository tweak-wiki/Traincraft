# Traincraft — OpenSpec Project Context

Full rewrite (not a port) of the Traincraft Minecraft mod for modern Minecraft.
Legacy 1.12.2 code lives on the `legacy` branch. The 1.7.10 catalogue
(`models/`, `raw_models/`) is the content source for rolling stock.

## Stack

- Minecraft 1.21.1, NeoForge 21.1.2, Java 21, ModDevGradle 2.0.141
- JEI API 19.5.0.59 (compileOnly) + runtime jar
- Parchment mappings 2024.06.23
- Toolchain manager: mise (`mise.toml` pins `java = "21"`)
- Tests: vanilla GameTest (in-game) + plain JUnit (asset/data validation)

## Current state (5.2.26; local commits ahead of origin — push pending workflow-scope token)
## Current state (5.2.27; local commits ahead of origin — push pending workflow-scope token)

- 406 Java files in `src/main/java`, packages under `traincraft.*`
- 48 blocks, ~261 items, 14 armor pieces, 3 fluids, 23 block entities, 188 entities
- Full 1.7.10 catalogue ported as TMT models + skins (186 manifest entity rows,
  eyeball-SIGNED); drivable stock (W/S throttle, fuel gating), coupling physics
  with NBT-persistent links, freight chest, steel/copper rails with speed
  multipliers, Bezier curved track + legacy tc_rail template system (master/gag
  cells, BER strip rendering) + Track Layer tool, special tracks, MTC/PDM,
  zeppelins, rotative digger, wind; 296 checked manifest rows in
  `docs/COMPLETION.md`; JEI categories, guide book, FE energy
- Tests: Layer 0 JUnit (`AssetValidationTest` + 2 more) + 120 GameTests
  (42 files), all green via `mise run check`; headless client click-through in
  `tools/client-smoke.sh`. 34 `.ogg` sound files under `assets/traincraft/sounds/`.
- `gradle.properties` `modVersion` is the single version source (5.2.26); releases
- `gradle.properties` `modVersion` is the single version source (5.2.27); releases
  ship as a 5.1.x patch train (no `v5.0.0` tag was ever cut — see VERSIONING.md).
- `models/`: 219 legacy `Model*.java` (TurboModelThingy) + `blocks/` subdir.
  `raw_models/`: 132 `.mtb` Modelling Toolbox sources. Reference only; the
  shipped geometry lives in `src/main/resources/assets/traincraft/tmt/`.

## Conventions

- Smallest complete diff wins. No abstraction for later, no second convention.
- Every behavior change ships with its test in the same change.
- `mise run <task>` is the only documented way to build/test/run; raw
  `./gradlew` invocations are an implementation detail of tasks.
- CI must run the exact same mise tasks a developer runs locally.

## Glossary

- **stock**: one rolling-stock unit (locomotive, tender, freight/passenger cart).
- **original**: Traincraft for 1.7.10, latest release lineage (confirmed parity target).
- **manifest**: `docs/COMPLETION.md`, the machine-checked scope list; every row carries `release` = `5.0.0`, `parity`, or `extended`.
- **harness**: Layer 0 JUnit asset validation + Layer 1 GameTest suite + CI gate.
- **eyeball**: the only allowed manual check — visual renderer inspection.
- **parity**: exact 1:1 feature correspondence with the original (fully complete).
- **extended**: parity plus every addition unique to the incomplete 1.12.2 version (final endpoint).
