# Tasks: Test Harness Foundation

Ordered; each row independently verifiable.

- [ ] 1. `build.gradle`: add `gameTestServer` run; confirm task name via
  `./gradlew tasks --all`
- [ ] 2. `mise.toml`: add `setup/build/test/gametest/check/client/server/datagen/clean`
  tasks with descriptions
- [ ] 3. Layer 0: `AssetValidationTest` — lang, blockstate, model, recipe-ref,
  texture-exists checks over `src/main/resources` + `docs/COMPLETION.md`
- [ ] 4. Layer 0: manifest-mapping check — every manifest row links a test
- [ ] 5. Layer 1: minimal `.nbt` test pad + helper for spawning stock on rails
- [ ] 6. Layer 1: steam/diesel throttle + fuel-gate tests
- [ ] 7. Layer 1: coupling link/persist/break tests
- [ ] 8. Layer 1: freight chest open/drop tests
- [ ] 9. Layer 1: rail multiplier + curve place/follow/remove tests
- [ ] 10. Layer 1: distillery fill + workbench craft tests
- [ ] 11. Delete `sounds.json`, `TCSounds`, all call sites; keep whistle
  behavior test passing
- [ ] 12. Delete 4 dead `traincraft/tile/` stubs; full build green
- [ ] 13. Guide-book placeholders: implement or cut from manifest
- [ ] 14. Docs sync: version bump, `Content.md`, `VERSIONING.md`, `Roadmap.md`
- [ ] 15. `docs/COMPLETION.md`: manifest rows for all current content + test links
- [ ] 16. CI: `build.yml` (and `gradle.yml` if redundant → merge) runs
  `mise install` + `mise run check` via `jdx/mise-action`
- [ ] 17. Verify: clean checkout → `mise install && mise run setup && mise run check` green
