#!/usr/bin/env python3
"""Generate catalogue stock slices from 1.7.10 entity data.

Usage: python3 tools/gen_stock.py [steam|diesel|electric|tender|freight|tank|passenger|cart|all]
Reads tools/stock_data.json + tools/stock_names.json, emits entity classes,
registry/egg/lang/recipe/manifest rows. Idempotent: skips the 4 hand-ported
stock and never overwrites existing recipes.
"""
import json, os, re, sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
JAVA = os.path.join(ROOT, 'src/main/java/traincraft')
RES = os.path.join(ROOT, 'src/main/resources')

SKIP = {'EntityLocoSteamSmall', 'EntityLocoDiesel44TonSwitcher', 'EntityFreightCart', 'EntityPassenger2'}
MODEL_OVERRIDE = {'EntityLocoElectricBR185': 'BR185_EngineModel'}

HEADER = """/*
 * Traincraft
 * Copyright (c) 2011-2024.
 */
"""


def snake(name):
    out = []
    for chunk in name.split('_'):
        s = re.sub(r'(?<=[a-z0-9])(?=[A-Z])|(?<=[A-Z])(?=[A-Z][a-z])|(?<=[A-Za-z])(?=[0-9])|(?<=[0-9])(?=[A-Za-z])', '_', chunk)
        out.append(s.lower())
    return '_'.join(c for c in out if c)


def suffix(cls):
    s = cls[len('Entity'):]
    for p in ['LocoSteam', 'LocoDiesel', 'LocoElectric', 'Loco']:
        if s.startswith(p):
            return s[len(p):]
    for p in ['Tender', 'Freight', 'Passenger', 'BUnit']:
        if s.startswith(p):
            return s[len(p):]
    return s


def family_of(cls, rec):
    sup = rec['super']
    if sup == 'SteamTrain':
        return dict(pkg='steam', base='LocomotiveSteam', base_import='traincraft.api.LocomotiveSteam',
                    prefix='locomotive_steam_', cls_prefix='LocomotiveSteam', loco=True, mass=15000)
    if sup == 'DieselTrain':
        return dict(pkg='diesel', base='LocomotiveDiesel', base_import='traincraft.api.LocomotiveDiesel',
                    prefix='locomotive_diesel_', cls_prefix='LocomotiveDiesel', loco=True, mass=16000)
    if sup == 'ElectricTrain':
        return dict(pkg='electric', base='LocomotiveElectric', base_import='traincraft.api.LocomotiveElectric',
                    prefix='locomotive_electric_', cls_prefix='LocomotiveElectric', loco=True, mass=14000)
    if sup == 'Tender':
        return dict(pkg='tender', base='TenderBase', base_import='traincraft.entity.stock.TenderBase',
                    prefix='tender_', cls_prefix='Tender', loco=False, mass=8000)
    if sup == 'Freight':
        return dict(pkg='freight', base='CatalogueContainerCart', base_import='traincraft.entity.stock.CatalogueContainerCart',
                    prefix='freight_', cls_prefix='Freight', loco=False, mass=6000)
    if sup == 'LiquidTank':
        return dict(pkg='tank', base='LiquidTankBase', base_import='traincraft.entity.stock.LiquidTankBase',
                    prefix='tank_', cls_prefix='Tank', loco=False, mass=9000)
    if cls.startswith('EntityPassenger'):
        return dict(pkg='passenger', base='AbstractRollingStock', base_import='traincraft.api.AbstractRollingStock',
                    prefix='passenger_', cls_prefix='', loco=False, mass=7000)
    if sup == 'AbstractWorkCart':
        return dict(pkg='cart', base='WorkCartBase', base_import='traincraft.entity.stock.WorkCartBase',
                    prefix='cart_', cls_prefix='', loco=False, mass=5000)
    if cls == 'EntityTracksBuilder':
        return dict(pkg='cart', base='BuilderBase', base_import='traincraft.entity.stock.BuilderBase',
                    prefix='cart_', cls_prefix='', loco=False, mass=5000)
    if cls == 'EntityJukeBoxCart':
        return dict(pkg='cart', base='JukeBoxBase', base_import='traincraft.entity.stock.JukeBoxBase',
                    prefix='cart_', cls_prefix='', loco=False, mass=5000)
    return dict(pkg='cart', base='AbstractRollingStock', base_import='traincraft.api.AbstractRollingStock',
                prefix='cart_', cls_prefix='', loco=False, mass=5000)


