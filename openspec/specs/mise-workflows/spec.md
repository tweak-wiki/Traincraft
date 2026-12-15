# Mise Workflows

## Purpose

One-word commands for every development loop, identical locally and in CI.
Nobody memorizes Gradle task names or flags.

## Requirements

### Requirement: Canonical task set

`mise.toml` SHALL define these tasks, each with a `description` so
`mise tasks` documents them:

| Task | Does |
|---|---|
| `setup` | `mise install` + Gradle wrapper verify + compile smoke |
| `build` | Full `./gradlew build` (compile + jar) |
| `test` | Layer 0 JUnit suite only (fast, no game boot) |
| `gametest` | Layer 1 headless GameTest suite |
| `check` | `test` + `gametest` + `build`: the release gate |
| `client` | `./gradlew runClient` dev client |
| `server` | `./gradlew runServer` dev server |
| `datagen` | Returns with the first real datagen provider (worldgen is hand-written JSON until then) |
| `clean` | `./gradlew clean` + drop local GameTest output |

#### Scenario: New contributor onboarding

- WHEN a contributor runs `mise install && mise run setup && mise run check`
- THEN they get a pinned JDK, a verified wrapper, and a green/red verdict
  with no other required knowledge

### Requirement: Local equals CI

CI workflows SHALL invoke `mise run <task>` (via `jdx/mise-action`) instead
of raw `./gradlew` commands, so a green local `check` implies a green CI `check`.

#### Scenario: CI drift impossible

- WHEN the build procedure changes
- THEN only `mise.toml` changes, and both local and CI pick it up unmodified

### Requirement: Pinned toolchain

`mise.toml` SHALL pin every tool the build needs, starting with `java = "21"`.
Adding a tool (e.g. a model converter) means pinning it here, not in prose.

#### Scenario: Version skew surfaces immediately

- WHEN a developer's active Java is not 21
- THEN `mise run <task>` uses (or installs) the pinned 21 rather than
  silently building with the wrong toolchain
