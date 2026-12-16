"""Mechanical Yarn 1.21.1 -> Mojang rename of Kotlin/Java sources (no type info).

Only rewrites what is unambiguous without a compiler:
  - class FQNs, imports (wildcards expanded), simple class names of imported MC classes
  - member names whose Yarn name maps to exactly one Mojang name across all MC classes
    (calls `.x(`, `::x`, `override fun x(`, implicit-this `x(`; Kotlin getter properties `.x`)
  - type descriptors and member names inside mixin annotation strings
Everything else is left for the compiler-driven passes. Usage: remap_src.py <dir> [<dir>...]
"""
import json, os, re, sys, collections

W = os.path.dirname(os.path.abspath(__file__))
M = json.load(open(os.path.join(W, 'maps.json')))

CLS = {}          # yarn dotted (nested with '.') -> mojang dotted
CLS_INTERNAL = {}  # yarn internal (a/b/C$D) -> mojang internal
for y, m in M['classes'].items():
    CLS[y.replace('$', '.')] = m.replace('$', '.')
    CLS_INTERNAL[y.replace('.', '/')] = m.replace('.', '/')
YPKG = collections.defaultdict(list)  # yarn package -> [yarn top-level simple names]
for y in M['classes']:
    if '$' not in y:
        pkg, _, simple = y.rpartition('.')
        YPKG[pkg].append(simple)

STOP = {'get', 'set', 'add', 'remove', 'contains', 'size', 'put', 'of', 'copy', 'equals', 'hashCode', 'toString',
        'apply', 'accept', 'test', 'run', 'call', 'create', 'build', 'value', 'values', 'valueOf', 'name', 'type',
        'init', 'tick', 'update', 'render', 'register', 'random', 'id', 'x', 'y', 'z', 'length', 'invoke', 'clear',
        'isEmpty', 'iterator', 'stream', 'map', 'filter', 'forEach', 'close', 'start', 'stop', 'reset', 'read', 'write'}


# Names that also exist in Kotlin/Java standard libraries: a global rename would hit non-MC receivers
# (e.g. Yarn MultiNoiseUtil.toFloat -> unquantizeCoord would rewrite every Number.toFloat()).
STOP |= {'toInt', 'toFloat', 'toDouble', 'toLong', 'toShort', 'toByte', 'toChar', 'intValue', 'floatValue',
         'doubleValue', 'longValue', 'compareTo', 'charAt', 'substring', 'indexOf', 'startsWith', 'endsWith', 'trim',
         'split', 'format', 'replace', 'isBlank', 'addAll', 'removeAll', 'keys', 'entries', 'getKey', 'getValue',
         'next', 'hasNext', 'min', 'max', 'abs', 'sqrt', 'sin', 'cos', 'floor', 'ceil', 'round', 'nextInt',
         'nextFloat', 'nextDouble', 'nextBoolean', 'nextGaussian', 'nextLong', 'sort', 'reverse', 'first', 'last',
         'plus', 'minus', 'times', 'div', 'rem', 'unaryMinus', 'not', 'and', 'or', 'xor', 'shl', 'shr', 'inc', 'dec',
         'also', 'let', 'takeIf', 'with', 'use', 'lazy', 'join', 'append', 'insert', 'delete', 'find', 'any', 'all',
         'none', 'count', 'sum', 'average', 'toList', 'toSet', 'toMap', 'toArray', 'toTypedArray', 'asList', 'offer',
         'poll', 'peek', 'push', 'pop', 'getOrDefault', 'computeIfAbsent', 'containsKey', 'orElse', 'isPresent',
         'ifPresent', 'orElseThrow', 'getAsInt', 'normalize', 'negate', 'scale', 'distance', 'dot', 'cross', 'lerp',
         'clamp', 'sign', 'mod', 'pow', 'exp', 'log', 'until', 'step', 'coerceIn', 'coerceAtLeast', 'coerceAtMost'}
_KT = os.path.join(W, 'ktstd.json')
if os.path.exists(_KT):
    for _c in json.load(open(_KT)).values():
        STOP |= {m.partition('(')[0] for m in _c['m']}

