# Parity Inventory: 1.7.10 (4.4.1_022) vs 5.0.0

Source: `docs/PARITY_SOURCE.md` (branch `1.7` @ `5ad5b98`). Every gap below
becomes `release=parity` rows in `docs/COMPLETION.md`. Deviations need a reason;
cuts need the user's explicit approval.

## Blocks

| 1.7.10 (`BlockIDs`, 28) | 5.0.0 | Gap |
|---|---|---|
| assemblyTableI/II/III, distil, openFurnace, trainWorkbench, stopper, lantern, switchStand, waterWheel, windMill, generatorDiesel, oreTC, bridgePillar | all present (ore split into copper/petrol ore) | behavior gaps only (lantern switching, switch-stand throwing, wheel/mill checks) |
| signal | present | 1.7.10's signal block was COMMENTED OUT (dead); ours is new — keep, treat logic as parity work |
| mtcTransmitterSpeed/MTC, mtcATOStopTransmitter, mtcReceiverMTC/Destination, pdmInstructionBlock (6) | — | MISSING — MTC/PDM slice |
| tcRail + tcRailGag (switchable multi-block rail system, 21 shape items) | rail_steel/rail_copper/curved_rail instead | MISSING — biggest block gap; 1.7.10's points/turns/crossings/slopes system |
| diesel/refinedFuel fluid blocks | diesel/refined/oil fluids | oil is 5.0.0-extra (see Fluids) |

5.0.0 extras (kept, shipped): `battery`, `oil_sand`, steel/copper/curved rails.

## Items (non-cart, 88 in `ItemIDs` + extras)

Have: all steel/iron/wood parts, mechanics, electronics, canister, wrench
(stake), chunk-loader activator, wireless transmitter, ATO card, copper/steel
rail items, all armor incl. paintables, `fiberglass_plate` (= 1.7.10
`reinforcedPlastic`, same texture `item_fiberglass_plate` — exact).

| Missing | Notes |
|---|---|
| `recipeBook`, `adminBook` (+ transport logging) | recipe book slice; admin slice |
| `zeppelin`, `airship` | zeppelin slice (items + 2 entities) |
| 21 `tcRail*` shape items + slopes | tcRail slice (with blocks above) |
| `composite_wrench` | separate wrench tier — port |
| `ItemSignal` (placeable) | verify during signal slice; `signal_part` may already cover it |
| `ItemOverheadLines` | CUT — dead upstream (never instantiated), see cut section |
| `ItemRotativeDigger` | digger slice |
| `ItemRemoteController` | CUT — empty class upstream (no item, no behavior) |
| `ItemWaterTankBuckets` | water-tender filling item |
| diesel/refinedFuel canister states | covered by canister fluid component — no row |

## Fluids + fuel chain

1.7.10: diesel + refinedFuel only. Chain: petroleum ore / reeds / leaves /
wheat → **diesel** (+ raw plastic); diesel → **refinedFuel** (+ raw plastic).
5.0.0 has oil → refined + oil-sand → diesel (INVERTED) plus an extra oil fluid.

- Parity: distillery outputs diesel first, refined from diesel; keep oil fluid
  + oil sand as the crude stand-in (5.0.0 shipped them — deviation recorded,
  not removed).

## Entities (non-stock)

| 1.7.10 | 5.0.0 |
|---|---|
| `EntityBogie` | present |
| `EntityTracksBuilder` | entity present; builder behavior + GUI missing |
| zeppelins ×2, `EntityRotativeDigger` | MISSING |

## Tile entities

Have: workbench, assembly ×3(?), distillery, furnace, wheels, generator,
battery, signal, switch stand, curved rail.
Missing: detector logic, stopper?, lantern?, book?,
bridge pillar?, all 6 MTC/PDM tiles. (Verify `?` against `TCTiles` at port time.)

## GUIs (22 `GuiIDs`) + HUD

Have: guide book, machine screens (assembly/distillery/workbench/furnace/
generator?).
## Cut with reason: overhead catenary (verified dead upstream)

- `ItemOverheadLines` is never instantiated anywhere in 1.7.10; there is no
  overhead block, item, recipe, or texture binding. The tile's train-charging
  block is commented out, and nothing in `api/` or `entity/` reads energy
  tracks or wires. Shipping the scaffolding would add content players could
  never legitimately obtain or use.
