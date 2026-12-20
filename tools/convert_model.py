#!/usr/bin/env python3
"""Convert a 1.7.10 TMT train model (models/<Name>.java) to a baked-quad JSON asset.

Usage: python3 tools/convert_model.py ModelLoco3
Reads models/ModelLoco3.java, writes
src/main/resources/assets/traincraft/tmt/loco3.json.

Replicates fexcraft.tmt.slim.ModelRendererTurbo exactly (vendored in the 1.7.10
original): same 8 vertices, same 6 UV rects, same T·R corner math. Output units
are blocks (model units / 16). Static pivots/rotations are baked; parts with
computed (animated) angles keep raw verts plus a pivot record. Sub-models
(bogies) render()ed with GL transforms are baked into texture groups.
"""
import json, math, os, re, sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
UV_ROUND = lambda v: (0 if v % 1 < 0.5 else 1) if v < 1 else (int(v) + (1 if v % 1 >= 0.5 else 0))

# vertex indices into v0..v7 per face, in addRectShape order
FACES = [(5, 1, 2, 6), (0, 4, 7, 3), (5, 4, 0, 1), (2, 3, 7, 6), (1, 0, 3, 2), (4, 5, 6, 7)]
MR_DIR = {'MR_FRONT': 0, 'MR_BACK': 1, 'MR_LEFT': 2, 'MR_RIGHT': 3, 'MR_TOP': 4, 'MR_BOTTOM': 5}
IDENT = [[1, 0, 0, 0], [0, 1, 0, 0], [0, 0, 1, 0], [0, 0, 0, 1]]


def face_rect(i, u0, v0, w, h, d):
    if i == 0: return (u0 + d + w, v0 + d, u0 + d + w + d, v0 + d + h)
    if i == 1: return (u0, v0 + d, u0 + d, v0 + d + h)
    if i == 2: return (u0 + d, v0, u0 + d + w, v0 + d)
    if i == 3: return (u0 + d + w, v0, u0 + d + w + w, v0 + d)
    if i == 4: return (u0 + d, v0 + d, u0 + d + w, v0 + d + h)
    return (u0 + d + w + d, v0 + d, u0 + d + w + d + w, v0 + d + h)


def mat_mul(a, b):
    return [[sum(a[r][k] * b[k][c] for k in range(4)) for c in range(4)] for r in range(4)]


def mat_translate(x, y, z):
    return [[1, 0, 0, x], [0, 1, 0, y], [0, 0, 1, z], [0, 0, 0, 1]]


def mat_scale(x, y, z):
    return [[x, 0, 0, 0], [0, y, 0, 0], [0, 0, z, 0], [0, 0, 0, 1]]


def mat_rot(axis, deg):
    r = math.radians(deg)
    c, s = math.cos(r), math.sin(r)
    if axis == 0: return [[1, 0, 0, 0], [0, c, -s, 0], [0, s, c, 0], [0, 0, 0, 1]]
    if axis == 1: return [[c, 0, s, 0], [0, 1, 0, 0], [-s, 0, c, 0], [0, 0, 0, 1]]
    return [[c, -s, 0, 0], [s, c, 0, 0], [0, 0, 1, 0], [0, 0, 0, 1]]


def part_matrix(pivot, rx, ry, rz, custom):
    m = mat_translate(*pivot)
    for ax in ((2, 1, 0) if custom else (1, 2, 0)):
        m = mat_mul(m, mat_rot(ax, (rx, ry, rz)[ax]))
    return m


def apply(m, v):
    x, y, z = v
    return [m[0][0]*x + m[0][1]*y + m[0][2]*z + m[0][3],
            m[1][0]*x + m[1][1]*y + m[1][2]*z + m[1][3],
            m[2][0]*x + m[2][1]*y + m[2][2]*z + m[2][3]]


