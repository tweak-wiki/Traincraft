# Spike: MTC + ATO + PDM on 1.21 APIs

## 1.7.10 protocol (source: `train/common/mtc/`, `Locomotive.java`)

Six blocks, all CC/OC peripherals with lua methods; all state in tiles + loco
fields, synced over 13 FML channels (150-block radius broadcasts).

| Block | Lua surface | Effect on locos in 2x2x2 box |
|---|---|---|
| Speed TX | activate/deactivate/setSpeed/getSpeed/setNextSpeed/setNextX/Y/Z/enforceSpeedLimits | `speedLimit`, `nextSpeedLimit`, change coords; `mtc_speedchange` to rider |
| MTC TX | setMTCStatus/getMTCStatus/activate/deactivate/setStationName/setServerUUID/setSignalBlock/setMTCType/enforceSpeedLimits | `mtcStatus`, `enforceSpeedLimits` |
| ATO stop TX | activate/deactivate/setX/Y/Z | stop-point + station-stop coords |
| MTC grabber | getMTCLevel/getMTCName/getMTCType/isTrainOverSensor/getTrainID/getIsEndOfTrain | read-only: loco state to computer |
| Dest grabber | getDestination/isTrainOverSensor | read-only: loco destination |
| PDM radio | sendMessage/getSelfUUID/getConnectedTrains | addressed `PDMMessage(from,to,text)` loco↔radio; `radio_message` CC event |

Train side (`Locomotive` fields, NBT-persisted): `mtcStatus`, `speedLimit`,
`nextSpeedLimit`, change coords, stop/station coords, `enforceSpeedLimits`,
`mtcOverridePressed`, `trainID`, destination, `atoStatus`. Enforcement: overspeed
flag → `mtc_overspeed` alarm every 40 ticks → auto-brake after 120 ticks
(unless ATO or override). ATO auto-drive + stop braking: see open questions.

Only the speed TX has a GUI (`GuiSpeedTransmitter`); everything else is
lua-only upstream.

## 1.21 mapping

- **Transport**: `CustomPacketPayload`s on one channel
  (`RegisterPayloadHandlersEvent`): `MtcStatus`, `SetSpeed`, `NextSpeed`,
  `AtoStop`, `PlayMtcSound` (rider-only sound, replaces
  `PacketPlaySoundOnClient`), `PdmMessage`. Server→client broadcasts +
  client→server GUI writes.
- **Blocks/tiles**: 6 × (block + tile + blockstate + model + lang + recipe).
  Tile logic ports verbatim (scan box, set loco fields, broadcast).
- **Computers**: no CC/OC port in scope → every block gets a small config GUI
  (new GUI design, minimal: the lua setters as fields/buttons). Deviation:
  wider availability, same behavior. `GuiMTCInfo`/`HUDMTC` port as loco overlay
  elements.
- **ATO card**: `ItemATOCard` stop programming (no computer needed) — read
  `ItemATOCard` + loco ATO-stop consumption at implementation.
- **PDM display**: loco destination shown in loco GUI (task 11); PDM radio GUI
  sends messages.

## Decisions

- Ship MTC un-gated (recorded deviation in `PARITY_INVENTORY.md`).
- GUI-per-block instead of lua; same fields, same NBT shapes.
- `mtc_overspeed`/`mtc_speedchange` already in the sound registry (audio slice).

## Task breakdown (spec task 13/14)

1. Payloads + channel + `PlayMtcSound` rider routing.
2. Loco MTC state (fields + NBT) + overspeed alarm/brake enforcement.
3. Six tiles with scan/set/broadcast logic.
4. Six block GUIs (config fields) + `GuiMTCInfo` overlay.
5. ATO auto-drive + station-stop braking.
6. ATO card programming path.
7. PDM send/receive + radio GUI + loco destination display.
8. `MtcGameTests` (speed enforced, ATO stops, card programs) +
   `PdmGameTests` (dispatch, destination shows).

## Open questions (answer at implementation)

- ATO drive details: which loco tick paths consume `atoStatus`/stop coords
  (brake curve? throttle control? door... no doors)? Read `Locomotive.java`
  ATO sections fully.
- 1.7.10 recipes for the six blocks (extract from `RecipeHandler`).
- `mtcStatus` value semantics (0/1/2 seen; MTCType/signal-block meaning).
- Grabber redstone output? (TileInfoGrabberMTC reads only? verify.)

## Implementation outcomes

- Transport: loco state syncs via `SynchedEntityData`, not custom S→C
  payloads (equivalent coverage, no packet classes; tiles write fields,
  entity-data syncs them). Only C→S GUI writes use payloads
  (`MtcTilePayload` generic tile write, `MtcInfoPayload` train setup).
- ATO: `tickMtc()` on `AbstractRollingStock`, gated by `isMtcCapable()`
  (the three loco classes). Ridden and unridden. Overspeed alarm every
  40t + auto-brake after 120t; ATO accel/brake reuse per-stock
  accel/brake magnitudes; arrival sets the parking brake + clears ATO.
- Recipes: five blocks have upstream recipes (ported verbatim); the PDM
  radio has none upstream (creative/CC-only) and keeps none.
- `mtcStatus`: 0 = off, 1 = MTC, 2 = alert (HUD icon blinks). Passed
  through from tiles/PDM; the override key zeroes it.
- Grabbers: upstream read-only. Un-gated they also emit redstone 15
  while a train sits in the box (deviation, detector-rail-like).
- Cut: `stationName` (no upstream consumers), `LineWaypoint` (unused),
  `PacketThingFromServer` round-trip (dead upstream), CC/OC glue.
- PDM radio keeps the JSON funct contract (destination/message/
  startrun/response/startlevel2/switchover); the dispatcher GUI sends
  response/message/startrun. Heartbeat routing is O(1) via a radio
  registry instead of the upstream loaded-tile sweep.