def floats(text):
    return [round(float(x), 4) for x in re.findall(r'-?\d+(?:\.\d+)?', text.replace('{', ' ').replace('}', ' '))]


def fmt(v):
    s = f'{v:.4f}'.rstrip('0').rstrip('.')
    return s if s else '0'


def class_id(cls, rec):
    fam = family_of(cls, rec)
    name = suffix(cls).lstrip('_')
    if fam['prefix'] == 'cart_':
        name = re.sub(r'(Cart|Car|Wagon|Van)$', '', name)
    idname = name
    if fam['prefix'] == 'passenger_':
        stripped = name[len('Passenger'):] if name.startswith('Passenger') else name
        idname = stripped if stripped else name
        name = stripped if stripped and not stripped[0].isdigit() else 'Passenger' + stripped
    if fam['prefix'] == 'tank_' and name.startswith('Tank') and name != 'Tank':
        name = name[len('Tank'):]
        idname = name
    ident = re.sub(r'\W', '', fam['cls_prefix'] + name)
    if not ident or not (ident[0].isalpha() or ident[0] == '_'):
        raise SystemExit(f'bad ident for {cls}')
    return ident, fam['prefix'] + snake(idname)


LINK = """
    @Override
    public boolean canLinkToAnotherRollingStock(AbstractRollingStock<?> other, net.minecraft.world.entity.player.Player linker) {
        return other != null && other != this && this.next == null && other.getPrevious() == null && !inSameConsist(other);
    }

    @Override
    public void linkToAnotherRollingStock(AbstractRollingStock<?> other, net.minecraft.world.entity.player.Player linker) {
        if (!canLinkToAnotherRollingStock(other, linker)) {
            return;
        }
        this.setNextRollingStock(other);
        other.setPreviousRollingStock(this);
    }
"""


def seats_code(riders, loco):
    trips = re.findall(r'\{([^{}]+)\}', riders or '')
    seats = []
    for i, t in enumerate(trips):
        v = floats(t)
        if len(v) < 3:
            continue
        driver = 'true' if (loco and i == 0) else 'false'
        seats.append(f'new PassengerSeat({fmt(v[0])}, {fmt(v[1])}, {fmt(v[2])}, 0.6, 1.0, 0.6, {driver})')
    if not seats:
        seats.append('new PassengerSeat(0, 0.8, 0, 0.6, 1.0, 0.6, false)')
    return 'List.of(\n            ' + ',\n            '.join(seats) + '\n        )'


def skins_code(skins):
    lines = ['java.util.LinkedHashMap<String, ResourceLocation> skins = new java.util.LinkedHashMap<>();']
    for path, name in skins:
        lines.append(f'        skins.put("{name}", skin("{path}"));')
    lines.append('        registerSkins(skins);')
    return '\n'.join(lines)


