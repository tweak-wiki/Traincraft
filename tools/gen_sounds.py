#!/usr/bin/env python3
"""Generate the parity sound registry + per-stock sound table + sounds.json.

Reads 1.7.10 EnumSounds (horn/run/idle per entity class), sounds.json (stream
flags) and the ogg files, plus stock_manifest for class->eid mapping. Emits:
- src/main/java/traincraft/sound/TCSounds.java (34 SoundEvent registrations)
- src/main/java/traincraft/sound/TCSoundTable.java (eid -> SoundSet)
- src/main/resources/assets/traincraft/sounds.json
- src/main/resources/assets/traincraft/sounds/*.ogg (copied)

Skips EnumSounds.locoSpeedGrey (commented out upstream). Fails loudly on
class->eid conflicts or missing oggs.

Usage: python3 tools/gen_sounds.py [--tc1710 PATH]
"""
import json
import os
import re
import shutil
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SKIP = {'locoSpeedGrey'}


_const_used = {}


def const(name):
    # Java identifiers cannot start with a digit (742_horn -> S742_HORN)
    # and may only contain letters, digits, _ and $.
    if not name:
        raise SystemExit('empty sound event name in upstream data')
    sanitized = re.sub(r'[^A-Za-z0-9_]', '_', name.upper())
    ident = 'S' + sanitized if sanitized[0].isdigit() else sanitized
    prev = _const_used.setdefault(ident, name)
    if prev != name:
        raise SystemExit(f'sound events {prev!r} and {name!r} collide as Java identifier {ident}')
    return ident


