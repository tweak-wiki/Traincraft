# Change: Full Parity

## Why

5.0.0 (catalogue port) is a milestone, not the finish line. The mod is fully
complete only at exact 1:1 parity with the original Traincraft for 1.7.10,
latest release lineage (confirmed). The 1.12.2 `legacy` branch is NOT the
parity target: it was itself incomplete — its unique additions are the
separate `legacy-additions` endpoint on top of parity.

## What

1. Pin the original source (repo/jar + exact version) in `docs/PARITY_SOURCE.md`
2. `docs/PARITY_INVENTORY.md`: every original block/item/entity/fluid/recipe/
   armor/sound/system enumerated from that source, diffed against the 5.0.0
   manifest → the parity row set
3. Extend `docs/COMPLETION.md` with `release=parity` rows; same strict rule:
   every row links an automated test, renderer visuals eyeballed
4. Port in dependency order: config → recipe book + admin book → functional
   signal/switch-stand/lantern logic → tcRail switchable rail system (21 shapes)
   + special tracks (energy/detector/boarding/speed/station) → electric fueling
   (redstone/RF, per-stock drain; overhead wires cut as dead upstream) →
   fuel-chain reorder (diesel-first) → chunk loading/ATO/wireless/remote
   completion → vehicle menus + driver HUD + loco keybinds → advancements →
   MTC → PDM → zeppelins → rotative digger → village + retrogen → sound
   reintroduction (real `.ogg`s)
5. Full-completion acceptance: every manifest row (5.0.0 + parity) green,
   `mise run check` green on clean checkout, release tagged per VERSIONING.md

## Scope

- Specs touched: `mod-completion` (parity requirements)
- Depends on: `catalogue-port` (5.0.0 ships first; parity builds on it)
- Out: 1.12.2-unique additions (see change `legacy-additions`); anything the
  original never had and 1.12.2 never added stays out entirely

## Risks

- Original 1.7.10 sources may be incomplete/lost → pin what's available first;
  gaps recorded as explicit parity risks, not silent cuts
- MTC networking and zeppelins are the two largest unknowns → spike each
  before committing to its task breakdown
- "Exact" parity needs judgment calls (1.7.10 quirks vs 1.21 APIs) → record
  each deviation in the parity inventory row with reasoning
