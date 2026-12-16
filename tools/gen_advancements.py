#!/usr/bin/env python3
"""Generate the 37 parity advancement JSONs + lang keys from 1.7.10 data.

Tables below are extracted verbatim from Traincraft 1.7.10 (branch 1.7):
AchievementIDs (trigger items), AchievementHandler (tree/icons), en_US.lang
(titles/descriptions). Minecart items resolve via EnumTrains + stock_manifest.

Deviations: zeppelin.json uses the impossible trigger + balloon icon until the
zeppelin slice lands (items don't exist yet); minecartPassengerBlue maps to
passenger_car_1 (same ModelPassenger6, renamed in the catalogue).

Usage: python3 tools/gen_advancements.py [--tc1710 PATH]
"""
import json
import os
import re
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))

# enum -> trigger items (B: prefix = block)
ACH = {
    'steel': ['steel'],
    'stake': ['stake'],
    'dieselFuel': ['diesel'],
    'electMotor': ['electmotor'],
    'dieselEngine': ['dieselengine'],
    'firebox': ['firebox', 'ironFirebox'],
    'zeppelin': ['zeppelin', 'airship'],
    'smallSteam': ['minecartLoco3'],
    'normalSteam': ['minecartPower', 'minecartLocoBR01_DB', 'minecartLocoBR80_DB',
                    'minecartLocoEr', 'minecartLocoForneyRed', 'minecartLocomogulBlue'],
    'passenger': ['minecartPassenger5', 'minecartPassengerBlue', 'minecartPassenger2',
                  'minecartCaboose', 'minecartCaboose3', 'minecartPassenger7',
                  'minecartPassenger8_1class_DB', 'minecartPassenger9_2class_DB'],
    'freight': ['minecartChest', 'minecartGrain', 'minecartWood', 'minecartFreightCart2',
                'minecartOpenWagon', 'minecartBoxCartUS', 'minecartFreightCartSmall',
                'minecartFreightCartUS', 'minecartFreightCenterBeam_Empty',
                'minecartFreightCenterBeam_Wood_1', 'minecartFreightCenterBeam_Wood_2',
                'minecartFreightClosed', 'minecartFreightGondola_DB', 'minecartFreightHopperUS',
                'minecartFreightOpen2', 'minecartFreightTrailer', 'minecartFreightWagon_DB',
                'minecartFreightWellcar', 'minecartFreightWood2'],
    'liquid': ['minecartWatertransp', 'minecartTankWagon', 'minecartTankWagon2',
               'minecartTankWagon_DB', 'minecartTankWagonUS'],
    'tender': ['minecartTender', 'minecartTenderBR01_DB', 'minecartTenderEr',
               'minecartSteamRedTender'],
    'diesel': ['minecartGP7Red', 'minecartShunter', 'minecartChmE3', 'minecartCD742',
               'minecartKof_DB', 'minecartLocoSD70', 'minecartV60_DB'],
    'tram': ['minecartTramWood'],
    'fast': ['minecartVL10', 'minecartBR_E69'],
    'workCart': ['minecartWork', 'minecartCabooseWork'],
    'builder': ['minecartBuilder'],
    'jukebox': ['minecartJukeBoxCart'],
    'openHearth': ['B:openFurnaceIdle'],
    'trainWB': ['B:trainWorkbench'],
    'assemblyTable': ['B:assemblyTableI', 'B:assemblyTableII', 'B:assemblyTableIII'],
    'engineer': ['overalls', 'hat', 'jacket'],
    'woodenParts': ['woodenBogie', 'woodenCab', 'woodenFrame', 'seats'],
    'ironParts': ['ironBogie', 'ironBoiler', 'ironCab', 'ironChimney', 'ironFirebox',
                  'ironFrame'],
    'steelParts': ['bogie', 'steelcab', 'steelchimney', 'steelframe', 'boiler',
                   'firebox'],
    'plastic': ['rawPlastic'],
    'fineCopperWire': ['copperWireFine'],
    'electronicCircuit': ['electronicCircuit'],
    'generator': ['generator'],
    'cherepanov': ['minecartLocoCherepanov'],
    'minetrain': ['minecartLocoMineTrain'],
    'flatCart': ['minecartFlatCart', 'minecartFlatCart_DB', 'minecartFlatCartLogs_DB',
                 'minecartFlatCartRail_DB', 'minecartFlatCartSU', 'minecartFlatCartUS',
                 'minecartFlatCartWoodUS'],
    'mail': ['minecartMailWagon_DB'],
    'caboose': ['minecartCaboose', 'minecartCaboose3', 'minecartCabooseWork'],
    'stockCar': ['minecartStockCar', 'minecartDRWGStockCar'],
    'distilationTower': ['B:distilIdle'],
}

