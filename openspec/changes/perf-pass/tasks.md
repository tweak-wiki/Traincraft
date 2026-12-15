# Tasks: Perf Pass (P0/P1)

Blocked on `test-harness-foundation` task 17 (green baseline).

- [x] 1. HUD: throttle + on-change action-bar (data-thin, no per-tick packets)
- [x] 2. `closestT`: windowed search around cached `t`, doubles-heavy, no 64-scan
- [x] 3. Coupling + bogie math: doubles-only, leash caps, no per-tick `Vec3`
- [x] 4. Rail multiplier: cached per N ticks / reused `BlockPos`
- [x] 5. Tickers: assembly returns null; distillery/OHF null on client; tick-cost
  one-liners on every remaining ticker
- [x] 6. Signal scans staggered to every 10+ ticks, cached AABB
- [x] 7. BER: distance/LOD gate + cached segment endpoints
- [x] 8. Dirty-gated `setChanged` + flip-only `setBlock(ACTIVE)` in
  distillery/OHF
- [x] 9. NBT: skip defaults, validate finiteness/caps, expire orphan link UUIDs
- [x] 10. Capabilities registered for all holders; GameTests via capabilities
- [x] 11. Typed data components replace `CUSTOM_DATA` grab-bag (+ migration)
- [x] 12. Recipe lookups indexed + input-gated; no per-tick scans/allocations
- [x] 13. Buckets via `FluidUtil`/handler abstraction + `c:` tags
- [x] 14. Chunkloader on real tickets or deleted
- [x] 15. Link graph: UUID-only, resolve-once, null on remove
- [x] 16. Verify: `mise run check` green + manual drive-through notes

All green 2026-12-14: Layer 0 (8/8) + Layer 1 (32/32) + build.
Drive-through checklist: `docs/DRIVE_THROUGH.md` (manual, per release).
Bonus fixes the suite forced: energy blocks never attached (now EntityBlocks),
diesel generator couldn't charge itself (maxReceive 0), workbench consume
crash, TC rails missing from `minecraft:rails`, curve override never moving
carts, `TicketController` removal no-op (vanilla forcing instead).