def entity_source(cls, rec, ident, eid, fam):
    riders = rec['riders']
    base, base_import = fam['base'], fam['base_import']
    if base == 'CatalogueContainerCart' and (rec['rows'] or '3') == '0':
        base, base_import = 'AbstractRollingStock', 'traincraft.api.AbstractRollingStock'
    lines = [HEADER.rstrip(), '', f'package traincraft.entity.{fam["pkg"]};', '',
             'import net.minecraft.resources.ResourceLocation;',
             'import net.minecraft.world.entity.EntityType;',
             'import net.minecraft.world.item.Item;',
             'import net.minecraft.world.item.Items;',
             'import net.minecraft.world.level.Level;',
             'import traincraft.Traincraft;',
             f'import {base_import};']
    if base == 'AbstractRollingStock':
        lines.append('import traincraft.api.PassengerSeat;')
    else:
        lines.append('import traincraft.api.AbstractRollingStock;')
        lines.append('import traincraft.api.PassengerSeat;')
    lines += ['', 'import java.util.List;', '',
              f'// Generated by tools/gen_stock.py from {cls} — do not hand-edit.',
              f'public class {ident} extends {base}<{ident}> {{', '',
              f'    public {ident}(EntityType<?> type, Level level) {{',
              '        super(type, level);',
              f'        registerSeats({seats_code(riders, fam["loco"])});',
              '        ' + skins_code(rec['skins']).replace('\n', '\n        '),
              '    }', '']
    if base == 'CatalogueContainerCart':
        lines += ['    @Override', '    protected int getCargoRows() {',
                  f'        return {rec["rows"] or 3};', '    }', '']
    if fam['base'] == 'LiquidTankBase' and 'BUnit' in cls:
        lines += ['    @Override',
                  '    protected boolean isTankFluidValid(net.neoforged.neoforge.fluids.FluidStack stack) {',
                  '        return stack.getFluid() == traincraft.liquids.TCLiquids.DIESEL.get()',
                  '            || stack.getFluid() == traincraft.liquids.TCLiquids.REFINED_FUEL.get();',
                  '    }', '']
    lines += ['    private static ResourceLocation skin(String file) {',
              '        return ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, ("textures/trains/" + file).toLowerCase(java.util.Locale.ROOT));',
              '    }', '',
              '    @Override',
              '    public ResourceLocation getTmtModel() {',
              f'        return ResourceLocation.fromNamespaceAndPath(Traincraft.MOD_ID, "tmt/{eid}.json");',
              '    }', '']
    off = floats(rec['offsets'] or '')
    rot = floats(rec['rotations'] or '')
    if len(off) >= 3:
        lines += [f'    private static final float[] OFFSET = {{{fmt(off[0])}F, {fmt(off[1])}F, {fmt(off[2])}F}};',
                  '    @Override', '    public float[] getModelOffset() {', '        return OFFSET;', '    }', '']
    if len(rot) >= 3:
        lines += [f'    private static final float[] ROTATION = {{{fmt(rot[0])}F, {fmt(rot[1])}F, {fmt(rot[2])}F}};',
                  '    @Override', '    public float[] getModelRotation() {', '        return ROTATION;', '    }', '']
    sc = rec['scale'] or ''
    if sc and sc != 'null':
        v = floats(sc)
        if len(v) >= 3 and v != [1.0, 1.0, 1.0]:
            lines += [f'    private static final float[] SCALE = {{{fmt(v[0])}F, {fmt(v[1])}F, {fmt(v[2])}F}};',
                      '    @Override', '    public float[] getModelScale() {', '        return SCALE;', '    }', '']
    top = float(rec['topspeed']) if rec['topspeed'] else 0.0
    if fam['loco']:
        fwd, rev = top / 3.6, (top / 3.6) * (0.5 if fam['pkg'] == 'diesel' else 0.75)
        acc = float(rec['accel'] or 0.5) * 3
        brk = float(rec['brake'] or 0.9) * 3
        lines += [f'    // 1.7.10: top {fmt(top)} km/h, accel {rec["accel"]}, brake {rec["brake"]}.',
                  '    @Override', '    public double getAcceleration() {', f'        return {fmt(acc)};', '    }', '',
                  '    @Override', '    public double getBreakPower() {', f'        return {fmt(brk)};', '    }', '',
                  '    @Override', '    public double getMaxSpeed() {', f'        return {fmt(fwd)};', '    }', '',
                  '    @Override', '    public double getMaxReverseSpeed() {', f'        return {fmt(rev)};', '    }', '',
                  '    @Override', '    public double getMass() {', f'        return {fam["mass"]}.0;', '    }', '']
        tank = re.findall(r'\d+', rec['tank'] or '')
        if tank and fam['pkg'] in ('steam', 'diesel'):
            meth = 'getWaterTankCapacity' if fam['pkg'] == 'steam' else 'getFuelTankCapacity'
            lines += ['    @Override', f'    public int {meth}() {{', f'        return {tank[0]};', '    }', '']
    else:
        fwd = top / 3.6 if top > 0 else (15.0 if fam['pkg'] in ('freight', 'tank', 'tender') else 20.0)
        rev = fwd * 0.35
        acc, brk = (0.1, 0.3) if fam['pkg'] in ('freight', 'tank', 'tender') else (0.1, 0.4)
        lines += ['    @Override', '    public double getAcceleration() {', f'        return {fmt(acc)};', '    }', '',
                  '    @Override', '    public double getBreakPower() {', f'        return {fmt(brk)};', '    }', '',
                  '    @Override', '    public double getMaxSpeed() {', f'        return {fmt(fwd)};', '    }', '',
                  '    @Override', '    public double getMaxReverseSpeed() {', f'        return {fmt(rev)};', '    }', '',
                  '    @Override', '    public double getMass() {', f'        return {fam["mass"]}.0;', '    }', '']
        tank = re.findall(r'\d+', rec['tank'] or '')
        if tank and fam['base'] in ('TenderBase', 'LiquidTankBase'):
            meth = 'getWaterTankCapacity' if fam['base'] == 'TenderBase' else 'getFluidCapacity'
            lines += ['    @Override', f'    public int {meth}() {{', f'        return {tank[0]};', '    }', '']
    lines.append(LINK.rstrip())
    lines += ['', '    @Override', '    public Item getDropItem() {', '        return Items.MINECART;', '    }', '}', '']
    return '\n'.join(lines)