def normal(p0, p1, p2):
    ux, uy, uz = p1[0]-p0[0], p1[1]-p0[1], p1[2]-p0[2]
    vx, vy, vz = p2[0]-p0[0], p2[1]-p0[1], p2[2]-p0[2]
    n = [uy*vz-uz*vy, uz*vx-ux*vz, ux*vy-uy*vx]
    l = math.sqrt(sum(c*c for c in n)) or 1.0
    return [c/l for c in n]


def num(tok):
    return float(tok.strip().rstrip('Ff'))


def _arith(node):
    import ast
    if isinstance(node, ast.Expression):
        return _arith(node.body)
    if isinstance(node, ast.Constant) and isinstance(node.value, (int, float)):
        return float(node.value)
    if isinstance(node, ast.UnaryOp) and isinstance(node.op, (ast.UAdd, ast.USub)):
        return +_arith(node.operand) if isinstance(node.op, ast.UAdd) else -_arith(node.operand)
    if isinstance(node, ast.BinOp) and isinstance(node.op, (ast.Add, ast.Sub, ast.Mult, ast.Div)):
        l, r = _arith(node.left), _arith(node.right)
        if isinstance(node.op, ast.Add):
            return l + r
        if isinstance(node.op, ast.Sub):
            return l - r
        if isinstance(node.op, ast.Mult):
            return l * r
        return l / r
    raise ValueError(f'unsupported GL expression: {ast.dump(node)}')


def glnum(tok):
    """GL arg: plain number, or expression over animation vars (zeroed: rest pose)."""
    try:
        return num(tok)
    except ValueError:
        pass
    import ast
    expr = re.sub(r'(\d)[FfDd]\b', r'\1', tok.strip())
    expr = re.sub(r'[A-Za-z_]\w*', '0', expr)
    try:
        if '**' in expr:
            raise ValueError('power operator not allowed')
        val = _arith(ast.parse(expr, mode='eval'))
    except (SyntaxError, ValueError, ZeroDivisionError):
        print(f"WARN: GL expression zeroed: {tok.strip()}", file=sys.stderr)
        return 0.0
    print(f"WARN: GL expression zeroed: {tok.strip()}", file=sys.stderr)
    return float(val)


def parse_args(argstr):
    parts, depth, cur, instr, quote = [], 0, '', False, ''
    for ch in argstr:
        if instr:
            cur += ch
            if ch == quote:
                instr = False
            continue
        if ch in '"\'':
            instr, quote, cur = True, ch, cur + ch
        elif ch in '([{':
            depth += 1
            cur += ch
        elif ch in ')]}':
            depth -= 1
            cur += ch
        elif ch == ',' and depth == 0:
            if cur.strip():
                parts.append(cur.strip())
            cur = ''
        else:
            cur += ch
    if cur.strip():
        parts.append(cur.strip())
    return parts


class Part:
    def __init__(self, name, cls, u, v, tw, th):
        self.name, self.cls = name, cls
        self.u, self.v, self.tw, self.th = u, v, tw, th
        self.pivot = [0.0, 0.0, 0.0]
        self.rot = [0.0, 0.0, 0.0]
        self.rot_anim = [None, None, None]
        self.mirror = False
        self.show = True
        self.shapes = []


PID = r'(\w+(?:\[\d+\])?)'  # array element or named part


