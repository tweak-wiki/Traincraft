# Mod Completion (5.0.0)

## Purpose

The manifest-driven definition of done for 5.0.0 stable: full 1.7.10 stock
catalogue on the rewritten NeoForge 1.21.1 foundation, proven by the harness.

## Requirements

### Requirement: Living completion manifest

`docs/COMPLETION.md` SHALL be the single source of truth for all remaining
scope. Each row: content id, type (block/item/entity/fluid/recipe/armor),
`release` (`5.0.0` or `parity`), status, linked test(s), eyeball sign-off
where applicable. Layer 0 validation reads this file; a row without a test
link fails the build (test-harness: Strict manifest-to-test mapping).

#### Scenario: Scope question has one answer

- WHEN anyone asks "is X in release R"
- THEN the answer is its manifest row filtered by `release=R`, and "no row"
  means "not in R"

### Requirement: Foundation cleanup first

Before catalogue porting starts, the rewrite SHALL be brought to a clean
baseline, all covered by new tests:

- delete the 4 dead `traincraft/tile/` stubs shadowing `traincraft/blocks.*`
- remove sound (test-harness: Sound deferral)
- finish the 2 guide-book placeholder entries or cut them from the manifest
- sync docs: `gradle.properties` to `5.0.0-alpha3`, `Content.md`,
  `VERSIONING.md`, `Roadmap.md` reflect shipped reality
- replace the 5 stub entity renderers (current ones draw no geometry —
  see `LocomotiveSteamSmallRenderer`) with real baked models

#### Scenario: Baseline is green

- WHEN foundation cleanup lands
- THEN `mise run check` passes on the existing 5 entities and 22 blocks

### Requirement: Stock inventory

`models/` (219 files) mixes locos, tenders, bogies, and parts, so a
`docs/STOCK_INVENTORY.md` SHALL map every legacy model file to exactly one
of: port-as-stock, port-as-part (bogie/tender of stock X), or cut-with-reason.
`raw_models/` (132 `.mtb`) is geometry reference only. The manifest's entity
section is generated from this inventory — no stock without an inventory row.

#### Scenario: Catalogue size is known before porting

- WHEN the inventory lands
- THEN the exact 5.0.0 stock count is known and each stock has a named
  texture + model source

### Requirement: Per-stock port slice

Each stock SHALL land as one complete slice — no partial stock in `master`:

1. baked model (converter-script quads per `docs/MODEL_PIPELINE.md`) from the TMT source
2. texture placed under `assets/traincraft/textures/trains/`
3. entity class extending the right base (`LocomotiveSteam` /
   `LocomotiveDiesel` / cart), renderer + registration + spawn egg
4. recipe JSON + lang keys + JEI visibility
5. GameTests: spawn, mount, throttle-move; registry-wide suites that fail
   naming the stock satisfy this; eyeball sign-off on manifest row

#### Scenario: Partial stock cannot merge

- WHEN a stock lacks any slice item (e.g. no recipe, no test)
- THEN Layer 0/1 validation fails naming the stock and the missing item

### Requirement: Model conversion pipeline

A documented, pinned pipeline (mise task `convert-model` if scripted) SHALL
convert TMT geometry to 1.21 baked models. Known risks to resolve in a spike
BEFORE bulk porting: `ModelRendererTurbo` trapezoids/cylinders have no
`CubeListBuilder` equivalent; per-stock color variants (`getColorAsString`
textures) need a modern equivalent (skin system or variant textures).

#### Scenario: Spike de-risks bulk work

- WHEN the spike converts 3 representative models (box-only, trapezoid-heavy,
  color-variant) to rendered 1.21 models
- THEN the per-stock effort is known and bulk porting may start

### Requirement: Electric stock without overhead lines

Catalogue electric locos SHALL ship in 5.0.0 powered by internal energy
storage (battery-like, charged via existing FE blocks). Overhead catenary
lines are explicitly post-5.0.0.

#### Scenario: Electric loco is testable without lines

- WHEN a GameTest charges an electric loco from a battery block
- THEN the loco moves; no catenary block exists or is required

### Requirement: Post-5.0.0 parity backlog

MTC networking, PDM, zeppelins, rotative digger, advancements, runtime config,
overhead lines, and audio are NOT in 5.0.0. Each SHALL have tracking rows in
the manifest marked `release=parity` (change `full-parity`), so 5.0.0 scope
stays closed while full-completion scope stays visible. Additions unique to
the 1.12.2 version are tracked separately as `release=extended` (change
`legacy-additions`) and sequenced after full parity.

#### Scenario: Scope stays closed

- WHEN a change proposes MTC/advancements/config UI for 5.0.0
- THEN it is rejected with a pointer to its `release=parity` manifest row

### Requirement: 5.0.0 acceptance

5.0.0 is shippable iff ALL hold: every `release=5.0.0` manifest row green-mapped,
`mise run check` green on a clean checkout, every stock eyeball-signed, README +
guide book describe final controls/content, CurseForge/Modrinth metadata
drafted. `release=parity` and `release=extended` rows are explicitly excluded
from this gate.

#### Scenario: Release verdict in one command

- WHEN `mise run check` passes on a clean checkout with all 5.0.0 rows mapped
- THEN 5.0.0 may be tagged

### Requirement: Full-completion parity target

The mod is fully complete iff it holds exact 1:1 parity with the original:
every original block/item/entity/fluid/recipe/armor/sound/system present and
behaving as the original, enumerated in `docs/PARITY_INVENTORY.md` from the
source pinned in `docs/PARITY_SOURCE.md`. Each unavoidable deviation (1.7.10
quirk vs 1.21 API) SHALL be recorded on its manifest row with reasoning.
Parity rows follow the same strict rule: automated test per row, eyeball for
visuals. Full completion is accepted when EVERY `release=5.0.0` and
`release=parity` row is green and `mise run check` passes on a clean checkout.
`release=extended` rows are excluded from this gate.

#### Scenario: Parity gap blocks full completion

- WHEN any `release=parity` row lacks its test link or fails
- THEN the mod is not fully complete, however green the 5.0.0 rows are

### Requirement: Extended endpoint (1.12.2 additions)

The final endpoint above full completion: every addition unique to the
incomplete 1.12.2 version (legacy-branch content absent from the original),
enumerated by diffing the `legacy` branch against the parity inventory in
`docs/LEGACY_ADDITIONS.md`. Sequenced STRICTLY after full parity — no
extended work merges before full completion is accepted. Same strict rule per
row. Extended completion is accepted when EVERY manifest row (5.0.0 + parity
+ extended) is green and `mise run check` passes on a clean checkout.

#### Scenario: Premature extended work rejected

- WHEN a change proposes `release=extended` content before full completion is accepted
- THEN it is rejected with a pointer to the full-parity acceptance gate

#### Scenario: Extended gap blocks final endpoint

- WHEN any `release=extended` row lacks its test link or fails
- THEN the final endpoint is not reached, however green the earlier rows are