GECKO = {}  # GeckoLib 4 (software.bernie.geckolib) -> GeckoLib 5 (com.geckolib) by unique simple name
_GK = os.path.join(W, 'gecko5.json')
if os.path.exists(_GK):
    _by = collections.defaultdict(list)
    for _c in json.load(open(_GK)):
        _by[_c.rpartition('/')[2].replace('$', '.')].append(_c.replace('/', '.').replace('$', '.'))
    GECKO = {k: v[0] for k, v in _by.items() if len(v) == 1}


def build_member_maps():
    meth, prop = collections.defaultdict(set), collections.defaultdict(set)
    for owner, ms in M['methods'].items():
        for key, moj in ms.items():
            name, _, desc = key.partition('(')
            meth[name].add(moj)
            if desc.startswith(')') and not desc.startswith(')V'):
                for pre in ('get', 'is'):
                    if name.startswith(pre) and len(name) > len(pre) and name[len(pre)].isupper():
                        yp = name[3].lower() + name[4:] if pre == 'get' else name
                        if moj.startswith('get') and len(moj) > 3 and moj[3].isupper():
                            prop[yp].add(moj[3].lower() + moj[4:])
                        elif moj.startswith('is') and len(moj) > 2 and moj[2].isupper():
                            prop[yp].add(moj)
                        else:
                            prop[yp].add(moj + '()')
    for owner, fs in M['fields'].items():
        for y, moj in fs.items():
            prop[y].add(moj)
    meth = {k: next(iter(v)) for k, v in meth.items() if len(v) == 1 and next(iter(v)) != k and k not in STOP and not k.startswith('method_')}
    prop = {k: next(iter(v)) for k, v in prop.items() if len(v) == 1 and next(iter(v)) != k and k not in STOP and not k.startswith('field_')}
    return meth, prop


METH, PROP = build_member_maps()


def own_names(files):
    funs, props = set(), set()
    for f in files:
        for line in open(f, encoding='utf-8'):
            if 'override' in line:
                continue
            for m in re.finditer(r'\bfun\s+(?:<[^>]*>\s*)?(?:[\w.<>?]+\.)?(\w+)\s*\(', line):
                funs.add(m.group(1))
            for m in re.finditer(r'\b(?:val|var)\s+(\w+)', line):
                props.add(m.group(1))
    return funs, props


def map_fqn(fqn):
    """Map a dotted yarn reference that may end in nested classes or a member."""
    if fqn in CLS:
        return CLS[fqn]
    head, _, tail = fqn.rpartition('.')
    if head in CLS:  # class + member (e.g. Kotlin import of a static member)
        return CLS[head] + '.' + tail
    return None


def remap_text(src, own_funs, own_props, is_java):
    out_lines, imported, extra_imports, imported_fqn = [], {}, [], {}
    used_words = set(re.findall(r'\b[A-Z]\w*', src))
    for line in src.split('\n'):
        m = re.match(r'^(\s*import\s+(?:static\s+)?)([\w.]+)(\.\*)?(\s+as\s+\w+)?(\s*;?\s*\r?)$', line)
        if m and m.group(2).startswith('software.bernie.geckolib') and not m.group(3):
            simple = m.group(2).rpartition('.')[2]
            if simple in GECKO:
                out_lines.append(m.group(1) + GECKO[simple] + (m.group(4) or '') + m.group(5))
                continue
        if m and m.group(2).startswith('net.minecraft'):
            pre, fqn, star, alias, post = m.group(1), m.group(2), m.group(3), m.group(4) or '', m.group(5)
            if star and fqn in YPKG:
                for simple in YPKG[fqn]:
                    if simple in used_words and fqn + '.' + simple in CLS:
                        tgt = CLS[fqn + '.' + simple]
                        imported[simple] = tgt.rpartition('.')[2]
                        imported_fqn[simple] = fqn + '.' + simple
                        extra_imports.append(pre + tgt + post)
                continue
            if star and fqn in CLS:  # import Outer.*
                out_lines.append(pre + CLS[fqn] + '.*' + post)
                continue
            tgt = map_fqn(fqn)
            if tgt:
                if fqn in CLS and not alias:
                    ysimple = fqn.rpartition('.')[2]
                    imported[ysimple] = tgt.rpartition('.')[2]
                    imported_fqn[ysimple] = fqn
                out_lines.append(pre + tgt + alias + post)
                continue
        out_lines.append(line)
    if extra_imports:
        idx = max((i for i, l in enumerate(out_lines) if re.match(r'^\s*import\s', l)), default=0)
        out_lines[idx + 1:idx + 1] = sorted(set(extra_imports))
    body_lines = ['' if re.match(r'^\s*(import|package)\s', l) else l for l in out_lines]
    # keep imports in place: transform only non-import lines, then restore the import lines
    text = '\n'.join(body_lines)
    text = remap_body(text, imported, imported_fqn, is_java, own_funs, own_props)
    res = text.split('\n')
    for i, l in enumerate(out_lines):
        if re.match(r'^\s*(import|package)\s', l):
            res[i] = l
    return '\n'.join(res)


