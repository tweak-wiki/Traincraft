# Drive-through QA (manual, per release)

Automated tests prove mechanics; this pass proves *feel*. Run on the dev
client (`mise run client`), one flat world, cheats on. Watch TPS (F3 pie is
overkill — `/forge tps` + log spam suffice).

## Loop (~15 min)

1. Place 20 straight rails, spawn steam loco + 2 freight carts.
2. Fuel loco (coal + water bucket), mount, hold W 10s: smooth acceleration,
   no rubber-banding, HUD updates every ~2s only while values change.
3. Connector-link the carts, drive: train stays coupled through start/stop;
   yank one cart 10 blocks away with a piston — no teleport snap.
4. Track Layer curve between two rails: cart with a push traverses the full
   curve without stopping, stuttering, or launching on exit.
5. Distillery: oil sand + coal → refined fuel appears; canister in the
   container slot fills; take it out.
6. Water wheel in water, wind mill in open air, coal in diesel generator:
   all produce FE (check with battery + JEI tooltip or `/forge energy`?);
   no console errors.
7. Break a fueled diesel generator: fuel pops out, no dupes, no voiding.
8. Idle the world 2 min with F3 open: TPS steady 20, no per-tick log spam,
   no chunk-save churn from idle machines (watch `run/logs` growth).

## Sign-off

- [ ] Smooth driving, sane coupling, curves traversed (initials/date: ___)
- [ ] Fluids/energy loop end to end (initials/date: ___)
- [ ] Idle world quiet: TPS 20, no spam (initials/date: ___)
