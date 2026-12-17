# Change: Perf Pass (P0/P1)

## Why

Audit found 30 perf/compat issues; the P0 hot-path items (HUD spam, 64-Vec3
curve scan per tick, coupling allocations, uncached rail lookups) scale with
fleet size and will dominate any playtest. Fixing before the catalogue port
keeps 100+ stock from multiplying the debt. Sequenced after the harness so
every fix is proven against green GameTests.

## What

- P0: HUD via synced data throttled + on-change (keep action-bar short-term,
  overlay post-5.0.0); windowed `closestT` around cached `t`; doubles-only
  coupling + bogie math; cached rail multiplier
- P1: null out no-op/empty tickers (assembly, distillery/OHF client);
  stagger signal entity scans; BER distance gate + segment cache; dirty-gated
  `setChanged`/`setBlock`
- P2 in same change where the file is already open (capability registration,
  typed components, recipe lookup, FluidUtil buckets); chunkloader replaced
  with real tickets or cut
- Each fix keeps `mise run check` green; behavior changes extend the GameTests

## Scope

- Specs touched: `code-quality` (budgets, capabilities, components, lookup, tickets)
- Depends on: `test-harness-foundation` (green baseline + GameTests first)
- Out: P3 hygiene (creative tab split, renderer-event verify) unless trivially
  adjacent; BER→baked-model rewrite (post-5.0.0 if profiling demands it)

## Risks

- Curve/coupling math changes alter train feel → GameTests assert arrival +
  spacing bounds, plus a manual drive-through per family
- HUD rework touches player-facing behavior → keep the same information,
  only the delivery path changes
