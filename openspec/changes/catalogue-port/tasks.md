# Tasks: Catalogue Port

Blocked on `test-harness-foundation` task 17 (green baseline).

- [ ] 1. Inventory: script-list all `models/*.java` + `raw_models/*.mtb`,
  hand-triage each → `docs/STOCK_INVENTORY.md` (stock/part/cut)
- [ ] 2. Inventory: derive exact 5.0.0 stock count + texture-availability flags
- [ ] 3. Spike: box-only model → `LayerDefinition` → rendered in-client
- [ ] 4. Spike: trapezoid-heavy model → decide custom quads vs simplified geo
- [ ] 5. Spike: color-variant model → decide skin system vs variant textures
- [ ] 6. Record pipeline decision (converter script pinned in `mise.toml` as
  `convert-model`, or BlockBench procedure in `docs/MODEL_PIPELINE.md`)
- [ ] 7. Replace 5 stub renderers with real baked models; `mise run check` green
- [ ] 8. Bulk: steam family, one slice per stock, manifest rows + tests per batch
- [ ] 9. Bulk: diesel family, same
- [ ] 10. Bulk: electric family on internal FE, same
- [ ] 11. Bulk: tenders/freight/passenger, same
- [ ] 12. Guide book + README updated to final content/controls
- [ ] 13. Eyeball sign-off sweep: every stock row signed
- [ ] 14. Acceptance: clean checkout `mise run check` green, manifest 100% mapped
- [ ] 15. Tag 5.0.0; draft CurseForge/Modrinth metadata
