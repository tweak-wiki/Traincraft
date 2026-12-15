# Traincraft Content (5.0.0-alpha3)

Live inventory of the rewrite. The machine-checked source of truth is
`docs/COMPLETION.md`; this file is the human-readable summary.

## Blocks (22)

| Block | Registry Name | Notes |
|:--- |:--- |:--- |
| Assembly Table I/II/III | `traincraft:assembly_table_i/ii/iii` | 10-slot tiered crafting |
| Battery | `traincraft:battery` | 100,000 FE storage |
| Ballast | `traincraft:ballast` | Decorative |
| Bridge Pillar | `traincraft:bridge_pillar` | Decorative |
| Copper Ore | `traincraft:copper_ore` | Worldgen, stone layers |
| Curved Rail | `traincraft:curved_rail` | Bezier multi-block, placed by Track Layer |
| Diesel Generator | `traincraft:generator_diesel` | Burns fuel for FE |
| Distillery | `traincraft:distillery` | Fluid processing, active state |
| Lantern | `traincraft:lantern` | Light source |
| Oil Sand | `traincraft:oil_sand` | Worldgen, sand layers |
| Open Hearth Furnace | `traincraft:open_hearth_furnace` | Smelting, active state + light |
| Petrol Ore | `traincraft:petrol_ore` | Worldgen, stone layers |
| Rail Copper | `traincraft:rail_copper` | 1.2x speed for TC stock |
| Rail Steel | `traincraft:rail_steel` | 1.5x speed for TC stock |
| Signal | `traincraft:signal` | Train detection + redstone |
| Stopper | `traincraft:stopper` | Train buffer |
| Switch Stand | `traincraft:switch_stand` | Track direction state |
| Train Workbench | `traincraft:train_workbench` | 3x3 positional crafting |
| Water Wheel | `traincraft:water_wheel` | FE near water |
| Wind Mill | `traincraft:wind_mill` | FE from sky exposure |

## Items (73 + 13 armor)

### Materials & parts (39 simple items)

Steel Ingot, Steel Dust, Coal Dust, Graphite, Copper Ingot, Plastic,
Fine Copper Wire, Fuel, plus 31 train parts: Steel Firebox/Bogie/Frame/Cabin/
Chimney, Balloon, Bogie Iron/Wood, Boiler Iron/Steel, Cab Iron/Wood, Camshaft,
Chimney Iron, Circuit, Controls, Cylinder, Engine Diesel/Electric/Steam,
Fiberglass Plate, Firebox Iron, Frame Iron/Wood, Piston, Propeller, Reinforced
Plate, Seats, Signal Part, Transformer, Transmission.

### Block items (21)

One per placeable block (all except Curved Rail, which is tool-placed).

### Tools (9)

- **Wrench** — rotates blocks
- **Canister** — real fluid container (typed component, 16,000 mB)
- **Connector** — links rolling stock (200 durability)
- **Skin Changer** — cycles rolling stock skins
- **Chunk Loader Activator** — force loads chunks (real tickets in perf-pass)
- **Track Layer** — two-click Bezier curves between rails; sneak+click removes
- **Guide** — opens the guide book
- **ATO Card** — automatic train operation config (behavior in parity)
- **Wireless Transmitter** — remote signaling (behavior in parity)

### Spawn eggs (185)

Full 1.7.10 catalogue: 39 steam, 20 diesel, 13 electric, 17 tenders, 42 freight,
9 tank wagons, 25 passenger cars, 20 carts. (Bogie has no egg.)

## Armor (13)

Engineer's set (overalls/jacket/hat), Ticketman set (jacket/pants/hat, dyeable),
Driver set (jacket/pants/hat, dyeable), Composite Suit (head/chest/pants/feet).

## Fluids (3)

Oil, Refined Fuel, Diesel — source + flowing + FluidType each.

## Block entities (13)

Distillery, Assembly Table I/II/III, Train Workbench, Open Hearth Furnace,
Water Wheel, Wind Mill, Diesel Generator, Battery, Signal, Switch Stand,
Curved Rail. Tickers: distillery, furnace, generators, signal (server-side);
assembly/workbench/battery/curved rail do not tick.

## Entities (5)

Locomotive Steam Small (burn/water/temperature, whistle hook), Locomotive
Diesel Small (fuel tank), Freight Cart (27-slot chest), Passenger Cart, Bogie.
Framework: W/S throttle, fuel gating, coupling spring + NBT-persistent links,
driver HUD, per-rail speed multipliers, curve following.

## World generation

Copper Ore (vein 6, y 5–50), Petrol Ore (vein 14, y 10–50), Oil Sand (vein 10,
y 25–75).

## Recipes (77 JSONs)

Vanilla crafting, smelting/blasting, distillery (oil chain), three
assembly-table tiers, train workbench positional. Types: `distillery`,
`assembly_table`, `train_workbench`, vanilla smelting.

## Systems

FE energy, guide book (blocks/items/entities/recipes tabs), JEI categories for
all three custom types, armor dyeing. Audio: deferred post-5.0.0 — interaction
hooks are in place and silent (`openspec/` change `full-parity` task 14).
