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

## Current state (alpha3 in dev, HEAD `966af042`)

- 91 Java files in `src/main/java`, packages under `traincraft.*`
- 22 blocks, ~77 items, 14 armor pieces, 3 fluids, 13 block entities, 5 entities
- Drivable stock (W/S throttle, fuel gating), coupling physics with NBT-persistent
  links, freight chest, steel/copper rails with speed multipliers, Bezier curved
  track + Track Layer tool, 75 recipe JSONs, JEI categories, guide book, FE energy
- Zero tests. Zero `.ogg` files. `gradle.properties` still says `alpha2`.
- `models/`: 219 legacy `Model*.java` (TurboModelThingy) + `blocks/` subdir.
  `raw_models/`: 132 `.mtb` Modelling Toolbox sources. All unreferenced by `src`.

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