- Real electric behavior (ported): redstone (+2000) / redstone block (+18000) /
  RF items (x10) into slot 0, 20000 fuel cap, per-stock drain (3-80/tick),
  trickle from RF tiles at y-2/y+2/y+3/y+4. Slot 0 is click-to-fuel until loco
  GUIs land; the 5.0.0 3x3x3 adjacent trickle + 100k cap were interim and are
  removed.
- Energy tracks ARE live upstream (charge + share with each other, RF or
  redstone mode) but no train ever draws from them — ported as such in the
  tcRail slice (behavior row corrected).
Missing: loco, freight, tender, liquid, builder, crafting cart, furnace cart,
zeppelin, digger, jukebox, MTC info, speed transmitter, recipe book, lantern,
forney. `HUDloco` (speed/fuel overlay) vs our action bar — port as GUI
overlay layer; `HUDMTC` with MTC.

## Systems

| System | 1.7.10 | 5.0.0 | Slice |
|---|---|---|---|
| Config (25 keys) | `ConfigHandler` | — | config |
| Achievements (~37) | `AchievementIDs` | — | advancements (JSON) |
| Sounds (34 events + oggs) | `sounds.json` | — (registry deleted, 0 files) | audio |
| Packets (~18) + keybinds | `PacketHandler`, `PacketKeyPress` | menus only | per-slice (MTC/remote/loco GUIs) |
| MTC + ATO + speed control | 6 blocks, ~10 packets, CC/OC-gated | ATO card item only | MTC spike → implement |
| PDM | instruction radio + `PDMMessage` | — | PDM |
| Signals + switch stands | `TrainsSignal` scanner, rail throwing | blocks only | signal logic |
| Electric fueling | redstone/RF slot fueling, per-stock drain, vertical trickle | ported (interim removed) | done |
| Track family | energy/detector/boarding/speed/station/holding/coupler/snowy | steel/copper/curved only | tcRail slice |
| Chunk loading | `ItemChunkLoaderActivator` + handlers | item only | chunk loading |
| ATO/W-MTC install | card/transmitter click-install + factory lists | ported (slots with menus) | done |
| Jukebox streaming URL | `PacketSetJukeboxStreamingUrl` | entity only | jukebox behavior |
| Village station + villager | `ComponentVillageTrainstation` | — | worldgen slice |
| Retrogen ores | `ENABLE_RETROGEN` | — (verify) | worldgen slice |
| Windmill sky check / waterwheel flow | radius config, flow check | verify behavior | machine behavior |
| `REAL_TRAIN_SPEED` (km/h) | config | — | config behavior |
| `MAKE_MODPACKS_GREAT_AGAIN` | harder recipes | — | recipe conditions |
| Family toggles (`ENABLE_STEAM/...`) | skip registration | — | config behavior |
| Wagon removal notices | OP broadcast | — | admin slice |

## Recorded deviations (1.7.10 quirks)

- `ALLOW_ATO_ON_STEAMERS`: declared default false, getter forces true →
  effective default true. Port the EFFECTIVE behavior (true).
- `DISABLE_FLICKERING` double-render, `Force_Texture_Binding`: 1.7.10 renderer
  bugs — obsolete on modern pipelines, do not port (record only).
- `DISABLE_NEI_RECIPES` → JEI equivalent (hide stock recipes) if trivial.
- MTC blocks were CC/OC-gated in 1.7.10; no CC port exists for 1.21 in this
  scope → ship MTC un-gated (deviation: wider availability, same behavior).
- Signal block was dead upstream; our signal block is new content kept.
- Oil fluid + oil sand + battery + steel/copper/curved rails: 5.0.0 extras,
  kept (shipped); fuel chain still reordered to diesel-first.
- Signals implement upstream's `TileSignal` brake logic (redstone aspect, red
  brakes carts in the facing box, speed restored on green) but NOT our
  5.0.0-invented detector behavior (cut; detector tracks cover it in tcRail).
- Lanterns emit no light and tint via block color, as upstream (a colored
  signal lamp, not a light source).
- Horn animal-fear uses path-clearing; upstream's flee AI (`EntityAIFearHorn`,
  driven by attack-target) needs a modern Goal port — deferred, tracked here.
- `ItemRemoteController` is an empty class upstream: no item, no behavior —
  cut. ATO card / wireless transmitter are passive slot items; without loco
  GUIs they click-to-install the same support flags (15 W-MTC + 4 ATO factory
  stock hardcoded, as upstream).