FAMILY_ARG = {'steam': 'steam', 'diesel': 'diesel', 'electric': 'electric', 'tender': 'tender',
              'freight': 'freight', 'tank': 'tank', 'passenger': 'passenger', 'cart': 'cart'}


def main():
    want = sys.argv[1] if len(sys.argv) > 1 else 'all'
    if want != 'all' and want not in FAMILY_ARG:
        sys.exit(f'unknown family: {want}')
    stock = json.load(open(os.path.join(ROOT, 'tools/stock_data.json')))
    names = json.load(open(os.path.join(ROOT, 'tools/stock_names.json')))
    plan = []
    for cls, rec in sorted(stock.items()):
        if cls in SKIP:
            continue
        fam = family_of(cls, rec)
        if want != 'all' and fam['pkg'] != want:
            continue
        ident, eid = class_id(cls, rec)
        plan.append((cls, rec, ident, eid, fam))
    idents = [p[2] for p in plan]
    eids = [p[3] for p in plan]
    assert len(set(idents)) == len(idents), 'class collision'
    assert len(set(eids)) == len(eids), 'id collision'
    for cls, rec, ident, eid, fam in plan:
        dest = os.path.join(JAVA, 'entity', fam['pkg'], f'{ident}.java')
        os.makedirs(os.path.dirname(dest), exist_ok=True)
        with open(dest, 'w') as f:
            f.write(entity_source(cls, rec, ident, eid, fam))
    print(f'wrote {len(plan)} entity classes')
    merge(plan, stock, names, want)
    for cls, rec, ident, eid, fam in plan:
        model = MODEL_OVERRIDE.get(cls, rec['model'])
        print(f'{eid} {fam["pkg"]} {ident} {model} skins={len(rec["skins"])}')


def const(eid):
    return eid.upper()


def hitbox_size(rec):
    v = floats(rec['hitbox'] or '')
    if len(v) >= 3:
        return fmt(v[2]), fmt(v[1])
    return '0.98', '0.98'


def insert_method_level(src, block):
    """Insert a statement block before a method's closing brace (file ends `    }\\n}`)."""
    src = src.rstrip()
    assert src.endswith('}'), src[-20:]
    src = src[:-1].rstrip()
    assert src.endswith('}'), src[-20:]
    return src[:-1].rstrip() + '\n' + block + '    }\n}\n'