NESTED = collections.defaultdict(list)  # yarn outer dotted -> [(yarn inner simple, mojang inner simple)]
for nk, nv in CLS.items():
    NESTED[nk.rpartition('.')[0]].append((nk.rpartition('.')[2], nv.rpartition('.')[2]))


def remap_body(text, imported, imported_fqn, is_java, own_funs, own_props):
    # fully-qualified references in code (single pass)
    text = re.sub(r'\bnet\.minecraft(?:\.\w+)+', lambda mm: map_fqn(mm.group(0)) or mm.group(0), text)

    # Outer.Inner and simple names of imported classes, one regex pass so renames never chain
    repl = {}
    for ysimple, msimple in imported.items():
        for yi, mi in NESTED.get(imported_fqn[ysimple], []):
            repl[ysimple + '.' + yi] = msimple + '.' + mi
        if ysimple != msimple:
            repl[ysimple] = msimple
    if repl:
        rx = re.compile(r'(?<![\w.$"])(' + '|'.join(re.escape(k) for k in sorted(repl, key=len, reverse=True)) + r')\b')
        text = rx.sub(lambda mm: repl[mm.group(1)], text)

    # mixin descriptor strings: Lnet/minecraft/...;
    text = re.sub(r'L(net/minecraft/[\w/$]+);', lambda mm: 'L' + CLS_INTERNAL.get(mm.group(1), mm.group(1)) + ';', text)

    def sub_meth(mm):
        name = mm.group(2)
        if name in METH and name not in own_funs:
            return mm.group(1) + METH[name] + mm.group(3)
        return mm.group(0)
    text = re.sub(r'(\.|::|\bfun\s+|(?<=[\s(!,=\[{])(?=[a-z]))(\w+)(\s*\()', sub_meth, text)
    if not is_java:
        def sub_prop(mm):
            name = mm.group(1)
            if name in PROP and name not in own_props and name not in own_funs:
                return '.' + PROP[name]
            return mm.group(0)
        text = re.sub(r'\.([a-z]\w*)\b(?!\s*[(\w])', sub_prop, text)
    text = re.sub(r'(method\s*=\s*\{?\s*")(\w+)(")', lambda mm: mm.group(1) + METH.get(mm.group(2), mm.group(2)) + mm.group(3), text)
    return text


def main(dirs):
    files = [os.path.join(r, f) for d in dirs for r, _, fs in os.walk(d) for f in fs if f.endswith(('.kt', '.java'))]
    own_funs, own_props = own_names([f for f in files if f.endswith('.kt')])
    changed = 0
    for f in files:
        src = open(f, encoding='utf-8', newline='').read()
        new = remap_text(src, own_funs, own_props, f.endswith('.java'))
        if new != src:
            open(f, 'w', encoding='utf-8', newline='').write(new)
            changed += 1
    print(f'files {len(files)} changed {changed}; unique method renames {len(METH)}, property renames {len(PROP)}')
    print('skipped (own declarations):', sorted((own_funs | own_props) & (set(METH) | set(PROP)))[:80])


if __name__ == '__main__':
    main(sys.argv[1:])