def parse_parts(src):
    parts = {}
    def part(name):
        if name not in parts:
            raise ValueError(f"part used before declaration: {name}")
        return parts[name]
    consts = {n: float(v) for n, v in re.findall(r'(?:int|float)\s+(\w+)\s*=\s*(-?[\d.]+)F?\s*;', src)}
    for n, v in consts.items():
        src = re.sub(r'\b' + n + r'\b', str(v), src)
    # Techne-style rotation helper: resolve calls to target parts, drop the def.
    helper_calls = list(re.finditer(r'setRotation\((\w+),\s*([^,]+),\s*([^,]+),\s*([^)]+)\)', src))
    src = re.sub(r'private void setRotation\([^)]*\)\s*\{[^}]*\}', '', src)
    decl = re.compile(r'(\w+)(\[(\d+)\])?\s*=\s*new\s+(CustomModelRenderer|ModelRendererTurbo|ModelRenderer)\s*\(\s*this\s*,?([^;]*?)\)\s*;')
    mw = re.search(r'(?:this\.)?textureWidth\s*=\s*(\d+)', src)
    mh = re.search(r'(?:this\.)?textureHeight\s*=\s*(\d+)', src)
    model_w, model_h = int(mw.group(1)) if mw else 512, int(mh.group(1)) if mh else 512
    for m in decl.finditer(src):
        arr, idx, cls, args = m.group(1), m.group(3), m.group(4), parse_args(m.group(5))
        key = f"{arr}[{idx}]" if idx is not None else arr
        if key in ('this',) or len(args) < 2:
            continue
        if cls == 'ModelRenderer':
            parts[key] = Part(key, cls, int(num(args[0])), int(num(args[1])), 64, 32)
        elif len(args) >= 4:
            parts[key] = Part(key, cls, int(num(args[0])), int(num(args[1])), int(num(args[2])), int(num(args[3])))
        else:
            parts[key] = Part(key, cls, int(num(args[0])), int(num(args[1])), model_w, model_h)
    for m in re.finditer(PID + r'\.setTextureSize\(([^;]+?)\)\s*;', src):
        a = parse_args(m.group(2))
        part(m.group(1)).tw, part(m.group(1)).th = int(num(a[0])), int(num(a[1]))
    for m in re.finditer(PID + r'\.addBox\(([^;]+?)\)\s*;', src, re.S):
        vals = [num(t) for t in parse_args(m.group(2))]
        exp = vals[6] if len(vals) > 6 else 0.0
        part(m.group(1)).shapes.append(('box', *vals[0:6], exp))
    for m in re.finditer(PID + r'\.addShapeBox\(([^;]+?)\)\s*;', src, re.S):
        vals = [num(t) for t in parse_args(m.group(2))]
        part(m.group(1)).shapes.append(('shape', *vals[0:7], vals[7:31]))
    for m in re.finditer(PID + r'\.addTrapezoid\(([^;]+?)\)\s*;', src, re.S):
        a = parse_args(m.group(2))
        vals = [num(t) for t in a[:-1]]
        part(m.group(1)).shapes.append(('trap', *vals[0:8], MR_DIR[a[-1].split('.')[-1].strip()]))
    for m in re.finditer(PID + r'\.addFlexTrapezoid\(([^;]+?)\)\s*;', src, re.S):
        a = parse_args(m.group(2))
        vals = [num(t) for t in a[:-1]]
        part(m.group(1)).shapes.append(('flex', *vals[0:13], MR_DIR[a[-1].split('.')[-1].strip()]))
    for m in re.finditer(PID + r'\.(?:setRotationPoint|setPosition)\(([^;]+?)\)\s*;', src):
        part(m.group(1)).pivot = [num(t) for t in parse_args(m.group(2))]
    for m in re.finditer(PID + r'\.rotateAngle([XYZ])\s*=\s*([^;]+?);', src):
        p, axis, rhs = part(m.group(1)), 'XYZ'.index(m.group(2)), m.group(3).strip()
        try:
            p.rot[axis] = num(rhs)
        except ValueError:
            p.rot_anim[axis] = rhs
    for m in helper_calls:
        p = part(m.group(1))
        for axis, rhs in enumerate((m.group(2), m.group(3), m.group(4))):
            try:
                p.rot[axis] = num(rhs)
            except ValueError:
                p.rot_anim[axis] = rhs.strip()
    for m in re.finditer(PID + r'\.mirror\s*=\s*(true|false)\s*;', src):
        part(m.group(1)).mirror = (m.group(2) == 'true')
    for m in re.finditer(PID + r'\.showModel\s*=\s*(true|false)\s*;', src):
        part(m.group(1)).show = (m.group(2) == 'true')
    known = {'addBox', 'addShapeBox', 'addTrapezoid', 'addFlexTrapezoid', 'setRotationPoint', 'setTextureSize',
             'setPosition', 'rotateAngleX', 'rotateAngleY', 'rotateAngleZ', 'mirror', 'showModel', 'render'}
    bases = sorted({k.split('[')[0] for k in parts}, key=len, reverse=True)
    for m in re.finditer(r'(?:^|[^\w.])(?:' + '|'.join(bases) + r')(?:\[\w+\])?\.(\w+)', src):
        if m.group(1) not in known:
            print(f"WARN: unhandled part call: {m.group(1)}", file=sys.stderr)
            known.add(m.group(1))
    return parts


