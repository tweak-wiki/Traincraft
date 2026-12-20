# Changelog















## 5.2.29

### Fixed
- Shipped TMT model assets: clamped 338 out-of-range UV vertices to [0,1]
  (atlas-overflow sampling on 29 models) and dropped 207 exact-duplicate
  quads (coincident-face z-fighting, worst: MILW H1044 body shell).
  Legacy converter inputs unchanged; re-audit of all 192 shipped models
  now reports zero UV-overflow and zero duplicate quads.

## 5.2.28

### Fixed
- Canisters now expose an `IFluidHandlerItem` capability (new
  `CanisterFluidHandler`): tank menus, pipes, and other mods can fill/drain
  them through `FluidUtil` instead of the transfer being silently skipped.
  SIMULATE never mutates; EXECUTE delegates to the existing component-backed
  store. Covered by a new GameTest.
- Rolling stock now claims a seat in `addPassenger`, so vanilla/other-code
  mount paths (commands, remount) no longer leave every seat free.

## 5.2.27

### Fixed
- `tools/gen_stock.py`: unknown superclass in `stock_data.json` now fails
  generation loudly instead of silently generating a cart-package entity;
  `rows` is int-cast before interpolation into generated Java; dead
  `insert_method_level` helper removed. Tooling only.
- `tools/convert_model.py`: `strip_ifs` now also strips flat `else` blocks
  (previously scanned as unconditional code); unrecognized `gl*` calls in
  render bodies warn instead of being silently skipped. Tooling only.

## 5.2.26

### Fixed
- `tools/gen_stock.py` collision guards were bare `assert`s (stripped
  under `python -O`, silently overwriting classes on idents/eids
  collisions). They now raise unconditionally. Tooling only.



## 5.2.25

### Fixed
- `TCSoundTable` resolved every sound holder eagerly in its static
  initializer; touching the class before registry bake would throw
  and permanently poison it. The table now initializes lazily via a
  holder class on first lookup.
- Generated (and hand-written) rolling-stock classes returned their
  shared static `OFFSET`/`ROTATION`/`SCALE` arrays directly, so any
  caller mutating the result would corrupt the pose of every
  instance. Getters now return clones (generator template +
  regeneration + the four hand-written classes).

## 5.2.24

### Fixed
- Read-only MTC grabbers (destination/MTC info sensors) treated a
  train under MTC override as absent — the shared `locosIn` helper
  filtered override trains for every caller, so sensor presence and
  redstone dropped while the train was physically on the sensor.
  Grabbers now include override trains; writer tiles still exclude
  them.
- The MTC info grabber re-synced its full block-entity data to all
  tracking clients every tick while a train was parked on it. It now
  syncs only on presence transitions or when the reported
  level/ID/name/type actually change, matching the destination
  grabber.
## 5.2.23

### Fixed
- `tools/gen_stock.py` regeneration drift (tooling only, no runtime
  change): the generator now emits `implements IPassenger` for the
  passenger family plus the eight legacy cart classes that carried
  it upstream (previously dropped on regen, breaking the passenger
  detector), emits the lava tank's fluid validator, and no longer
  rewrites `TCapabilities.java` (capabilities register via the
  committed loop). Regeneration is now idempotent.
## 5.2.22

### Fixed
- Coupling setters left stale back-references when re-linking
  (A→B then A→C left B.previous pointing at A, corrupting later
  unlink/coupling physics). `setNextRollingStock` /
  `setPreviousRollingStock` now detach the old partner's
  back-reference, without disturbing a just-established reciprocal
  pair.
- Rolling stock placed from a spawn egg now records the placing
  player as owner (previously owner was never set for egg-placed
  stock, so admin attribution always reported unknown).
## 5.2.21

### Fixed
- The distillery's orientable model (distinct front face) had no
  facing property, placement facing, or blockstate variants, so its
  front always faced the same world direction. It now has
  `HORIZONTAL_FACING` with placement/rotation/mirror support and
  per-facing blockstate variants (existing placed distilleries keep
  their tile contents; their orientation resets to north).
## 5.2.20

### Fixed
- Signal brake box shared one velocity snapshot across all carts:
  only the first cart scanned while red was remembered, and on green
  only one cart got its speed back (with a stale snapshot possibly
  applied to a different cart). Signals now snapshot per cart
  (persisted across reload) and restore each held cart's own speed.
