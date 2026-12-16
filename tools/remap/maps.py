"""Build Yarn 1.21.1 -> Mojang name maps.

Chain: yarn named -> intermediary (yarn.tiny) -> obf (intermediary tiny of a
version) -> Mojang (ProGuard client mappings of that version). Intermediary
names are stable across versions, so going through 1.21.11 (last obfuscated
release) yields the newest Mojang names; 1.21.1 fills members removed later.
Output: maps.json {classes, methods, fields}.
"""
import json, os, re, collections

W = os.path.dirname(os.path.abspath(__file__))
PRIM = {'B': 'byte', 'C': 'char', 'D': 'double', 'F': 'float', 'I': 'int', 'J': 'long', 'S': 'short', 'Z': 'boolean', 'V': 'void'}
PRIM_R = {v: k for k, v in PRIM.items()}


def read_tiny(path):
    """-> classes {a: b}, members [(kind, owner_a, desc_a, name_a, name_b)] for a tiny v2 with 2 namespaces."""
    classes, members, owner = {}, [], None
    with open(path, encoding='utf-8') as f:
        next(f)
        for line in f:
            p = line.rstrip('\n').split('\t')
            if p[0] == 'c':
                owner = p[1]
                classes[p[1]] = p[2] if len(p) > 2 and p[2] else p[1]
            elif len(p) >= 5 and p[0] == '' and p[1] in ('m', 'f'):
                members.append((p[1], owner, p[2], p[3], p[4]))
    return classes, members


def read_proguard(path):
    """-> classes {mojang: obf}, members [(kind, mojang_owner, ret, name, args, obf)]"""
    classes, members, owner = {}, [], None
    rx_m = re.compile(r'^\s+(?:\d+:\d+:)?(\S+) (\S+)\((.*)\)(?::\d+:\d+)? -> (\S+)$')
    rx_f = re.compile(r'^\s+(\S+) (\S+) -> (\S+)$')
    with open(path, encoding='utf-8') as f:
        for line in f:
            if line.startswith('#'):
                continue
            if not line.startswith(' '):
                a, b = line.rstrip().rstrip(':').split(' -> ')
                owner = a
                classes[a] = b
                continue
            m = rx_m.match(line.rstrip())
            if m:
                members.append(('m', owner, m.group(1), m.group(2), m.group(3), m.group(4)))
                continue
            m = rx_f.match(line.rstrip())
            if m:
                members.append(('f', owner, m.group(1), m.group(2), None, m.group(3)))
    return classes, members


def jtype_to_desc(t, cmap):
    dims = t.count('[]')
    t = t.replace('[]', '')
    d = PRIM_R.get(t)
    if d is None:
        d = 'L' + cmap.get(t, t).replace('.', '/') + ';'
    return '[' * dims + d


def mojang_by_intermediary(inter_tiny, proguard):
    """intermediary member/class name -> mojang name, for one game version."""
    ocls, omem = read_tiny(inter_tiny)          # obf -> inter
    mcls, mmem = read_proguard(proguard)        # mojang -> obf
    obf2moj = {v: k for k, v in mcls.items()}
    cls = {}
    for obf, inter in ocls.items():
        moj = obf2moj.get(obf.replace('/', '.'))
        if moj:
            cls[inter] = moj
    key2moj = {}
    for kind, owner, ret, name, args, obf in mmem:
        oo = mcls[owner].replace('.', '/')
        if kind == 'm':
            a = ''.join(jtype_to_desc(x, mcls) for x in args.split(',')) if args else ''
            desc = '(' + a + ')' + jtype_to_desc(ret, mcls)
            key2moj[('m', oo, obf, desc)] = name
        else:
            key2moj[('f', oo, obf)] = name
    mem = {}
    for kind, owner, desc, obfname, inter in omem:
        k = ('m', owner, obfname, desc) if kind == 'm' else ('f', owner, obfname)
        n = key2moj.get(k)
        if n:
            mem[inter] = n
    return cls, mem


def main():
    ycls, ymem = read_tiny(os.path.join(W, 'yarn.tiny'))    # inter -> yarn
    new_c, new_m = mojang_by_intermediary(os.path.join(W, 'inter12111.tiny'), os.path.join(W, 'client12111.txt'))
    old_c, old_m = mojang_by_intermediary(os.path.join(W, 'inter.tiny'), os.path.join(W, 'client.txt'))
    classes = {}
    for inter, yarn in ycls.items():
        moj = new_c.get(inter) or old_c.get(inter)
        if moj:
            classes[yarn.replace('/', '.')] = moj
    inter2yarn_cls = {k: v.replace('/', '.') for k, v in ycls.items()}
    methods, fields = collections.defaultdict(dict), collections.defaultdict(dict)
    for kind, owner, desc, inter, yarn in ymem:
        moj = new_m.get(inter) or old_m.get(inter)
        if not moj:
            continue
        yo = inter2yarn_cls.get(owner, owner.replace('/', '.'))
        if kind == 'm':
            methods[yo][yarn + desc] = moj
        else:
            fields[yo][yarn] = moj
    json.dump({'classes': classes, 'methods': methods, 'fields': fields}, open(os.path.join(W, 'maps.json'), 'w'), indent=0)
    print('classes', len(classes), 'method owners', len(methods), 'field owners', len(fields))
    for probe in ['net.minecraft.util.Identifier', 'net.minecraft.entity.Entity', 'net.minecraft.world.World', 'net.minecraft.util.math.Vec3d']:
        print(probe, '->', classes.get(probe))
    ent = methods['net.minecraft.entity.Entity']
    print('Entity.getWorld ->', [v for k, v in ent.items() if k.startswith('getWorld(')])


if __name__ == '__main__':
    main()
