# Tasks: Legacy Additions

Blocked on `full-parity` task 16 (full completion accepted). No task below
starts before that gate.

- [ ] 0. Confirm full-completion acceptance recorded; open the extended milestone
- [ ] 1. Diff `legacy` branch vs `docs/PARITY_INVENTORY.md` → triage each
  legacy-only item (port / finish / cut-with-reason) in `docs/LEGACY_ADDITIONS.md`
- [ ] 2. Extend `docs/COMPLETION.md` with `release=extended` rows + test links
- [ ] 3. Port batch: framework additions (capabilities, compat, save, events),
  modern equivalents preferred over literal ports where the rewrite already
  covers them (recorded as cut-with-reason)
- [ ] 4. Port batch: content additions (blocks/items/systems) per dependency order
- [ ] 5. Finish batch: complete every half-built 1.12.2 feature triaged `finish`
- [ ] 6. Eyeball sweep for all extended visuals
- [ ] 7. Acceptance: full manifest (5.0.0 + parity + extended) green,
  clean-checkout `mise run check` green → tag final release
