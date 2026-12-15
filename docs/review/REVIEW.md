# Code review triage — 2026-12-15

External review (`findings-2026-12-15.txt`, 1642 findings) verified finding by
finding against `6f144937`, in 11 parallel batches plus human verification of
all 13 critical-location findings and spot-checks of high-severity verdicts.

## Tally

| Verdict | Count |
|---|---|
| CONFIRMED | 1124 |
| REFUTED | 490 |
| UNCERTAIN (needs runtime proof) | 28 |

## Method

- Each finding was located in current code by content (review line numbers had
  drifted in places) and judged strictly: CONFIRMED only when the defect is
  factually present; REFUTED when the code differs, the claim misreads an API,
  or the finding targets non-executed code.
- `verdicts.json` is the machine-readable index: every finding + verdict +
  one-line evidence. Uncertain items are marked ⚠️UNVERIFIED in their issue.
- Human overrides applied on top of agent verdicts (`verdicts.json` evidence
  notes them): the JUnit-launcher claim was refuted empirically (tests run and
  report), and two findings had severity corrections.

## Why so many REFUTED

~460 findings target `models/*.java` as if it were runtime code (per-frame
allocation, GL/lightmap state, NPE-on-render, missing `@Override`). Those
files are 1.7.10-era Techne sources used only as input to
`tools/convert_model.py`, which bakes static JSON into
`assets/traincraft/tmt/`. They are never compiled or executed. Runtime-
behavior findings there are marked `INVALID-RUNTIME`. Geometry/UV/count
findings were judged on the merits since the converter bakes them verbatim.

## Issues

35 subsystem issues were filed from the confirmed set, plus this triage
record. Each issue lists its findings with verification evidence; critical
and high findings include the full finding text.