# enum -> (key, parent_enum|None, icon, special?)
TREE = {
    'trainWB': ('trainWB', None, 'B:trainWorkbench', False),
    'woodenParts': ('woodenParts', 'trainWB', 'woodenBogie', False),
    'ironParts': ('ironParts', 'trainWB', 'ironBogie', False),
    'steelParts': ('steelParts', 'trainWB', 'bogie', False),
    'firebox': ('firebox', 'ironParts', 'firebox', False),
    'zeppelin': ('zeppelin', 'firebox', 'airship', False),
    'smallSteam': ('smallSteam', 'firebox', 'minecartLoco3', False),
    'normalSteam': ('normalSteam', 'firebox', 'minecartPower', False),
    'openHearth': ('openHearth', None, 'B:openFurnaceActive', False),
    'steel': ('steel', 'openHearth', 'steel', False),
    'stake': ('stake', 'steel', 'stake', False),
    'dieselEngine': ('dieselEngine', 'steel', 'dieselengine', False),
    'diesel': ('dieselLoco', 'dieselEngine', 'minecartCD742', False),
    'distilationTower': ('distilationTower', None, 'B:distilActive', False),
    'dieselFuel': ('dieselFuel', 'distilationTower', 'diesel', False),
    'plastic': ('plastic', 'distilationTower', 'rawPlastic', False),
    'fineCopperWire': ('fineCopperWire', 'plastic', 'copperWireFine', False),
    'electronicCircuit': ('electronicCircuit', 'fineCopperWire', 'electronicCircuit', False),
    'generator': ('generator', 'electronicCircuit', 'generator', False),
    'electMotor': ('electMotor', 'electronicCircuit', 'electmotor', False),
    'tram': ('tram', 'electMotor', 'minecartTramWood', False),
    'fast': ('fast', 'electMotor', 'minecartVL10', False),
    'engineer': ('engineer', None, 'overalls', False),
    'assemblyTable': ('assemblyTable', None, 'B:assemblyTableI', False),
    'passenger': ('passenger', 'assemblyTable', 'minecartPassenger2', False),
    'freight': ('freight', 'assemblyTable', 'minecartChest', False),
    'liquid': ('liquid', 'assemblyTable', 'minecartWatertransp', False),
    'tender': ('tender', 'assemblyTable', 'minecartTender', False),
    'workCart': ('workCart', 'assemblyTable', 'minecartWork', True),
    'builder': ('builder', 'assemblyTable', 'minecartBuilder', False),
    'jukebox': ('jukebox', 'assemblyTable', 'minecartJukeBoxCart', True),
    'minetrain': ('minetrain', 'assemblyTable', 'minecartMineTrain', False),
    'cherepanov': ('cherepanov', 'assemblyTable', 'minecartLocoCherepanov', False),
    'mail': ('mail', 'assemblyTable', 'minecartMailWagon_DB', False),
    'stockCar': ('stockcar', 'assemblyTable', 'minecartStockCar', False),
    'caboose': ('caboose', 'assemblyTable', 'minecartCaboose', False),
    'flatCart': ('flatCart', 'assemblyTable', 'minecartFlatCartRail_DB', False),
}