def main():
    import argparse
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--tc1710', default='/tmp/tc1710')
    tc1710 = parser.parse_args().tc1710
    with open(os.path.join(ROOT, 'tools/stock_manifest.json')) as f:
        man = json.load(f)
    ent2eid = {}
    for eid, info in man.items():
        entity = info['entity']
        if entity in ent2eid:
            raise SystemExit(f'duplicate entity mapping for {entity}: {ent2eid[entity]} vs {eid}')
        ent2eid[entity] = eid

    with open(os.path.join(tc1710, 'src/main/java/train/common/library/EnumSounds.java')) as f:
        src = f.read()
    rows = re.findall(r'^\t(\w+)\((Entity\w+)\.class,\s*"([\w-]+)",\s*([\d.]+)F,\s*"([\w-]+)",\s*'
                      r'([\d.]+)F,\s*(\d+),\s*"([\w-]+)",\s*([\d.]+)F,\s*(\d+),\s*(true|false)\)',
                      src, re.M)
    expected = len(re.findall(r'^\t\w+\(Entity\w+\.class,', src, re.M)) - len(SKIP)
    if not rows or len(rows) != expected:
        raise SystemExit(f'EnumSounds parse: matched {len(rows)} rows, expected {expected}; '
                         'upstream format may have changed')
    table = {}
    for name, cls, horn, horn_vol, run, run_vol, run_len, idle, idle_vol, idle_len, tiers in rows:
        if name in SKIP:
            continue
        if cls not in ent2eid:
            raise SystemExit(f'unmapped sound class: {cls} ({name})')
        eid = ent2eid[cls]
        try:
            entry = (horn, float(horn_vol), run, float(run_vol), int(run_len),
                     idle, float(idle_vol), int(idle_len), tiers)
        except ValueError:
            raise SystemExit(f'bad numeric sound value for {name} ({cls})')
        if eid in table and table[eid][1] != entry:
            raise SystemExit(f'sound conflict for {eid}: {table[eid][0]} vs {name}')
        table[eid] = (name, entry)

    with open(os.path.join(tc1710, 'src/main/resources/assets/tc/sounds.json')) as f:
        up = json.load(f)
    oggdir = os.path.join(tc1710, 'src/main/resources/assets/tc/sounds')
    outdir = os.path.join(ROOT, 'src/main/resources/assets/traincraft/sounds')
    os.makedirs(outdir, exist_ok=True)
    sounds = {}
    for event, spec in sorted(up.items()):
        if len(spec['sounds']) != 1:
            raise SystemExit(f'multi-sound event: {event}')
        snd = spec['sounds'][0]
        f = snd['name'] + '.ogg'
        if not os.path.exists(os.path.join(oggdir, f)):
            raise SystemExit(f'missing ogg: {f}')
        shutil.copyfile(os.path.join(oggdir, f), os.path.join(outdir, f))
        sounds[event] = {'category': 'master',
                         'sounds': [{'name': f'traincraft:{snd["name"]}', 'stream': snd['stream']}]}
    for stale in os.listdir(outdir):
        if stale.endswith('.ogg') and not os.path.exists(os.path.join(oggdir, stale)):
            os.remove(os.path.join(outdir, stale))
    with open(os.path.join(ROOT, 'src/main/resources/assets/traincraft/sounds.json'), 'w') as f:
        json.dump(sounds, f, indent=2)
        f.write('\n')

    referenced = {part for _, entry in table.values() for part in (entry[0], entry[2], entry[5])}
    unknown = referenced - set(sounds)
    if unknown:
        raise SystemExit(f'EnumSounds references unknown sound events: {sorted(unknown)}')

    pkgdir = os.path.join(ROOT, 'src/main/java/traincraft/sound')
    os.makedirs(pkgdir, exist_ok=True)
    with open(os.path.join(pkgdir, 'TCSounds.java'), 'w') as f:
        f.write('''/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.sound;

import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import traincraft.Traincraft;

// Generated by tools/gen_sounds.py from 1.7.10 sounds.json — do not hand-edit.
public class TCSounds {

    public static final DeferredRegister<SoundEvent> SOUNDS =
            DeferredRegister.create(Registries.SOUND_EVENT, Traincraft.MOD_ID);

''')
        for event in sorted(sounds):
            f.write(f'    public static final DeferredHolder<SoundEvent, SoundEvent> {const(event)}'
                    f' = SOUNDS.register("{event}",\n'
                    f'            () -> SoundEvent.createVariableRangeEvent(\n'
                    f'                    ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, "{event}")));\n')
        f.write('''
    public static void register(IEventBus bus) {
        SOUNDS.register(bus);
    }
}
''')

    with open(os.path.join(pkgdir, 'TCSoundTable.java'), 'w') as f:
        f.write('''/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */

package traincraft.sound;

import net.minecraft.sounds.SoundEvent;

import java.util.Map;

import static traincraft.sound.TCSounds.*;

// Generated by tools/gen_sounds.py from 1.7.10 EnumSounds — do not hand-edit.
// Per-stock horn/run/idle assignment. Stock without an entry is silent, as upstream.
public class TCSoundTable {

    public record SoundSet(SoundEvent horn, float hornVolume, SoundEvent run, float runVolume,
            int runLength, SoundEvent idle, float idleVolume, int idleLength, boolean speedTiers) {
    }

    private static SoundSet set(SoundEvent horn, float hornVolume, SoundEvent run, float runVolume,
            int runLength, SoundEvent idle, float idleVolume, int idleLength, boolean speedTiers) {
        return new SoundSet(horn, hornVolume, run, runVolume, runLength, idle, idleVolume,
                idleLength, speedTiers);
    }

    private static final Map<String, SoundSet> BY_ENTITY = Map.ofEntries(
''')
        lines = []
        for eid in sorted(table):
            name, (horn, horn_vol, run, run_vol, run_len, idle, idle_vol, idle_len, tiers) = table[eid]
            lines.append(
                f'            // {name}\n'
                f'            Map.entry("{eid}", set({const(horn)}.get(), {horn_vol}F, '
                f'{const(run)}.get(), {run_vol}F, {run_len}, {const(idle)}.get(), {idle_vol}F, '
                f'{idle_len}, {tiers}))')
        f.write(',\n'.join(lines) + '\n')
        # Map.ofEntries rejects duplicate keys; entries are unique by construction.
        f.write('''    );

    /** Sound set for an entity id, or null when the stock is silent upstream. */
    public static SoundSet forEntity(String entityId) {
        return BY_ENTITY.get(entityId);
    }
}
''')
    print(f'wrote {len(sounds)} sounds, {len(table)} table entries, {len(sounds)} oggs')


if __name__ == '__main__':
    main()