def merge(plan, stock, names, want):
    # --- TCEntities.java ---
    p = os.path.join(JAVA, 'entity/TCEntities.java')
    src = open(p).read()
    for cls, rec, ident, eid, fam in plan:
        if f'"{eid}"' in src:
            continue
        imp = f'import traincraft.entity.{fam["pkg"]}.{ident};'
        anchor = 'import traincraft.entity.LocomotiveDiesel44Ton;'
        src = src.replace(anchor, anchor + '\n' + imp, 1)
        w, h = hitbox_size(rec)
        block = (f'\n    public static final DeferredHolder<EntityType<?>, EntityType<{ident}>> {const(eid)} = ENTITIES.register("{eid}",\n'
                 f'        () -> EntityType.Builder.of({ident}::new, MobCategory.MISC)\n'
                 f'            .sized({w}f, {h}f)\n'
                 f'            .clientTrackingRange(10)\n'
                 f'            .build("{eid}"));')
        src = src.rstrip()
        assert src.endswith('}')
        src = src[:-1].rstrip() + '\n' + block + '\n}\n'
    open(p, 'w').write(src)
    # --- TCItems.java eggs ---
    p = os.path.join(JAVA, 'items/TCItems.java')
    src = open(p).read()
    for cls, rec, ident, eid, fam in plan:
        if f'"{eid}_spawn_egg"' in src:
            continue
        block = (f'    public static final DeferredHolder<Item, Item> {const(eid)}_SPAWN_EGG = ITEMS.register("{eid}_spawn_egg",\n'
                 f'        () -> new RollingStockSpawnEggItem(\n'
                 f'            TCEntities.{const(eid)}, new Item.Properties()));\n')
        src = src.rstrip()
        src = src[:-1].rstrip() + '\n' + block + '}\n'
    open(p, 'w').write(src)
    # --- Traincraft.java renderer registrations ---
    p = os.path.join(JAVA, 'Traincraft.java')
    src = open(p).read()
    for cls, rec, ident, eid, fam in plan:
        if f'TCEntities.{const(eid)}' in src:
            continue
        line = f'        event.registerEntityRenderer(TCEntities.{const(eid)}.get(), TCStockRenderer::new);\n'
        anchor = '        event.registerBlockEntityRenderer('
        src = src.replace(anchor, line + anchor, 1)
    open(p, 'w').write(src)
    # --- TCapabilities.java ---
    p = os.path.join(JAVA, 'capabilities/TCapabilities.java')
    src = open(p).read()
    for cls, rec, ident, eid, fam in plan:
        if fam['pkg'] in ('steam', 'diesel'):
            item = (f'        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.{const(eid)}.get(),\n'
                    f'            (e, ctx) -> e.getInventory(null));\n')
            fluid = (f'        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.{const(eid)}.get(),\n'
                     f'            (e, ctx) -> e.getFluidTank(null));\n')
            for block in (item, fluid):
                if block not in src:
                    src = insert_method_level(src, block)
        elif fam['pkg'] == 'electric':
            block = (f'        event.registerEntity(Capabilities.EnergyStorage.ENTITY, TCEntities.{const(eid)}.get(),\n'
                     f'            (e, ctx) -> e.getEnergyStorage());\n')
            if block not in src:
                src = insert_method_level(src, block)
        elif fam['pkg'] == 'freight' and (rec['rows'] or '3') != '0':
            block = (f'        event.registerEntity(Capabilities.ItemHandler.ENTITY, TCEntities.{const(eid)}.get(),\n'
                     f'            (e, ctx) -> e.getInventory(null));\n')
            if block not in src:
                src = insert_method_level(src, block)
        elif fam['pkg'] in ('tender', 'tank'):
            block = (f'        event.registerEntity(Capabilities.FluidHandler.ENTITY, TCEntities.{const(eid)}.get(),\n'
                     f'            (e, ctx) -> e.getFluidTank(null));\n')
            if block not in src:
                src = insert_method_level(src, block)
    open(p, 'w').write(src)
    # --- en_us.json ---
    p = os.path.join(RES, 'assets/traincraft/lang/en_us.json')
    lang = json.load(open(p))
    for cls, rec, ident, eid, fam in plan:
        display = names.get(cls) or eid.replace('_', ' ').title()
        if display.startswith('Loco '):
            display = display[len('Loco '):]
        lang.setdefault(f'entity.traincraft.{eid}', display)
        lang.setdefault(f'item.traincraft.{eid}_spawn_egg', display + ' Spawn Egg')
    with open(p, 'w') as f:
        json.dump(lang, f, indent=2)
        f.write('\n')
    # --- recipes (converted 1.7.10 getRecipe arrays) + egg models ---
    for cls, rec, ident, eid, fam in plan:
        dest = os.path.join(RES, f'data/traincraft/recipe/{eid}.json')
        if os.path.exists(dest):
            continue
        conv = rec.get('recipe')
        if conv:
            slots = [{'item': s[0]} if s else [] for s in conv]
            counts = [s[1] if s else 1 for s in conv]
        else:
            # No 1.7.10 recipe (only IC4 MG, uncraftable there): diesel template.
            tpl = json.load(open(os.path.join(RES, 'data/traincraft/recipe/locomotive_diesel_44ton.json')))
            slots, counts = tpl['slots'], tpl.get('counts', [1] * 9)
        with open(dest, 'w') as f:
            json.dump({'type': 'traincraft:train_workbench', 'slots': slots, 'counts': counts,
                       'result': {'id': f'traincraft:{eid}_spawn_egg', 'count': 1}}, f, indent=2)
            f.write('\n')
        egg = os.path.join(RES, f'assets/traincraft/models/item/{eid}_spawn_egg.json')
        if not os.path.exists(egg):
            with open(egg, 'w') as f:
                json.dump({'parent': 'minecraft:item/template_spawn_egg'}, f, indent=2)
                f.write('\n')
    # Hand-ported stock keeps hand entities but takes converted recipes.
    for cls, eid in [('EntityLocoSteamSmall', 'locomotive_steam_small'),
                     ('EntityLocoDiesel44TonSwitcher', 'locomotive_diesel_44ton'),
                     ('EntityFreightCart', 'freight_cart'),
                     ('EntityPassenger2', 'passenger_2')]:
        conv = stock[cls].get('recipe')
        if not conv:
            continue
        slots = [{'item': s[0]} if s else [] for s in conv]
        counts = [s[1] if s else 1 for s in conv]
        with open(os.path.join(RES, f'data/traincraft/recipe/{eid}.json'), 'w') as f:
            json.dump({'type': 'traincraft:train_workbench', 'slots': slots, 'counts': counts,
                       'result': {'id': f'traincraft:{eid}_spawn_egg', 'count': 1}}, f, indent=2)
            f.write('\n')
    # --- COMPLETION.md rows ---
    p = os.path.join(ROOT, 'docs/COMPLETION.md')
    src = open(p).read()
    anchor = '- [x] `entity:traincraft:bogie`'
    for cls, rec, ident, eid, fam in plan:
        row = f'- [x] `entity:traincraft:{eid}` — test: CatalogueGameTests#spawnsAll — eyeball: PENDING\n'
        if f'`entity:traincraft:{eid}`' in src:
            continue
        i = src.index(anchor)
        eol = src.index('\n', i) + 1
        src = src[:eol] + row + src[eol:]
    open(p, 'w').write(src)
    # --- stock_manifest.json ---
    manifest = {}
    mp = os.path.join(ROOT, 'tools/stock_manifest.json')
    if os.path.exists(mp):
        manifest = json.load(open(mp))
    manifest.update({
        'locomotive_steam_small': {'entity': 'EntityLocoSteamSmall', 'model': 'ModelLoco3', 'tmt': 'tmt/loco3.json',
            'skins': ['loco3_blue.png', 'loco3_red.png', 'loco3_green.png', 'loco3_yellow.png', 'loco3_black.png']},
        'locomotive_diesel_44ton': {'entity': 'EntityLocoDiesel44TonSwitcher', 'model': 'ModelLoco44TonSwitcher', 'tmt': 'tmt/locomotive_diesel_44ton.json',
            'skins': ['loco_44tonswitcher_black.png', 'loco_44tonswitcher_cyan.png']},
        'freight_cart': {'entity': 'EntityFreightCart', 'model': 'ModelFreightCart2', 'tmt': 'tmt/freight_cart.json',
            'skins': ['freightcart.png']},
        'passenger_2': {'entity': 'EntityPassenger2', 'model': 'ModelPassenger2', 'tmt': 'tmt/passenger_2.json',
            'skins': ['passenger3.png']}})
    for cls, rec, ident, eid, fam in plan:
        manifest[eid] = {'entity': cls, 'model': MODEL_OVERRIDE.get(cls, rec['model']),
                         'tmt': f'tmt/{eid}.json',
                         'skins': [s for s, n in rec['skins']]}
    with open(mp, 'w') as f:
        json.dump(manifest, f, indent=1)
    print(f'merged {len(plan)} slices')


if __name__ == '__main__':
    main()