# key -> (title, description), verbatim 1.7.10 text
LANG = {
    'trainWB': ('Train workbench', 'Benchmarking 2.0!'),
    'woodenParts': ('Wooden parts', 'Early parts!'),
    'ironParts': ('Iron parts', 'Stronger parts!'),
    'steelParts': ('Steel parts', 'Strongest parts!'),
    'firebox': ('Firebox', 'A new fireplace!'),
    'zeppelin': ('Zeppelin', "Let's fly!"),
    'smallSteam': ('Small locomotive', 'Small duty!'),
    'normalSteam': ('Steam locomotive', 'Steam era!'),
    'openHearth': ('Open Hearth Furnace', 'Hot topic 2.0!'),
    'steel': ('Steel', 'Something harder!'),
    'stake': ('Stake', 'Lets build trains!'),
    'dieselEngine': ('Diesel engine', 'More horse power!'),
    'dieselLoco': ('Diesel locomotive', 'Bigger topic!'),
    'distilationTower': ('Distillation tower', 'Refining!'),
    'dieselFuel': ('Diesel', 'A new fuel!'),
    'plastic': ('Plastic', 'Endless uses!'),
    'fineCopperWire': ('Fine wires', 'Wire the world!'),
    'electronicCircuit': ('Electronic circuit', 'Silicon valley!'),
    'generator': ('Generator', 'Generate electricity!'),
    'electMotor': ('Electric motor', 'Electric revolution!'),
    'tram': ('Tram', 'Riding on the street!'),
    'fast': ('High speed train', 'In a hurry!'),
    'engineer': ('Engineers clothes', 'A true trainman!'),
    'assemblyTable': ('Assembly table', 'New crafting possibilities!'),
    'passenger': ('Passenger car', 'Public transportation!'),
    'freight': ('Freight car', 'More space!'),
    'liquid': ('Liquid car', 'Liquid on the move!'),
    'tender': ('Tender', 'Long distance ride!'),
    'workCart': ('Work car', 'Never stop crafting!'),
    'builder': ('Builder', "Let's dig!"),
    'jukebox': ('Jukebox', 'Music, music everywhere!'),
    'minetrain': ('Mine hauler', 'To the mine!'),
    'cherepanov': ('Cherepanov', 'One of the firsts!'),
    'mail': ('Mail', 'Mail via rail!'),
    'stockcar': ('Stock car', 'Mobs on rails!'),
    'caboose': ('Caboose', 'The last one!'),
    'flatCart': ('Flat car', 'Flat like a pancake!'),
}

PARTS = {
    'steel': 'steel_ingot', 'stake': 'wrench', 'electmotor': 'engine_electric',
    'dieselengine': 'engine_diesel', 'firebox': 'steel_firebox',
    'ironFirebox': 'firebox_iron', 'woodenBogie': 'bogie_wood',
    'woodenCab': 'cab_wood', 'woodenFrame': 'frame_wood', 'seats': 'seats',
    'ironBogie': 'bogie_iron', 'ironBoiler': 'boiler_iron', 'ironCab': 'cab_iron',
    'ironChimney': 'chimney_iron', 'ironFrame': 'frame_iron', 'bogie': 'steel_bogie',
    'steelcab': 'steel_cabin', 'steelchimney': 'steel_chimney',
    'steelframe': 'steel_frame', 'boiler': 'boiler_steel',
    'rawPlastic': 'plastic', 'copperWireFine': 'fine_copper_wire',
    'electronicCircuit': 'circuit', 'generator': 'generator',
    'overalls': 'overalls', 'hat': 'hat', 'jacket': 'jacket',
}
BLOCKS = {
    'openFurnaceIdle': 'open_hearth_furnace', 'openFurnaceActive': 'open_hearth_furnace',
    'trainWorkbench': 'train_workbench', 'assemblyTableI': 'assembly_table_i',
    'assemblyTableII': 'assembly_table_ii', 'assemblyTableIII': 'assembly_table_iii',
    'distilIdle': 'distillery', 'distilActive': 'distillery',
}
# minecart -> egg manual fixes (same model, renamed in catalogue)
MANUAL = {'minecartPassengerBlue': 'passenger_car_1_spawn_egg'}