def trap_verts(s, mirror):
    """8 vertices for addTrapezoid/addFlexTrapezoid, copied from TMT."""
    _, x, y, z, w, h, d, sc = s[0:8]
    mm = -1 if mirror else 1
    x0, y0, z0 = x - sc, y - sc, z - sc
    x1, y1, z1 = x + w + sc, y + h + sc, z + d + sc
    if mirror:
        x0, x1 = x1, x0
    v = [[x0, y0, z0], [x1, y0, z0], [x1, y1, z0], [x0, y1, z0],
         [x0, y0, z1], [x1, y0, z1], [x1, y1, z1], [x0, y1, z1]]
    if s[0] == 'trap':
        b, dr = s[8], s[9]
        if dr == 3:
            v[0][1] -= b; v[0][2] -= b; v[3][1] += b; v[3][2] -= b
            v[4][1] -= b; v[4][2] += b; v[7][1] += b; v[7][2] += b
        elif dr == 2:
            v[1][1] -= b; v[1][2] -= b; v[2][1] += b; v[2][2] -= b
            v[5][1] -= b; v[5][2] += b; v[6][1] += b; v[6][2] += b
        elif dr == 0:
            v[0][0] -= mm * b; v[0][1] -= b; v[1][0] += mm * b; v[1][1] -= b
            v[2][0] += mm * b; v[2][1] += b; v[3][0] -= mm * b; v[3][1] += b
        elif dr == 1:
            v[4][0] -= mm * b; v[4][1] -= b; v[5][0] += mm * b; v[5][1] -= b
            v[6][0] += mm * b; v[6][1] += b; v[7][0] -= mm * b; v[7][1] += b
        elif dr == 4:
            v[0][0] -= mm * b; v[0][2] -= b; v[1][0] += mm * b; v[1][2] -= b
            v[4][0] -= mm * b; v[4][2] += b; v[5][0] += mm * b; v[5][2] += b
        else:
            v[2][0] += mm * b; v[2][2] -= b; v[3][0] -= mm * b; v[3][2] -= b
            v[6][0] += mm * b; v[6][2] += b; v[7][0] -= mm * b; v[7][2] += b
        return v
    b1, b2, b3, b4, f1, f2, dr = s[8], s[9], s[10], s[11], s[12], s[13], s[14]
    if dr == 3:
        v[0][2] -= f1; v[1][2] -= f1; v[4][2] += f2; v[5][2] += f2
        v[0][1] -= b1; v[0][2] -= b3; v[3][1] += b2; v[3][2] -= b3
        v[4][1] -= b1; v[4][2] += b4; v[7][1] += b2; v[7][2] += b4
    elif dr == 2:
        v[0][2] -= f1; v[1][2] -= f1; v[4][2] += f2; v[5][2] += f2
        v[1][1] -= b1; v[1][2] -= b3; v[2][1] += b2; v[2][2] -= b3
        v[5][1] -= b1; v[5][2] += b4; v[6][1] += b2; v[6][2] += b4
    elif dr == 0:
        v[1][1] -= f1; v[5][1] -= f1; v[2][1] += f2; v[6][1] += f2
        v[0][0] -= mm * b4; v[0][1] -= b1; v[1][0] += mm * b3; v[1][1] -= b1
        v[2][0] += mm * b3; v[2][1] += b2; v[3][0] -= mm * b4; v[3][1] += b2
    elif dr == 1:
        v[1][1] -= f1; v[5][1] -= f1; v[2][1] += f2; v[6][1] += f2
        v[4][0] -= mm * b4; v[4][1] -= b1; v[5][0] += mm * b3; v[5][1] -= b1
        v[6][0] += mm * b3; v[6][1] += b2; v[7][0] -= mm * b4; v[7][1] += b2
    elif dr == 4:
        v[1][2] -= f1; v[2][2] -= f1; v[5][2] += f2; v[6][2] += f2
        v[0][0] -= mm * b1; v[0][2] -= b3; v[1][0] += mm * b2; v[1][2] -= b3
        v[4][0] -= mm * b1; v[4][2] += b4; v[5][0] += mm * b2; v[5][2] += b4
    else:
        v[1][2] -= f1; v[2][2] -= f1; v[5][2] += f2; v[6][2] += f2
        v[2][0] += mm * b2; v[2][2] -= b3; v[3][0] -= mm * b1; v[3][2] -= b3
        v[6][0] += mm * b2; v[6][2] += b4; v[7][0] -= mm * b1; v[7][2] += b4
    return v