- Battery energy changes via the capability never marked the tile
  dirty, so accepted/extracted energy could be lost on chunk unload.
  Transfers now mark the battery changed.
- Dead config toggles: `ENABLE_CHUNK_LOADING`, `DISABLE_JEI_RECIPES`,
  `ALLOW_ATO_ON_STEAMERS`, and `DISABLE_TRAIN_WORKBENCH` are now
  actually read (chunk activator, JEI recipe registration, ATO card
  install on steamers, workbench use). Seven keys that did nothing
  and cannot be honored (`ENABLE_COPPER_SPAWN`,
  `ENABLE_FUEL_ORES_SPAWN` — biome modifiers have no config
  condition; `ENABLE_TENDERS`, `ENABLE_TRACKS_BUILDER`,
  `SHOW_POSSIBLE_TRAINS_COLORS_IN_CHAT`, `TRAINCRAFT_VILLAGER_ID`,
  `MOVEMENT_PACKET_FREQUENCY`) were removed from the config.
## 5.2.19

### Fixed
- Oil, refined fuel, and diesel could never exist as placed fluids:
  no `LiquidBlock` was registered for any of them and the fluid
  properties were never linked to a block, so the flowing variants,
  flow settings, and still/flowing textures were unreachable and the
  canister's liquid-scoop path could never succeed for Traincraft
  fluids. The three fluids now have liquid blocks (no BlockItem,
  vanilla pattern), `.block()` linkage, client fluid extensions
  using the bundled still/flowing textures, and bucket items — so
  fluids can be placed, flow, be scooped with buckets, and be picked
  up with canisters like vanilla liquids.
## 5.2.18

### Fixed
- The 44-ton switcher's default skin flipped randomly between Black
  and Cyan across game launches: its two skins were registered via
  `Map.of(...)`, whose iteration order is unspecified (and
  randomized per JVM), copied into a LinkedHashMap. Skins are now
  inserted in explicit order (Black first), matching
  `LocomotiveSteamSmall`.
## 5.2.17

### Fixed
- Coupling could close a ring in the same consist: linking a train's
  tail back to its head passed the immediate-neighbour guards and
  persisted a next/previous cycle. `canLinkToAnotherRollingStock`
  now also rejects same-consist links (bounded previous-chain walk
  in `AbstractRollingStock.inSameConsist`), in the generator template
  (`tools/gen_stock.py`), all 182 generated classes, and the
  hand-written overrides (tender, liquid tank, catalogue cart,
  44-ton, steam small).
- Generated `canLinkToAnotherRollingStock` unconditionally returned
  true while `linkTo...` silently no-opped on occupied couplers, so
  the connector burned durability and reported success without
  linking. Generated `canLink` now mirrors the link guards (null /
  self / occupied / same-consist), `linkTo...` delegates to it, and
  the connector verifies the link actually took effect before
  consuming the item or reporting success. The connector also no
  longer demands the reverse couplers be free, so extending a train
  at its tail works.
- Note: `tools/gen_stock.py` regeneration currently drifts in two
  unrelated places (it drops `implements IPassenger`, which the
  passenger detector needs, and rewrites the capability loop to an
  explicit list); this change was applied surgically instead. Fix
  the generator before the next full regen.
## 5.2.16

### Fixed
- PRIVATE/SEATS_ONLY rolling stock could be click-fuelled and
  relinked by non-owners: mounting, GUI access, and ATO/wireless
  installs checked the restriction, but the steam/diesel/electric
  fuel handlers, tender water refill, and the connector item did
  not. All click handlers now delegate past the restriction check,
  and the connector requires ownership rights on both stocks being
  linked (and refuses to save a restricted stock).
## 5.2.15

### Fixed
- Station track (`track_station`) stopped holding carts after the
  first one left without a release: `tickStation` returned early
  when no cart was present without clearing `lockedCart`, so the
  stale UUID blocked locking every later cart. It now clears the
  lock when the tile is empty, matching the holding track.
## 5.2.14

### Fixed
- The Track Layer had no maximum curve length: selecting endpoints
  far apart (the start anchor persists on the item, so teleporting
  between clicks works) force-generated every chunk along the curve
  corridor in a single click. Curves are now capped at 256 blocks
  between endpoints, with a message when exceeded.
