# Change: Legacy Additions

## Why

The 1.12.2 version added content and frameworks on top of the 1.7.10 lineage
(candidate areas from the `legacy` branch: `capabilities/` wind/temperature,
`compat/` compatibility manager + CommonCapabilities, `save/` dimension save
data, `event/` hooks — exact set determined by diff, not by memory). The final
endpoint folds every 1.12.2-unique addition into the rewritten mod. Strictly
sequenced after full parity: the original rewrite completes first, additions
after.

## What

1. Diff `legacy` branch against `docs/PARITY_INVENTORY.md` → every
   legacy-only item triaged in `docs/LEGACY_ADDITIONS.md` as
   port-as-is / finish (legacy left it half-built) / cut-with-reason
2. Extend `docs/COMPLETION.md` with `release=extended` rows; same strict rule:
   automated test per row, eyeball for visuals
3. Port frameworks first (capabilities, compat, save, events), then content
   (blocks/items/systems), in dependency order
4. Extended acceptance: full manifest (5.0.0 + parity + extended) green,
   `mise run check` green on clean checkout, release tagged per VERSIONING.md

## Scope

- Specs touched: `mod-completion` (extended endpoint requirement)
- Depends on: `full-parity` (no extended work merges before full completion
  is accepted — spec scenario enforced)
- Out: anything neither the original nor 1.12.2 ever had

## Risks

- Legacy was itself incomplete → half-built 1.12.2 features need explicit
  finish-vs-cut decisions, recorded per row, not silent drops
- Overlap disputes (was X in 1.7.10 or new in 1.12.2?) → the diff against the
  pinned original source is the arbiter
- Framework additions (capabilities/compat) may already exist in modern form
  in the rewrite → triage as cut-with-reason pointing at the modern equivalent
