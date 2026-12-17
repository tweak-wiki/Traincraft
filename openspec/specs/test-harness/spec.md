# Test Harness

## Purpose

Define the automated framework that proves the mod works. "Complete" means
the harness is green and every manifest row maps to an automated test.
No vibes, no manual playthrough as a gate.

## Requirements

### Requirement: Layer 0 asset validation

The project SHALL provide plain-JUnit tests (no game boot, seconds to run)
that validate every file-backed asset:

- every registered block/item/entity/fluid/armor has an `en_us.json` key
- every block has a blockstate JSON; every block/item has a model JSON
- every recipe JSON parses and references only registered items/blocks/fluids
- every manifest-listed texture file exists on disk
- every `sounds.json` entry resolves to an existing `.ogg` by literal
  runtime path (`assets/traincraft/<name>.ogg`), and every registered
  sound event has an entry (see Requirement: Sound resolution)

#### Scenario: Missing lang key fails the build

- WHEN a registered item lacks its lang key
- THEN `mise run test` fails naming the item and the missing key

#### Scenario: Dangling recipe reference fails the build

- WHEN a recipe JSON references an unregistered item id
- THEN `mise run test` fails naming the recipe file and the bad id

### Requirement: Layer 1 GameTest suite

The project SHALL provide a headless GameTest suite covering every behavioral
manifest row, runnable via a `gameTestServer` ModDevGradle run. Minimum
coverage (grows with the manifest):

- steam loco: throttle moves, no fuel means no acceleration, whistle
  interaction fires, water bucket/canister refill, coal burn
- diesel loco: moves only with diesel/refined fuel, fuel drains while moving
- coupling: connector links two stock, spring holds distance, links survive
  save/load, links break past 6 blocks
- freight cart: sneak + empty-hand opens 27 slots, contents drop on death
- rails: steel 1.5x / copper 1.2x multipliers applied to TC stock
- curves: Track Layer two-click placement creates ridable curve, carts follow
  tangent, sneak+click removes whole curve, endpoints < 3 blocks rejected
- distillery: processes inputs to fluid, fills canisters/buckets from tank
- train workbench: 3x3 positional recipe gives preview and consumes inputs
- every ported stock: spawns, mounts, moves under throttle (generated per row)

#### Scenario: Headless run is decisive

- WHEN `mise run gametest` finishes
- THEN the exit code is 0 iff every required GameTest passed, non-zero otherwise

### Requirement: Strict manifest-to-test mapping

Every row of `docs/COMPLETION.md` SHALL link to at least one automated test
(Layer 0 or Layer 1). Renderer visuals are the SOLE exception: each stock's
rendered appearance is verified by human eyeball against legacy reference
and recorded as `eyeball: PASS <date> <initials>` on its manifest row.

#### Scenario: Unmapped row blocks completion

- WHEN a manifest row has no test link and is not renderer-eyeball-only
- THEN the validator fails naming the row

### Requirement: Sound resolution

Audio was deferred for 5.0.0 and reintroduced by full-parity task 18. Every
`sounds.json` file entry SHALL resolve by literal runtime path
(`assets/traincraft/<name>.ogg` — the name in the entry is the path, no
prefix is implied by the test), every `TCSounds` registration SHALL have a
`sounds.json` entry, and the sound table SHALL reference only registered
events. Whistle/interaction *behavior* stays tested at the registry level
(`AudioGameTests`); file resolution is Layer 0's job, because GameTests run
server-side and cannot see missing client files.

#### Scenario: Broken path fails the build

- WHEN a `sounds.json` name does not resolve to an existing `.ogg`
- THEN Layer 0 fails naming the event and the unresolved path

### Requirement: CI gate

`mise run check` (Layer 0 + Layer 1 + full build) SHALL be the release gate:
a 5.0.0 tag with any red layer is not shippable. CI runs the same mise tasks
as local development.

#### Scenario: Red suite blocks release

- WHEN any Layer 0 or Layer 1 test fails on a release candidate
- THEN the release workflow fails before publishing artifacts