def shape_verts(p, s):
    if s[0] == 'box':
        _, x, y, z, w, h, d, exp = s
        if p.cls == 'CustomModelRenderer':
            x0, y0, z0 = x - exp, y - exp, z - exp
            x1, y1, z1 = x + w + exp, y + h + exp, z + d + exp
        else:
            e = exp + (0.005 if p.cls == 'ModelRendererTurbo' else 0.0)
            x0, y0, z0 = x - e, y - e, z - e
            x1, y1, z1 = x + w + e, y + h + e, z + d + e
            if p.mirror:
                x0, x1 = x1, x0
        return ([[x0, y0, z0], [x1, y0, z0], [x1, y1, z0], [x0, y1, z0],
                 [x0, y0, z1], [x1, y0, z1], [x1, y1, z1], [x0, y1, z1]], w, h, d)
    if s[0] == 'shape':
        _, x, y, z, w, h, d, sc, o = s
        w, h, d = w + 0.001, h + 0.001, d + 0.001
        x0, y0, z0 = x - sc, y - sc, z - sc
        x1, y1, z1 = x + w + sc, y + h + sc, z + d + sc
        if p.mirror:
            x0, x1 = x1, x0
        return ([[x0 - o[0], y0 - o[1], z0 - o[2]],
                 [x1 + o[3], y0 - o[4], z0 - o[5]],
                 [x1 + o[15], y1 + o[16], z0 - o[17]],
                 [x0 - o[12], y1 + o[13], z0 - o[14]],
                 [x0 - o[9], y0 - o[10], z1 + o[11]],
                 [x1 + o[6], y0 - o[7], z1 + o[8]],
                 [x1 + o[18], y1 + o[19], z1 + o[20]],
                 [x0 - o[21], y1 + o[22], z1 + o[23]]], w, h, d)
    return (trap_verts(s, p.mirror), s[4], s[5], s[6])


def render_body(src):
    m = re.search(r'public void render\(Entity entity[^{]*\{', src)
    if not m:
        return ''
    depth, i = 1, m.end()
    while i < len(src) and depth:
        if src[i] == '{':
            depth += 1
        elif src[i] == '}':
            depth -= 1
        i += 1
    return src[m.end():i - 1]


def strip_ifs(body):
    for _ in range(5):
        nxt, n = re.subn(r'if\s*\([^;{}]*\)\s*\{[^{}]*\}', '', body)
        nxt, n2 = re.subn(r'else\s*\{[^{}]*\}', '', nxt)
        body, n = nxt, n + n2
        if not n:
            break
    if re.search(r'\bif\s*\(', body):
        print("WARN: conditional render logic remains; output assumes default branch", file=sys.stderr)
    return body


