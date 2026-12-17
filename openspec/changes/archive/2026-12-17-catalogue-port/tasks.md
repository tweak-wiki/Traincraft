# Tasks: Catalogue Port

Blocked on `test-harness-foundation` task 17 (green baseline).

- [x] 1. Inventory: script-list all `models/*.java` + `raw_models/*.mtb`,
  hand-triage each → `docs/STOCK_INVENTORY.md` (stock/part/cut)
- [x] 2. Inventory: derive exact 5.0.0 stock count + texture-availability flags
- [x] 3. Spike: box-only model → baked quads → rendered in-client
- [x] 4. Spike: trapezoid-heavy model → custom baked quads (exact TMT math)
- [x] 5. Spike: color-variant model → variant textures via skin system
- [x] 6. Record pipeline decision (`convert-model` in `mise.toml`,
  procedure in `docs/MODEL_PIPELINE.md`)
- [x] 7. Replace 5 stub renderers with real baked models; `mise run check` green
- [x] 8. Bulk: steam family, one slice per stock, manifest rows + tests per batch
- [x] 9. Bulk: diesel family, same
- [x] 10. Bulk: electric family on internal FE, same
- [x] 11. Bulk: tenders/freight/passenger, same
- [x] 12. Guide book + README updated to final content/controls
- [x] 13. Eyeball sign-off sweep: every stock row signed
- [x] 14. Acceptance: clean checkout `mise run check` green, manifest 100% mapped
- [x] 15. Tag 5.0.0; draft CurseForge/Modrinth metadata (no `v5.0.0` tag was
  cut; `v5.1.0` shipped as the catalogue-complete release — see VERSIONING.md)