## 5.2.13

### Fixed
- A curved rail whose saved curve NBT is partial or corrupt (e.g. a
  curve built incrementally with `/data modify`, or damaged world
  data) threw `IllegalArgumentException` out of block-entity loading.
  The tile now keeps the raw curve tag verbatim, stays inert (no
  curve following/rendering) until the data parses, and preserves the
  tag on save — so incrementally-built curves accumulate correctly
  instead of failing on the first coordinate.
## 5.2.12

### Fixed
- `locomotive_diesel_folm_1_b` was completely silent (no horn, engine,
  or run sounds): the generated sound table had no entry for the
  variant, and stock without an entry is silent by design. It now
  uses the same sound set as `locomotive_diesel_folm_1`.
## 5.2.11

### Fixed
- Worn armor rendered with missing textures for all four sets: the
  materials look up `textures/models/armor/<set>_layer_1.png` (and
  `_layer_2`/`_overlay` variants), but only legacy per-piece files
  existed. Layer atlases are now composited from the legacy art
  (general = hat + jacket union for layer 1, overalls as layer 2).
- Driver/ticketman armor could not be dyed: the materials were not
  dyeable layers, the pieces were absent from the `minecraft:dyeable`
  item tag (so vanilla's armordye recipe and renderer tint ignored
  them), and no inventory `ItemColor` was registered. The grayscale
  base textures are designed for tinting; dyeing now works worn and
  in inventory, with the legacy overlay detail drawn untinted.
- No block had a mineable tag, so correct tools (pickaxe/axe/shovel)
  gave no mining-speed bonus on any Traincraft block. All 48 blocks
  are now tagged by their template material.
## 5.2.10

### Fixed
- JEI recipe category pages for the assembly table, distillery, and
  train workbench drew their backgrounds from three GUI texture files
  that do not exist (`assembly_table_jei.png`, `distillery_jei.png`,
  `train_workbench_jei.png`) — with JEI installed the category
  backgrounds rendered as missing textures. The categories now use
  the blocks' actual screen textures.
## 5.2.9

### Fixed
- 48 stock types (all carts/passenger cars) exposed no item/fluid
  ENTITY capabilities — hoppers and pipes could not access their cargo
  despite the spec requiring every holder to be capability-exposed.
  Entity registrations are now generated by looping all registered
  entity types (446-line explicit list replaced by ~15 lines; coverage
  140 → 188 types).

## 5.2.8

### Fixed
- PRIVATE/SEATS_ONLY rolling stock could be mounted by non-owners via
  `/ride`, other mods, or any path that calls `startRiding` directly:
  the restriction was only checked in the right-click interact path.
  `canAddPassenger` now enforces it for players on every mount path.

## 5.2.7

### Fixed
- Assembly Table window title showed the raw translation key
  (`block.traincraft.assembly_table_1`): the display name built the key
  with a numeric tier suffix while the lang file uses roman numerals
  (`assembly_table_i`). Tier suffix mapping corrected.

## 5.2.6

### Fixed
- Electric locomotives rebuilt their registry-name string and re-looked-up
  the drain table every moving tick; the drain value is now cached per
  entity (same pattern as the sound-set cache).

## 5.2.5

### Fixed
- **Retrogen doubled ore in newly generated chunks**: freshly generated
  chunks already carry placed-feature veins, but the retrogen queue also
  backfilled them. Only pre-existing chunks (loaded with saved data) are
  now queued.
- **Retrogen flag lost queued chunks**: the done-flag was written on every
  chunk save, so a restart during the 4-chunks/tick backlog permanently
  skipped unprocessed chunks. Chunks still in the queue are no longer
  flagged, and queue entries are deduplicated.
- Retrogen veins no longer force-load neighboring chunks while wandering.

### Removed
- Dead `ItemChunkLoaderActivator.getLoadedChunks()` API (no callers).

## 5.2.4

### Fixed
- **Zeppelins flew free on empty tanks**: altitude/thrust checked fuel only
  at key-press time, so once fuel hit zero mid-climb the altitude machine
  kept climbing (and hover held position) forever. Thrust and climb now
  require fuel every tick; at zero fuel the zeppelin sinks.
