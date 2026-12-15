# Change: Test Harness Foundation

## Why

There are zero tests; "complete" is currently unverifiable. Every later change
(catalogue port, cleanup) needs the harness to prove it didn't regress.
Harness first, content second.

## What

- `gameTestServer` run in `build.gradle` (verify exact MDG task name at build time)
- Layer 0 JUnit asset validator (`src/test/java/.../AssetValidationTest`)
  covering lang/blockstate/model/recipe/texture/sound-absence + manifest mapping
- Layer 1 GameTest seed: throttle, fuel gate, coupling persist, freight chest,
  rail multipliers, curve place/follow/remove, distillery fill, workbench craft
- Sound removal per spec (delete `sounds.json`, `TCSounds`, call sites in
  `LocomotiveSteam/Diesel`, assembly/distillery blocks+tiles, `TileSignal`;
  keep whistle *behavior* testable)
- Delete 4 dead `traincraft/tile/` stubs
- Guide-book placeholders finished or cut
- Docs sync (`gradle.properties` alpha3, `Content.md`, `VERSIONING.md`, `Roadmap.md`)
- `mise.toml` canonical task set; CI switched to `mise run check`
- `docs/COMPLETION.md` created for current scope (22 blocks, 5 entities, recipes)

## Scope

- Specs touched: `test-harness` (all), `mise-workflows` (all),
  `mod-completion` (manifest + foundation cleanup only)
- Out: any new stock, model pipeline, inventory (see `catalogue-port`)

## Risks

- MDG `gameTestServer` task naming differs by version → verify with
  `./gradlew tasks --all` during implementation, encode the real name in the task
- GameTests need `.nbt` structure files → keep scenes minimal (flat pad + rails)
- `CurveData` uses MC classes → its coverage lives in Layer 1, not Layer 0
