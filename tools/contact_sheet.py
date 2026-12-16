#!/usr/bin/env python3
"""Family contact sheet for eyeball sign-off.

Usage: python3 tools/contact_sheet.py locomotive_steam_
Renders every matching stock's side view into docs/spike/<prefix>sheet.png.
"""
import json, os, sys
sys.path.insert(0, os.path.join(os.path.dirname(os.path.abspath(__file__))))
from preview_model import load, view  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
COLS = 4


def main():
    prefix = sys.argv[1] if len(sys.argv) > 1 else 'locomotive_steam_'
    manifest = json.load(open(os.path.join(ROOT, 'tools/stock_manifest.json')))
    eids = sorted(e for e in manifest if e.startswith(prefix))
    from PIL import Image, ImageDraw
    thumbs = []
    for eid in eids:
        try:
            tmt_slug = os.path.splitext(os.path.basename(manifest[eid].get('tmt', '')))[0] or eid
            groups = load(tmt_slug, manifest[eid]['skins'][0] if manifest[eid]['skins'] else None)
            xs = [t[i][0] for tris, _ in groups for t in tris for i in range(3)]
            zs = [t[i][2] for tris, _ in groups for t in tris for i in range(3)]
            long_x = (max(xs) - min(xs)) >= (max(zs) - min(zs))
        except (FileNotFoundError, KeyError, ValueError, SystemExit) as exc:
            print('skipping', eid, ':', exc)
            continue
        img = (view(groups, 0, 1, 2) if long_x else view(groups, 2, 1, 0)).resize((420, 300))
        d = ImageDraw.Draw(img)
        d.rectangle([0, 0, 420, 18], fill=(0, 0, 0, 200))
        d.text((6, 3), eid, fill=(255, 255, 255))
        thumbs.append(img)
        print('ok', eid)
    if not thumbs:
        sys.exit(f'no stocks rendered for prefix {prefix!r}; not writing sheet')
    rows = (len(thumbs) + COLS - 1) // COLS
    sheet = Image.new('RGB', (COLS * 430 + 10, rows * 310 + 10), (18, 18, 24))
    for i, t in enumerate(thumbs):
        sheet.paste(t, (10 + (i % COLS) * 430, 10 + (i // COLS) * 310))
    dest = os.path.join(ROOT, f'docs/spike/{prefix}sheet.png')
    sheet.save(dest)
    print('wrote', dest, f'{len(thumbs)} stocks')


if __name__ == '__main__':
    main()
