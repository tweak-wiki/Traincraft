# Model pipeline (catalogue port)

## Decision

Build-time conversion, not remodelling: `tools/convert_model.py` parses each
1.7.10 TMT model (`models/<Name>.java`, straight-line constructors, zero
control flow) and bakes it to `src/main/resources/assets/traincraft/tmt/<slug>.json`.
One generic renderer (`TCStockRenderer` + `TMTModel`) serves all stock.

Why not the alternatives:

- **Vanilla `CubeListBuilder`**: cannot express TMT `ShapeBox` corner bevels
  (16,195 calls across 122 files) or trapezoids. Approximation would visibly
  melt every boiler, cab, and nose.
- **BlockBench remodelling**: 225 models by hand is months of artist time for a
  worse result than exact conversion.
- **Runtime parsing**: zero benefit; the bake is deterministic and reviewable.

## What the converter replicates (from vendored `fexcraft.tmt.slim`)

- `addBox`/`addShapeBox`/`addTrapezoid`/`addFlexTrapezoid`: same 8 vertices,
  same 6 UV rects (including the UV dimension rounding), same mirror flip.
  Vanilla `ModelRenderer` parts (9 models): no expansion epsilon, radian angles.
- Techne `setRotation(part, x, y, z)` helpers resolved to target parts.
- Lightmap-disabled parts (fireboxes, 43 models) tagged `glow` → fullbright.
- Part transforms: `T·Ry·Rz·Rx` in degrees (`ModelRendererTurbo`),
  `T·Rz·Ry·Rx` in radians (`CustomModelRenderer`/vanilla).
- Entity transform from each 1.7.10 entity: `modelOffsets()`,
  `modelRotations()` (X, Y, Z call order), `getRenderScale()`.
- `render()` composition: sub-model (bogie/truck) fields with their GL
  translate/scale/rotate and texture binds become extra JSON groups. No model
  nests deeper than one level; no entity overrides bogie skins (verified).

## Per-stock slice

1. `mise run convert-model ModelX` (no WARN lines), then
   `mise run preview-model <slug> [<skin.png>]` and eyeball the render.
2. Entity: `getTmtModel()`, `getModelOffset/Rotation/Scale()`, `registerSkins()`
   copied from the 1.7.10 entity's `registerSkins()`.
3. Register `TCStockRenderer` for the entity type; add item, recipe, lang.
4. Animated parts (only Builder rotor, GP40 fans, BR80 valve gear) rest at 0
   until the entity overrides `getAnimatedAngle(part)`.

## Known limits

- Seasonal `if (isHoliday())` binds are ignored; output is the default branch.
- `cd151_rear_bogie.png` is referenced but exists nowhere (dangling in 1.7.10
  too); it is a copy of the front-truck art.
- Bogies are baked into stock visuals; `EntityBogie` is not spawned per car.
- Some originals map panels to empty texture space (e.g. Heavy Steam);
  the converter reproduces those holes exactly (verified byte-identical
  textures) — 1.7.10 cutout-culled the same faces.
- In-client pixels still need a GPU drive-through (spike verified by renderer).
