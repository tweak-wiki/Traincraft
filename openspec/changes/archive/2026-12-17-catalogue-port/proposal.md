# Change: Catalogue Port

## Why

5.0.0 scope is the full 1.7.10 stock catalogue (219 TMT model files + 132
`.mtb` sources). Current state: 5 entities with stub renderers that draw no
geometry. The port is mechanical per stock but the model pipeline is unproven —
spike first, then bulk.

## What

1. `docs/STOCK_INVENTORY.md`: every `models/*.java` → port-as-stock /
   port-as-part / cut-with-reason
2. Spike: convert 3 representative models (box-only, trapezoid-heavy,
   color-variant) to 1.21 `LayerDefinition` models rendering in-client;
   decide converter-script vs BlockBench-remodel; resolve color variants
3. Replace 5 stub renderers with real baked models (proves pipeline end to end)
4. Bulk port loop per stock slice (mod-completion: Per-stock port slice),
   batched by family (steam/diesel/electric/carts), manifest updated per batch
5. Electric stock on internal FE storage (no catenary)
6. Release acceptance per mod-completion: 5.0.0 acceptance

## Scope

- Specs touched: `mod-completion` (inventory → acceptance)
- Depends on: `test-harness-foundation` (harness must be green first)
- Out: everything in mod-completion: Explicitly out of scope

## Risks

- TMT trapezoids/cylinders have no vanilla equivalent → spike may conclude
  custom `ModelBox` quads or simplified geometry; decision recorded here
- 219 files ≠ 219 stock; inventory may reveal the true count is far lower
  (bogies/tenders/parts) — bulk estimate follows inventory, not file count
- Texture gaps: legacy textures may be missing for some models → inventory
  flags them; stock without texture cannot merge (Layer 0 fails)
- Eyeball bottleneck: every stock needs human visual sign-off; batch
  eyeball sessions per family to keep flow
