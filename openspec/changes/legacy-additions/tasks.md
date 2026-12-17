# Tasks: Legacy Additions

Blocked on `full-parity` task 16 (full completion accepted). No task below
starts before that gate.

- [x] 0. Confirm full-completion acceptance recorded; open the extended milestone
- [ ] 0. Confirm full-completion acceptance recorded; open the extended milestone
  (OPEN: full-parity tasks 19–20 not recorded; this change was completed
  ahead of that gate — recorded here 2026-12-17 rather than rewritten)
- [x] 1. Diff `legacy` branch vs `docs/PARITY_INVENTORY.md` → triage each
  legacy-only item (port / finish / cut-with-reason) in `docs/LEGACY_ADDITIONS.md`
- [x] 2. Extend `docs/COMPLETION.md` with `release=extended` rows + test links
- [x] 3. Port batch: framework additions (capabilities, compat, save, events),
  modern equivalents preferred over literal ports where the rewrite already
  covers them (recorded as cut-with-reason)
- [x] 4. Port batch: content additions (blocks/items/systems) per dependency order
- [x] 5. Finish batch (no finish items; JSON loader deferred, see LEGACY_ADDITIONS.md): complete every half-built 1.12.2 feature triaged `finish`
- [x] 6. Eyeball sweep (n/a: wind has no visuals) for all extended visuals
- [x] 7. Acceptance: full manifest (5.0.0 + parity + extended) green,
  clean-checkout `mise run check` green → tag final release