- **Holding/station tracks could permanently freeze the wrong cart**: a
  second cart entering the box overwrote the lock (and its saved speed),
  leaving the first cart at zero velocity forever. Locks now stick to
  the first cart; only the locked cart is held/released.
- **Canister pickup consumed fluid sources in Creative** (vanilla buckets
  don't). Sources are now preserved in Creative mode.
- Energy tracks queried entities every tick even when empty; scan is now
  skipped while charge is zero.

## 5.2.3

### Fixed
- Signal brake scan ran an entity query every tick per signal (perf-pass
  had claimed staggering but the code still scanned per-tick). Scans now
  run every 10th tick (position-offset) with the brake factor compounded
  (0.85^10) so braking strength is unchanged.

## 5.2.2

### Fixed
- **Couplings never broke**: past 6 blocks the spring simply skipped, so a
  stale far link stayed armed forever (and could spring back to life if
  the trains later re-approached). Links now break both sides past
  6 blocks, per spec.
- **Connector could link trains across the world**: saved stock is now
  stored as a UUID (was a session-scoped entity id that could resolve to
  the wrong entity after restart), and linking is rejected when the two
  stocks are more than 6 blocks apart.
- **Track Layer left half-laid orphan curves** when the path hit an
  obstruction midway: placement now validates the whole path first and
  lays nothing if blocked.

## 5.2.1

### Fixed
- Diesel locomotive click-refuel could void canister fuel: it drained the
  full requested transfer regardless of how much the tank accepted. It now
  drains only the accepted amount (same as the auto-drain tick path and
  the steam locomotive's water refill).

## 5.2.0 — Final release

### Fixed
- **Steel/copper/special-track rails rendered as solid black ribbons**:
  their block models now declare `render_type: minecraft:cutout` (80 rail
  and track models), and `rail_steel.png`/`rail_copper.png` were redrawn
  from the vanilla rail pattern — both were single center-line
  placeholders with no ties or second rail.
- **tc_rail track strips vanished leaving triangular holes** for facings
  2 and 3: their quads wound downward and were backface-culled.
  `quadFor` winding corrected for all facings and strips now render
  `entityCutoutNoCull` (visible from below on slopes/underpasses too).
- Distillery recipe matching migrated off deprecated-for-removal
  `FluidStack.isFluidEqual` to `isSameFluidSameComponents`.
- Locomotive sound-set lookup cached per entity (was a registry string
  build + map lookup every tick).

### Removed
- Dead `bogie` entity (never spawnable outside its own GameTests; bogies
  render inside stock models) with its renderer, tests, and manifest
  rows. Worlds containing `/summon`ed bogies will lose those entities.

### Changed
- Client smoke now also places all-facing tc_rail straights, a slope, and
  a merged curved-rail chain for visual regression checks.

## 5.1.8

### Fixed
- **All train sounds silent**: every `sounds.json` entry pointed at the
  assets root (`traincraft:<id>`) while the 34 `.ogg` files live under
  `sounds/`. Names now carry the `sounds/` prefix. Layer 0's sound check
  previously resolved files itself (masking the bug); it now resolves
  names literally as the runtime does.

### Changed
- OpenSpec synced to shipped reality: refreshed `project.md` current
  state, amended BER/tags/sound clauses in specs, checked off completed
  tasks, archived finished changes, completed the block manifest
  (48 blocks), and updated `VERSIONING.md` through 5.1.8.

## 5.1.7

### Fixed
- **Some trains spawned/sat inside the ground**: upstream model Y offsets
  assume a bogie-center entity origin; the port's origin is the bounding
  box bottom, so trains with large negative Y offsets (e.g. Deltic,
  CD742) rendered up to ~2.5 blocks sunk. The stock renderer now shifts
  Y by the rotated/scaled model AABB bottom so every train sits on the
  rail/ground surface.
- **Black plate under tc_rail track**: tc_rail/tc_rail_gag turn and
  straight models were full-block textured quads whose transparent
  texels rendered opaque black. Block models are now empty and a
  block-entity renderer draws per-cell rail strips (straight, crossing,
  slope, and turn arcs sampled from the master's arc circle), so
  template turns render as actual curves instead of corner-texture
  quads. Obsolete quad models deleted.
- **Carts did not steer on plain medium/large/very-large turns** (or
  switch-branch cells retyped to them): `TileTCRail#isTurn` excluded
  those types outright. They now curve unless they are a switchable
  base in the unthrown state, matching the straight predicate.

### Added
- Client smoke now also fills a stone platform and places tc_rail
  straight/turn cells (`run/shots/03b-tcrail.png`).

## 5.1.6

### Fixed
- **Recipe-book warnings on world join**: registering a category finder
  for the distillery/assembly-table/train-workbench recipe types
  silences ~50 `Unknown recipe category: traincraft:...` warnings per join.

### Added
- `tools/client-smoke.sh` v2: headless click-through smoke test. Creates
  a world via `runServer`, quick-plays into it with the real client under
  Xvfb, drives it with xdotool (gamemode/give/summon/setblock, inventory,
  creative search) and screenshots each step to `run/shots/`. Optional
  `CLICK_X`/`CLICK_Y`/`SEARCH_QUERY` env vars click the creative search tab.
## 5.1.5

### Fixed
- **Joining a world disconnected the player**: encoding the recipe-sync
  packet NPE'd in `DistilleryRecipe`'s stream codec when a recipe had no
  fluid input/output (null passed to `OPTIONAL_STREAM_CODEC.encode`).
  Nulls now encode as `FluidStack.EMPTY`. Regression test:
  `DistilleryGameTests#recipesRoundTrip` round-trips every recipe of all
  three types (verified failing pre-fix with the reported NPE).


## 5.1.4

### Fixed
- MTC/PDM tile GUIs never reached the server: `MtcTilePayload` was not
  registered (lost when RecipeBookPage was added). All six MTC tile
  editors + PDM radio config writes now apply. Regression test:
  `AssetValidationTest#payloadsRegistered`.
- Tank-wagon fluid exchange could duplicate fluid on partial fills
  (tank filled before container drain validated); both directions now
  simulate before executing.
- Partial shift-click of crafting outputs granted items without
  consuming ingredients (assembly table + train workbench); any
  successful transfer now consumes one recipe.
- Work-cart shift-click sent fuel to the input slot; burnables now
  route to the fuel slot.


## 5.1.3

### Fixed
- Rotative digger item texture never stitched (sprite sources only scan
  textures/block + textures/item); moved texture to textures/item/.
- Added headless client smoke test (`mise run client-smoke`, Docker+Xvfb):
  boots the real client and fails on Traincraft model/texture errors.
  Verified clean on this change.


## 5.1.2

### Fixed
- Rail blockstates: restored corner `shape` variants on plain `RailBlock`
  blocks (steel/copper/curved rail) — stripped by mistake in 5.1.1; they
  only were invalid on `PoweredRailBlock` special tracks.
- Rotative digger wheel texture missing in-game: re-encoded palette PNG
  as RGBA.
- Version checker target and hardcoded `MOD_VERSION` now track the release.


## 5.1.1

### Fixed
- Client asset validation (1.21.1 rejects uppercase/space resource paths):
  renamed `speedTransmitter` texture + model ref to lowercase (was breaking
  the MTC speed transmitter model), deleted unreferenced invalid-path
  leftovers, added the missing rotative digger wheel texture.
- Special-track/rail blockstates: removed corner `shape` variants that
  don't exist on `RailBlock`/`PoweredRailBlock` in 1.21.1 (log spam +
  missing corner models).
- New `AssetValidationTest#resourcePathsValid` regression test.


## 5.1.0 (stable: full 1.7.10 parity + 1.12.2 wind)

### Added (parity)
- Config system: 23 keys with verbatim 1.7.10 names/defaults (`TCConfig`).
- Advancements: all 37 1.7.10 achievements as advancements on a custom
  craft/smelt/machine-take trigger (zeppelin unlocks with its slice).
- Audio: all 34 1.7.10 sounds reintroduced with per-stock horn/run/idle
  dispatch, speed-tiered pitch, horn cooldown, animal startle.
- Missing `generator` part item + its 1.7.10 crafting recipe.
- Recipe book (paged workbench browser) + admin book (OP transport-log
  summary) with per-wagon XML-ish logs and OP removal notices.

- MTC + PDM: speed/status/ATO transmitters and receivers, destination
  dispatch, instruction radio, cab overlay, ATO/auto-throw switch logic.
- Driver keybinds (horn/GUI/work/ATO/MTC/overspeed) with server packets.
- Jukebox cart URL streaming with allowlist + SSRF block.
- Zeppelins (1- and 2-balloon) and the rotative digger with fuel/flight/dig
  behavior and per-type menus.
- World generation: ores/oil sand plus village train stations with
  station chiefs, trades, and retrogen for old chunks.
- HUD: driver speed/fuel overlay data for steam/diesel/electric.
- Extended (1.12.2): per-dimension wind strength, persisted and
  random-walked every 128 ticks, driving windmill output (`TCWorldWind`).
- tcRail system: 34 switchable-rail types with exact 1.7.10 footprints,
  arc/straight/slope/crossing steering, redstone/cart/stand throwing,
  22 rail items with upstream icons and recipes.
- 18 special tracks: class-sensing detectors, animal/mob boarding and
  disembark, speed controller, energy/holding/station/coupler, snowies.
- Signals (redstone aspects brake carts) and switch stands that throw
  nearby tcRail switches through redstone.

### Fixed (review hardening)
- Assembly/workbench duplication via shift-click, reload phantoms, and
  automation extraction of previews; previews no longer persist.
- Packet handlers hop to the server thread; connector links once (no
  2-cycle); JEI workbench category shows real recipes; liquid menu keeps
  stacked input; firebox accepts burnables for automation.
- Skin/restriction persistence unified on synced data; boarding, installs,
  and menus gated on ownership.

### Changed
- Electric fueling is now 1.7.10-exact: redstone/redstone-block/FE-item
  charging, 20000 cap, per-stock drain (3-80/tick), RF trickle from blocks
  two below / two-to-four above. The 5.0.0 adjacent-trickle interim is gone.
- Overhead catenary cut: verified dead in 1.7.10 (never instantiated,
  charging commented out) — see `docs/PARITY_INVENTORY.md`.

### Added (catalogue)
- Full 1.7.10 stock catalogue: 185 ridable entities (39 steam, 20 diesel, 13 electric, 17 tenders, 42 freight, 9 tanks, 25 passenger, 20 carts) with exact converted TMT geometry, original skins, parity stats, and converted workbench recipes.
- TMT converter (`tools/convert_model.py`, `mise run convert-model`): quad-exact bake of boxes, ShapeBoxes, trapezoids, mirrors, sub-model composition, glow parts.
- Stock generator (`tools/gen_stock.py`): entities, registry, eggs, lang, recipes, and manifest rows from 1.7.10 data.
- Selection-based Train Workbench (1.7.10-faithful): pick stock from a scrollable list; recipes carry per-slot counts; duplicate-material stock disambiguated by selection.
- `LocomotiveElectric` base: internal FE battery trickle-charged from adjacent FE blocks (no catenary in 5.0.0).
- `TenderBase`, `LiquidTankBase`, `CatalogueContainerCart` bases; generic `TCStockRenderer` serves all stock.
- CatalogueGameTests: registry-wide spawn/mount/link/throttle/charge coverage that fails naming the stock (63 GameTests total).
- Drivable rolling stock: W/S input applies throttle/brake along the cart's heading.
- Fuel gating: locomotives only accelerate when they have the fuel/water/heat they need.
- Steam locomotive item interactions: water bucket -> water tank, canister of water -> water tank, coal/charcoal -> burn slot, sneak+click -> whistle.
- GE 44 Ton Switcher (`LocomotiveDiesel44Ton`, was `LocomotiveDieselSmall`): diesel loco with fuel tank, converted model/skins, parity stats.
- `LocomotiveDiesel` base API class with a fuel tank that consumes diesel or refined fuel mB-by-mB while moving.
- `ItemCanister` is now a real fluid container (typed fluid component) with right-click pick-up and sneak+right-click empty.
- Distillery `CONTAINER_INPUT_SLOT` -> `CONTAINER_OUTPUT_SLOT` flow: empty canisters/buckets are filled from the internal fluid tank.
- Connector item now actually links rolling stock (handleEntityClick wired into `AbstractRollingStock.handlePlayerClickWithItem`).
- Coupling physics: spring force pulls follower toward `COUPLING_DISTANCE` behind leader; couplings break beyond 6 blocks to avoid teleporting after derailments.
- Persistent coupling: next/previous link UUIDs stored in NBT and resolved on tick once both endpoints load.
- Driver status HUD: action-bar updates every ~2s and only on change, with steam temperature/water/burn or diesel fuel percentage.
- Freight cart chest: rows-driven `SimpleContainer` opened on sneak + empty-hand right-click, contents drop on `KILLED` removal, persisted via NBT.
- Custom rail blocks `traincraft:rail_steel` (1.5x speed) and `traincraft:rail_copper` (1.2x speed); rolling stock checks the rail beneath it each tick and scales `getMaxSpeed`/`getAcceleration` accordingly.
- Custom Train Workbench recipe type: select stock from a list, fill the 3x3 grid with counted materials, take the output.
- 258 recipe JSONs spanning vanilla crafting, smelting/blasting, distillery (oil chain), three assembly-table tiers, and 185 converted train-workbench stock recipes.
- Track Layer item + curved rail block + curved-rail tile entity for placing cubic Bezier track segments between two existing rails.
  - Two-click placement workflow with control points pushed along each endpoint's rail tangent.
  - 3D Bezier so curves between rails at different y-values arc smoothly.
  - `AbstractRollingStock.moveAlongTrack` overrides vanilla rail-shape constraint with curve-following motion that snaps to the curve, advances along its parameter, and rotates the cart to the curve tangent.
  - `TileTCCurvedRailRenderer` BER draws each block as a textured strip following its `[tStart, tEnd]` sub-arc.
  - Sneak + right-click on a curved rail with the Track Layer removes every segment of that curve.

### Fixed
- `DistilleryRecipe.getIngredients()` returned an empty `NonNullList` (used `.of(default)` instead of `.create()`), causing JEI to crash with `ArrayIndexOutOfBoundsException` on every distillery recipe.
- Many uncommitted NeoForge 1.21 API migration cleanups (datagen, JEI, dyeable armor, guide book, tile entities, sounds) finally landed.
- Machine GUIs crashed (distillery NPE) or rendered empty/broken on the client; machine state now syncs via container data.
- Ores never generated (no biome modifier or worldgen JSONs); added configured/placed features plus an overworld modifier.
- Broken blocks dropped nothing; added loot tables for all 21 placeable blocks.
- Seats stayed occupied after dismount, letting ex-passengers drive as ghosts; freed in `removePassenger`.
- Assembly recipes could never match (empty slots always failed); count-0 ingredients now require empty slots.
- Assembly output take crashed when a refresh nulled the recipe mid-consume; the recipe is snapshotted first.
- Distillery paid its output at recipe start; it now pays on completion and retries instead of voiding when blocked.
- `pack_format` 3 → 48; the pack no longer shows as incompatible.
- Copper unified through `c:ores/copper` / `c:ingots/copper` tags (vanilla copper ore now smelts too).
- Petrol ore had no use; it smelts/blasts to coal until the parity inventory defines its real chain.
- Connector/Track Layer durability never decreased; 1 damage per successful use.
- Wrench also rotates horizontal facings (furnaces, signals, switch stands).
- Skin order depended on `HashMap` iteration; `LinkedHashMap` keeps it stable.
- The GameTest gate could report green on a boot failure (exit 0); it now always reruns and asserts the suite summary.

### Documentation
- README, Roadmap, and this changelog refreshed to reflect the alpha3 feature set.
- `SOUNDS.md` documenting the sound system moved out of the runtime resources directory so Minecraft no longer logs an "Invalid path in pack" warning.

## 5.0.0-alpha1

### Added
- Complete rewrite for NeoForge 1.21.1
- 17 blocks with full functionality (distillery, assembly tables, furnace, energy blocks, ores)
- 78+ items including all materials, train parts, and tools
- 14 armor pieces across 4 sets
- 3 fluids (oil, refined fuel, diesel) with source and flowing variants
- 10 tile entities with full behavior
- Rolling stock entity framework with linking, skins, and seats
- LocomotiveSteamSmall entity with renderer and spawn egg
- World generation for copper ore, petrol ore, and oil sand
- 4 recipe types (distillery, assembly table, train workbench, smelting)
- All legacy GUI textures (40) converted and in use
- All legacy block/item textures (400+) converted and in use
- Full English localization
- Energy system (RF/FE) for all power blocks
- GitHub Actions CI/CD pipeline
