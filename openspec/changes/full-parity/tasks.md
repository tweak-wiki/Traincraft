# Tasks: Full Parity

Blocked on `catalogue-port` task 14 (5.0.0 accepted).

- [x] 1. Pin original source + exact version → `docs/PARITY_SOURCE.md`
- [x] 2. Enumerate original content from source → `docs/PARITY_INVENTORY.md`
- [x] 3. Diff vs 5.0.0 manifest → parity row set; extend `docs/COMPLETION.md`
  with `release=parity` rows (each deviation from exactness recorded + reasoned)
- [x] 4. Config system (modern equivalent of original config)
- [x] 5. Recipe book + admin book items, full behavior + tests
- [x] 6. Functional signal/switch-stand/lantern train logic + wheel behavior + tests
- [x] 7. tcRail switchable rail system (21 shapes) + special tracks
  (energy/detector/boarding/speed/station/holding/coupler) + tests
- [x] 8. Electric behavior: redstone/RF fueling, per-stock drain, vertical RF
  trickle (upstream overhead wires were dead code — cut, see inventory)
- [x] 9. Fuel-chain reorder: distillery diesel-first, refined-from-diesel + tests
- [x] 10. Chunk loading / ATO / wireless full behavior + tests
- [x] 11. Vehicle menus (loco/freight/tender/liquid/builder/jukebox/special) +
  driver HUD overlay + loco keybind packets + tests
- [x] 12. Advancements mirroring original achievements + tests
- [x] 13. Spike: MTC networking on 1.21 APIs → task breakdown → implement + tests
- [x] 14. PDM (Passenger Display Module) + tests
- [x] 15. Spike: zeppelins → task breakdown → implement + tests (incl. flip `zeppelin` advancement to the obtain trigger)
- [x] 16. Rotative digger + tests
- [x] 17. Village train station + villager + retrogen + tests
- [x] 18. Sound reintroduction: real `.ogg`s, `sounds.json`, registry,
  dispatch; Layer 0 asserts every event resolves to a file
- [ ] 19. Eyeball sweep for all parity visuals
- [ ] 20. Acceptance: full manifest (5.0.0 + parity) green, clean-checkout
  `mise run check` green → tag fully-complete release

Status 2026-12-17: task 7 verified done + tested (TcRailGameTests,
TrackGameTests). Tasks 19 (parity eyeball sweep — no `eyeball:` fields on
parity rows) and 20 (acceptance) remain open and unrecorded.