def load_minecart_map(tc1710):
    with open(os.path.join(tc1710, 'src/main/java/train/common/library/EnumTrains.java')) as f:
        et = f.read()
    links = re.findall(r'(\w+)\.class,\s*ItemIDs\.(\w+)\.item', et)
    with open(os.path.join(ROOT, 'tools/stock_manifest.json')) as f:
        man = json.load(f)
    ent2eid = {}
    for eid, info in man.items():
        entity = info['entity']
        if entity in ent2eid:
            raise SystemExit(f'duplicate entity mapping for {entity}: {ent2eid[entity]} vs {eid}')
        ent2eid[entity] = eid
    out = {}
    for cls, mc in links:
        if cls in ent2eid:
            out[mc] = ent2eid[cls] + '_spawn_egg'
    out.update(MANUAL)
    return out


def resolve(ref, mcmap, enum=None):
    try:
        if ref.startswith('minecart'):
            if ref not in mcmap:
                raise SystemExit(f'unmapped minecart: {ref}' + (f' (advancement {enum})' if enum else ''))
            return 'traincraft:' + mcmap[ref]
        if ref.startswith('B:'):
            return 'traincraft:' + BLOCKS[ref[2:]]
        return 'traincraft:' + PARTS[ref]
    except KeyError:
        raise SystemExit(f'unmapped ref {ref!r}' + (f' for advancement {enum}' if enum else ''))


def main():
    import argparse
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--tc1710', default='/tmp/tc1710')
    tc1710 = parser.parse_args().tc1710
    mcmap = load_minecart_map(tc1710)
    advdir = os.path.join(ROOT, 'src/main/resources/data/traincraft/advancement')
    os.makedirs(advdir, exist_ok=True)
    for stale in os.listdir(advdir):
        if stale.endswith('.json'):
            os.remove(os.path.join(advdir, stale))
    with open(langp) as f:
        lang = json.load(f)
    for stale in [k for k in lang if k.startswith('advancement.traincraft.')]:
        del lang[stale]
    seen = set()
    n = 0
    for enum, items in ACH.items():
        key, parent, icon, special = TREE[enum]
        lid = key.lower()
        if lid in seen:
            raise SystemExit('id collision: ' + lid)
        seen.add(lid)
        if enum == 'zeppelin':
            # Items land with the zeppelin slice; impossible until then.
            criteria = {'locked': {'trigger': 'minecraft:impossible'}}
            icon_id = 'traincraft:balloon'
        elif enum == 'dieselFuel':
            criteria = {'obtain': {'trigger': 'traincraft:obtain', 'conditions': {
                'item': {'items': ['traincraft:canister']},
                'fluid': 'traincraft:diesel'}}}
            icon_id = 'traincraft:canister'
            ids = sorted(set(resolve(r, mcmap, enum) for r in items))
            cond = {'item': {'items': ids}}
            criteria = {'obtain': {'trigger': 'traincraft:obtain', 'conditions': cond}}
            icon_id = resolve(icon, mcmap, enum)
        display = {
            'icon': {'id': icon_id},
            'title': {'translate': f'advancement.traincraft.{lid}'},
            'description': {'translate': f'advancement.traincraft.{lid}.desc'},
            'frame': 'challenge' if special else 'task',
            'show_toast': True, 'announce_to_chat': True, 'hidden': False,
        }
        adv = {}
        if parent is None:
            display['background'] = 'minecraft:textures/gui/advancements/backgrounds/adventure.png'
        else:
            adv['parent'] = 'traincraft:' + TREE[parent][0].lower()
        adv['display'] = display
        adv['criteria'] = criteria
        with open(os.path.join(advdir, lid + '.json'), 'w') as f:
            json.dump(adv, f, indent=2)
            f.write('\n')
        title, desc = LANG[key]
        lang[f'advancement.traincraft.{lid}'] = title
        lang[f'advancement.traincraft.{lid}.desc'] = desc
        n += 1
    with open(langp, 'w', encoding='utf-8') as f:
        json.dump(lang, f, indent=2, ensure_ascii=False)
        f.write('\n')
    print(f'wrote {n} advancements + {2 * n} lang keys')


if __name__ == '__main__':
    main()
