# Traincraft Versioning Plan

## Version Scheme
Using **SemVer** with pre-release versioning: `MAJOR.MINOR.PATCH[-PRERELEASE]`

## Versioning Line

| Version | Minecraft | NeoForge | Status | Notes |
|---------|-----------|----------|--------|-------|
| 4.4.1_022 | 1.7.10 | Forge | Legacy | Branch `1.7` @ `5ad5b98` — parity target (see `docs/PARITY_SOURCE.md`) |
| 4.4.1_022 | 1.12.2 | Forge | Legacy | Incomplete rewrite — unique additions are the `extended` endpoint |
| 5.0.0 | 1.21.1 | 21.1.2 | Stable | Full 1.7.10 stock catalogue on NeoForge |
| 5.1.0 | 1.21.1 | 21.1.2 | Stable | Full 1.7.10 parity + 1.12.2 wind on NeoForge |
| 5.1.1 | 1.21.1 | 21.1.2 | Stable | Client asset-path fixes |
| 5.1.2 | 1.21.1 | 21.1.2 | Stable | Rail corner shapes + digger texture |
| 5.1.3 | 1.21.1 | 21.1.2 | Stable | Digger atlas texture + client smoke gate |
| 5.1.4 | 1.21.1 | 21.1.2 | Stable | MTC packet registration + container fixes |
| **5.1.5** | **1.21.1** | **21.1.2** | **Stable** | Fix world-join disconnect (recipe codec NPE) |
| 5.1.6 | 1.21.1 | 21.1.2 | Stable | Recipe-book category warnings silenced; client smoke v2 |
| 5.1.7 | 1.21.1 | 21.1.2 | Stable | Sunk-train renderer fix; tc_rail BER strips (no black plate); turn steering |
| 5.1.8 | 1.21.1 | 21.1.2 | Stable | Sound paths fixed (34 events); OpenSpec synced to reality |
| 5.2.0 | **1.21.1** | **21.1.2** | **Stable (final)** | Rail cutout + textures, tc_rail winding/NoCull, dead bogie removed, deprecated API migrated |
| **5.2.1** | **1.21.1** | **21.1.2** | **Stable (final)** | Click-refuel voiding fix |
| **5.2.2** | **1.21.1** | **21.1.2** | **Stable (final)** | Coupling break + connector UUID/distance; atomic curve placement |
| **5.2.3** | **1.21.1** | **21.1.2** | **Stable (final)** | Signal scan staggered per perf spec |
| **5.2.4** | **1.21.1** | **21.1.2** | **Stable (final)** | Zeppelin fuel gates; track lock-steal; canister creative guard; energy scan skip |
| **5.2.5** | **1.21.1** | **21.1.2** | **Stable (final)** | Retrogen double-ore + lost-flag fixes |
| **5.2.6** | **1.21.1** | **21.1.2** | **Stable (final)** | Electric drain lookup cached |
| **5.2.7** | **1.21.1** | **21.1.2** | **Stable (final)** | Assembly Table title translation key |
| **5.2.8** | **1.21.1** | **21.1.2** | **Stable (final)** | Mount restriction enforced on all paths |
| **5.2.9** | **1.21.1** | **21.1.2** | **Stable (final)** | Entity capabilities cover all 188 stock types |
| **5.2.10** | **1.21.1** | **21.1.2** | **Stable (final)** | JEI category backgrounds use existing GUI textures |
| **5.2.11** | **1.21.1** | **21.1.2** | **Stable (final)** | Armor layer textures + dyeable wiring + mineable tags |
| **5.2.12** | **1.21.1** | **21.1.2** | **Stable (final)** | FOLM1B sound entry (was silent) |
| **5.2.13** | **1.21.1** | **21.1.2** | **Stable (final)** | Partial curve NBT no longer throws on tile load |
| **5.2.14** | **1.21.1** | **21.1.2** | **Stable (final)** | Track Layer curve length capped at 256 blocks |
| **5.2.15** | **1.21.1** | **21.1.2** | **Stable (final)** | Station track clears stale cart lock |
| **5.2.16** | **1.21.1** | **21.1.2** | **Stable (final)** | Restriction gates fuel+connector clicks |
| **5.2.17** | **1.21.1** | **21.1.2** | **Stable (final)** | Coupling same-consist ring + false-success fixes |
| **5.2.18** | **1.21.1** | **21.1.2** | **Stable (final)** | 44-ton skin order deterministic |
| **5.2.19** | **1.21.1** | **21.1.2** | **Stable (final)** | Liquid blocks + buckets for oil/diesel/refined fuel |
| **5.2.20** | **1.21.1** | **21.1.2** | **Stable (final)** | Signal per-cart snapshots, battery dirty, config wiring/dead-key removal |
| **5.2.21** | **1.21.1** | **21.1.2** | **Stable (final)** | Distillery facing property + blockstate variants |
| **5.2.22** | **1.21.1** | **21.1.2** | **Stable (final)** | Coupling setter detach + spawn-egg owner |
| **5.2.23** | **1.21.1** | **21.1.2** | **Stable (final)** | gen_stock.py regen drift fixed (tooling) |
| **5.2.24** | **1.21.1** | **21.1.2** | **Stable (final)** | MTC grabbers see override trains; sync only on change |
| **5.2.25** | **1.21.1** | **21.1.2** | **Stable (final)** | Lazy sound table; cloned model pose arrays |
| **5.2.26** | **1.21.1** | **21.1.2** | **Stable (final)** | gen_stock collision guards unconditional (tooling) |
| **5.2.27** | **1.21.1** | **21.1.2** | **Stable (final)** | Generator/converter guards: unknown-superclass raise, int(rows), else-strip, GL catch-all (tooling) |
| **5.2.28** | **1.21.1** | **21.1.2** | **Stable (final)** | Canister IFluidHandlerItem capability; seat claim on addPassenger |
| **5.2.29** | **1.21.1** | **21.1.2** | **Stable (final)** | TMT asset cleanup: UV clamp + duplicate-quad removal (29 models) |

## Release Plan (see `openspec/`)

### 5.0.0-alpha3: Harness + perf (done)
- Test harness (Layer 0 + Layer 1), CI gate on `mise run check`
- Foundation cleanup, perf pass, code-quality gates

### 5.0.0 stable: Catalogue (shipped)
- Full 1.7.10 stock catalogue ported, every stock tested + eyeballed
- Electric stock on internal FE (catenary in parity)

### Post-5.0.0: Full parity
- Exact 1:1 with the 1.7.10 original: MTC, PDM, zeppelins, digger, overhead
  lines, advancements, config, audio reintroduction

### Final: Extended
- Plus every addition unique to the incomplete 1.12.2 version

## Dependencies
- NeoForge 21.1.2 (for 1.21.1)
- Java 21+
- JEI (optional, for recipe viewing)

## Distribution
- GitHub Releases
- CurseForge
- Modrinth

## Build Artifacts
```
Traincraft-5.2.29.jar
```
