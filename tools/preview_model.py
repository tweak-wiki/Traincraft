#!/usr/bin/env python3
"""Orthographic preview of a converted TMT model (spike verification).

Usage: python3 tools/preview_model.py loco3
Renders side/front/top views with the first skin texture to /tmp/<slug>_preview.png.
"""
import json, os, sys
import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
W, H = 420, 300

def load(slug, skin=None):
    d = json.load(open(os.path.join(ROOT, f'src/main/resources/assets/traincraft/tmt/{slug}.json')))
    tdir = os.path.join(ROOT, 'src/main/resources/assets/traincraft/textures/trains')
    groups = []
    for g in d['groups']:
        if g['texture'] is None:
            if skin is None:
                flat = slug.lower().replace('_', '')
                files = [f for f in os.listdir(tdir)
                         if f.lower().endswith(('.png', '.jpg', '.jpeg'))]
                cands = sorted(f for f in files
                               if f.lower().replace('_', '').startswith(flat))
                if not cands:
                    # Skins are often named after the trailing slug
                    # segment(s) only, e.g. locomotive_diesel_class_66
                    # -> class66_green.png.
                    segs = slug.lower().split('_')
                    suffixes = [''.join(segs[i:]) for i in range(1, len(segs))]
                    cands = sorted(f for f in files
                                   if any(f.lower().replace('_', '').startswith(s)
                                          for s in suffixes))
                skin = cands[0] if cands else None
            if skin is None:
                raise SystemExit(f'no skin found for {slug}; pass one explicitly')
            tex = Image.open(os.path.join(tdir, skin))
            print('skin texture:', skin)
        else:
            tex = Image.open(os.path.join(ROOT, 'src/main/resources/assets/traincraft', g['texture']))
        tris = []
        for p in g['parts']:
            # Rest pose for animated parts (angles=0), as in
            # TMTModel.renderGroup: basis * (v + pivot).
            piv, bas = p.get('pivot'), p.get('basis')
            def place(v):
                x, y, z = v[0], v[1], v[2]
                if piv:
                    x, y, z = x + piv[0], y + piv[1], z + piv[2]
                if bas:
                    x, y, z = (
                        bas[0][0] * x + bas[0][1] * y + bas[0][2] * z + bas[0][3],
                        bas[1][0] * x + bas[1][1] * y + bas[1][2] * z + bas[1][3],
                        bas[2][0] * x + bas[2][1] * y + bas[2][2] * z + bas[2][3])
                return [x, y, z, v[3], v[4]]
            for q in p['quads']:
                v = [place(u) for u in q['v']]
                tris.append((v[0], v[1], v[2]))
                tris.append((v[0], v[2], v[3]))
        groups.append((tris, tex))
    return groups

def view(groups, ax0, ax1, dax, flip0=False):
    img = np.zeros((H, W, 4), np.uint8)
    zbuf = np.full((H, W), -1e9)
    baked = [(tris, np.array(tex.convert('RGBA'), np.float32)) for tris, tex in groups]
    alltris = [(t, tx) for tris, tx in baked for t in tris]
    if not alltris:
        raise SystemExit('model has no quads to preview')
    all0 = [t[i][ax0] for t, _ in alltris for i in range(3)]
    all1 = [t[i][ax1] for t, _ in alltris for i in range(3)]
    sc = min((W - 20) / max(hi0 - lo0, 1e-6), (H - 20) / max(hi1 - lo1, 1e-6))

    def proj(pt):
        a = pt[ax0] if not flip0 else -pt[ax0]
        return (10 + (a - (lo0 if not flip0 else -hi0)) * sc, 10 + (hi1 - pt[ax1]) * sc, pt[dax])

    for t, tx in alltris:
        TH, TW = tx.shape[0], tx.shape[1]
        p = [proj(v) for v in t]
        (x0, y0, z0), (x1, y1, z1), (x2, y2, z2) = p
        den = (y1 - y2) * (x0 - x2) + (x2 - x1) * (y0 - y2)
        if abs(den) < 1e-9:
            continue
        xa, xb = max(0, int(min(x0, x1, x2))), min(W - 1, int(max(x0, x1, x2)) + 1)
        ya, yb = max(0, int(min(y0, y1, y2))), min(H - 1, int(max(y0, y1, y2)) + 1)
        for y in range(ya, yb + 1):
            for x in range(xa, xb + 1):
                w0 = ((y1 - y2) * (x - x2) + (x2 - x1) * (y - y2)) / den
                w1 = ((y2 - y0) * (x - x2) + (x0 - x2) * (y - y2)) / den
                w2 = 1 - w0 - w1
                if w0 < 0 or w1 < 0 or w2 < 0:
                    continue
                if z <= zbuf[y, x]:
                    continue
                u = w0 * t[0][3] + w1 * t[1][3] + w2 * t[2][3]
                vv = w0 * t[0][4] + w1 * t[1][4] + w2 * t[2][4]
                px = tx[min(TH - 1, int(vv * TH)), min(TW - 1, int(u * TW))]
                if px[3] < 26:  # entityCutout discards alpha < 0.1 in-game
                    continue
                zbuf[y, x] = z
                img[y, x] = px
    return Image.fromarray(img)


def main():
    slug = sys.argv[1] if len(sys.argv) > 1 else 'loco3'
    groups = load(slug, sys.argv[2] if len(sys.argv) > 2 else None)
    side = view(groups, 2, 1, 0)
    front = view(groups, 0, 1, 2)
    top = view(groups, 0, 2, 1)
    combo = Image.new('RGBA', (W * 3 + 20, H + 10), (18, 18, 24, 255))
    combo.paste(side, (0, 5), side)
    combo.paste(front, (W + 10, 5), front)
    combo.paste(top, (W * 2 + 20, 5), top)
    dest = f'/tmp/{slug}_preview.png'
    combo.save(dest)
    print('wrote', dest)


if __name__ == '__main__':
    main()
