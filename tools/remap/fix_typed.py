"""Compiler-guided rename pass: uses Kotlin errors
   "Unresolved reference 'n' on receiver of type 'T'" and "Unresolved reference 'n'." (implicit this)
to rename Yarn member names using the receiver's real class hierarchy in the 26.3 jar.
Usage: fix_typed.py <kotlin build log> <repo root>
"""
import json, os, re, sys, collections

W = os.path.dirname(os.path.abspath(__file__))
M = json.load(open(os.path.join(W, 'maps.json')))
MC = json.load(open(os.path.join(W, 'mc263.json')))
MOJ2YARN = collections.defaultdict(list)
for y, m in M['classes'].items():
    MOJ2YARN[m.replace('.', '/')].append(y)
BY_SIMPLE = collections.defaultdict(list)
for c in MC:
    BY_SIMPLE[c.rpartition('/')[2].replace('$', '.')].append(c)


def bomd_supers(root):
    """BOMD class -> first supertype simple name + its file's imports."""
    sup = {}
    for r, _, fs in os.walk(os.path.join(root, 'src')):
        for f in fs:
            if not f.endswith('.kt'):
                continue
            txt = open(os.path.join(r, f), encoding='utf-8').read()
            imps = dict((i.rpartition('.')[2], i) for i in re.findall(r'^import\s+([\w.]+)', txt, re.M))
            for m in re.finditer(r'\bclass\s+(\w+)(?:<[^>{]*>)?(?:\s*(?:private|protected|internal)?\s*constructor)?\s*(?:\((?:[^()]|\([^()]*\))*\))?\s*:\s*([^{\n]+)', txt):
                parents = [p.strip() for p in re.split(r',(?![^<]*>)', m.group(2))]
                sup[m.group(1)] = ([re.sub(r'[(<].*', '', p).strip() for p in parents], imps)
    return sup


def resolve_mc(simple, imps):
    simple = simple.replace('?', '').split('<')[0].strip()
    head = simple.split('.')[0]
    if head in imps and imps[head].startswith('net.minecraft'):
        fq = imps[head].replace('.', '/') + ''.join('$' + p for p in simple.split('.')[1:])
        if fq in MC:
            return [fq]
    return BY_SIMPLE.get(simple, [])


def hierarchy(cls):
    seen, todo = [], list(cls)
    while todo:
        c = todo.pop(0)
        if c in seen or c not in MC:
            continue
        seen.append(c)
        todo += [MC[c]['super']] + MC[c]['itf']
    return seen


def candidates(classes, name, call):
    """-> set of replacement texts for member `name` on these MC classes"""
    out = set()
    for c in hierarchy(classes):
        for y in MOJ2YARN.get(c, []):
            for key, moj in M['methods'].get(y, {}).items():
                yn, _, desc = key.partition('(')
                if call and yn == name:
                    out.add(moj)
                if not call and desc.startswith(')') and not desc.startswith(')V'):
                    if yn in ('get' + name[:1].upper() + name[1:], name if name.startswith('is') else None):
                        if moj.startswith('get') and len(moj) > 3 and moj[3].isupper():
                            out.add(moj[3].lower() + moj[4:])
                        elif moj.startswith('is') and len(moj) > 2 and moj[2].isupper():
                            out.add(moj)
                        else:
                            out.add(moj + '()')
            if not call and name in M['fields'].get(y, {}):
                out.add(M['fields'][y][name])
    out.discard(name)
    return out


def main(log, root):
    sup = bomd_supers(root)
    rx = re.compile(r"^e: file:///(.+?\.kt):(\d+):(\d+) Unresolved reference '(\w+)'(?: on receiver of type '([^']+)')?\.?$")
    edits = collections.defaultdict(list)
    stats = collections.Counter()
    for line in open(log, encoding='utf-8', errors='replace'):
        m = rx.match(line.strip())
        if not m:
            continue
        path, ln, col, name, recv = m.group(1), int(m.group(2)), int(m.group(3)), m.group(4), m.group(5)
        src = open(path, encoding='utf-8').read().split('\n')
        imps = dict((i.rpartition('.')[2], i) for i in re.findall(r'^import\s+([\w.]+)', '\n'.join(src), re.M))
        if recv:
            cls_simple = recv
        else:  # implicit this: nearest class declared above the line
            above = '\n'.join(src[:ln])
            decl = re.findall(r'\bclass\s+(\w+)', above)
            if not decl:
                stats['no-class'] += 1
                continue
            cls_simple = decl[-1]
        classes, guard = resolve_mc(cls_simple, imps), 0
        while not classes and cls_simple.split('<')[0].replace('?', '') in sup and guard < 10:
            parents, pimps = sup[cls_simple.split('<')[0].replace('?', '')]
            for p in parents:
                classes += resolve_mc(p, pimps)
            if not classes:
                cls_simple = parents[0]
            guard += 1
        if not classes:
            stats['unresolved-type'] += 1
            continue
        text = src[ln - 1]
        i = col - 1
        if text[i:i + len(name)] != name:
            stats['pos-mismatch'] += 1
            continue
        after = text[i + len(name):].lstrip()
        call = after.startswith('(') or after.startswith('{')
        if not call and re.match(r'=(?!=)', after):
            stats['assignment-skip'] += 1
            continue
        cands = candidates(classes, name, call)
        if len(cands) != 1:
            stats['ambiguous' if cands else 'no-candidate'] += 1
            continue
        edits[path].append((ln, i, name, next(iter(cands))))
        stats['fixed'] += 1
    for path, es in edits.items():
        src = open(path, encoding='utf-8', newline='').read().split('\n')
        for ln, i, name, new in sorted(set(es), key=lambda e: (e[0], -e[1])):
            t = src[ln - 1]
            if t[i:i + len(name)] == name:
                if new.endswith('()') and t[i + len(name):].lstrip().startswith('('):
                    new = new[:-2]
                src[ln - 1] = t[:i] + new + t[i + len(name):]
        open(path, 'w', encoding='utf-8', newline='').write('\n'.join(src))
    print(dict(stats), 'files', len(edits))


if __name__ == '__main__':
    main(sys.argv[1], sys.argv[2])