def scan_render(body, fields):
    """Walk render() in order. Returns (part_texture, subcalls, glow_parts).

    part_texture maps part key (or bare array name) -> texture path or None (skin).
    subcalls holds (field, texture or None, matrix, glow) for sub-model renders.
    glow_parts holds part keys rendered with the lightmap disabled (fireboxes).
    """
    body = strip_ifs(re.sub(r'//.*', '', body))
    for gm in sorted(set(re.findall(r'\b(gl[A-Z]\w*)\s*\(', body))):
        if gm not in ('glTranslatef', 'glTranslated', 'glScalef', 'glScaled',
                      'glRotatef', 'glRotated', 'glPushMatrix', 'glPopMatrix'):
            print(f'WARN: unrecognized GL call skipped: {gm}', file=sys.stderr)
    tex, mat, stack = None, [row[:] for row in IDENT], []
    part_tex, subcalls, glow = {}, [], set()
    lighting = True
    tok = re.compile(
        r'bindTexture\(new ResourceLocation\((.*?)\)\)'
        r'|glPushMatrix\(\)|glPopMatrix\(\)'
        r'|glTranslate[fd]\(([^)]*)\)|glScale[fd]\(([^)]*)\)|glRotate[fd]\(([^)]*)\)'
        r'|(\w+)(\[(\w+)\])?\.render\(|(disable|enable)Lightmap\(\)')
    for m in tok.finditer(body):
        bind, tr, sc, ro, name, idx, lamp = m.group(1), m.group(2), m.group(3), m.group(4), m.group(5), m.group(7), m.group(8)
        if lamp is not None:
            lighting = (lamp == 'enable')
        elif bind is not None:
            lit = re.search(r'"(textures/[^"]+)"', bind)
            pre = re.search(r'trainsPrefix\s*\+\s*"([^"]+)"', bind)
            if lit:
                tex = lit.group(1).lower()
            elif pre:
                tex = ('textures/trains/' + pre.group(1)).lower()
            else:
                print(f"WARN: dynamic texture bind ignored: {bind[:60]}", file=sys.stderr)
        elif m.group(0) == 'glPushMatrix()':
            stack.append((tex, [row[:] for row in mat]))
        elif m.group(0) == 'glPopMatrix()':
            tex, mat = stack.pop() if stack else (None, [row[:] for row in IDENT])
        elif tr is not None:
            x, y, z = [glnum(t) for t in parse_args(tr)]
            mat = mat_mul(mat, mat_translate(x, y, z))
        elif sc is not None:
            x, y, z = [glnum(t) for t in parse_args(sc)]
            mat = mat_mul(mat, mat_scale(x, y, z))
        elif ro is not None:
            a = parse_args(ro)
            deg, ax = glnum(a[0]), [glnum(t) for t in a[1:4]]
            if ax == [1, 0, 0]:
                mat = mat_mul(mat, mat_rot(0, deg))
            elif ax == [0, 1, 0]:
                mat = mat_mul(mat, mat_rot(1, deg))
            elif ax == [0, 0, 1]:
                mat = mat_mul(mat, mat_rot(2, deg))
            else:
                print(f"WARN: non-axis rotation ignored: {ro}", file=sys.stderr)
        elif name in fields:
            subcalls.append((name, tex, [row[:] for row in mat], not lighting))
        elif idx is None or not idx.isdigit():
            if tex is not None:
                part_tex[name] = tex  # whole array (loop) or named part
            if not lighting:
                glow.add(name)
        else:
            if tex is not None:
                part_tex[f"{name}[{idx}]"] = tex
            if not lighting:
                glow.add(f"{name}[{idx}]")
    return part_tex, subcalls, glow


def bake_part(p, prefix, glow=False):
    custom = p.cls != 'ModelRendererTurbo'
    animated = any(p.rot_anim)
    if animated:
        local = [row[:] for row in IDENT]  # runtime applies T(pivot).R
    else:
        angs = [math.degrees(r) if custom else r for r in p.rot]
        local = part_matrix(p.pivot, *angs, custom)
    quads = []
    for s in p.shapes:
        v, w, h, d = shape_verts(p, s)
        uw, uh, ud = UV_ROUND(w), UV_ROUND(h), UV_ROUND(d)
        for fi, idx in enumerate(FACES):
            r = face_rect(fi, p.u, p.v, uw, uh, ud)
            uvs = [(r[2], r[1]), (r[0], r[1]), (r[0], r[3]), (r[2], r[3])]
            pts = [apply(local, v[i]) for i in idx]
            if p.mirror:
                pts.reverse()
                uvs.reverse()
            # local space is model units; the GL prefix lives in world units
            pts = [apply(prefix, [c / 16.0 for c in q]) for q in pts]
            n = normal(pts[0], pts[1], pts[2])
            quads.append({'n': [round(c, 5) for c in n],
                          'v': [[round(p_[0], 5), round(p_[1], 5), round(p_[2], 5),
                                 round(uv[0] / p.tw, 6), round(uv[1] / p.th, 6)]
                                for p_, uv in zip(pts, uvs)]})
    rec = {'name': p.name, 'quads': quads, 'glow': glow}
    if animated:
        rec['pivot'] = [round(c / 16.0, 5) for c in p.pivot]
        rec['animated'] = {ax: e for ax, e in zip('XYZ', p.rot_anim) if e}
        if prefix != IDENT:
            rec['basis'] = [[round(c, 5) for c in row] for row in prefix]
    return rec


def part_key(name):
    m = re.match(r'(\w+)\[(\d+)\]$', name)
    return ((m.group(1), int(m.group(2))) if m else (name, -1))


def convert_file(model, prefix=None, default_tex=None, _depth=0):
    """Convert one model file. Returns {texture-or-None: [part records]}."""
    prefix = prefix or IDENT
    path = os.path.join(ROOT, 'models', f'{model}.java')
    src = open(path, errors='ignore').read()
    parts = parse_parts(src)
    fields = {name: typ for typ, name in
              re.findall(r'private\s+(Model\w+|BR185_\w+)\s+(\w+)\s*=\s*new\s+\1\s*\(', src)}
    part_tex, subcalls, glow = scan_render(render_body(src), set(fields))
    groups = {}
    for key in sorted(parts, key=part_key):
        p = parts[key]
        if not p.show or not p.shapes:
            continue
        arr = key.split('[')[0]
        tex = part_tex.get(key, part_tex.get(arr, default_tex))
        groups.setdefault(tex, []).append(bake_part(p, prefix, key in glow or arr in glow))
    for field, tex, mat, subglow in subcalls:
        if _depth > 2:
            raise ValueError(f"sub-model nesting too deep at {model}.{field}")
        sub = convert_file(fields[field], mat_mul(prefix, mat), tex, _depth + 1)
        for t, recs in sub.items():
            if subglow:
                for r in recs:
                    r['glow'] = True
            groups.setdefault(t, []).extend(recs)
    return groups


def main():
    name = sys.argv[1] if len(sys.argv) > 1 else 'ModelLoco3'
    groups = convert_file(name)
    out = [{'texture': t, 'parts': recs} for t, recs in groups.items()]
    if len(sys.argv) > 2:
        slug = sys.argv[2]
    else:
        slug = re.sub(r'^Model', '', name)
        slug = re.sub(r'(?<!^)([A-Z])', r'_\1', slug).lower()
    dest = os.path.join(ROOT, 'src/main/resources/assets/traincraft/tmt', f'{slug}.json')
    os.makedirs(os.path.dirname(dest), exist_ok=True)
    with open(dest, 'w') as f:
        json.dump({'groups': out}, f)
    nq = sum(len(p['quads']) for g in out for p in g['parts'])
    print(f"wrote {dest}: {len(out)} groups, {nq} quads")
    for g in out:
        print(f"  tex={g['texture']}: {len(g['parts'])} parts")
        for p in g['parts']:
            if 'animated' in p:
                print(f"    ANIMATED {p['name']}: {p['animated']}")


if __name__ == '__main__':
    main()
