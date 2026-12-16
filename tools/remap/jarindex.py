"""Index jars: class -> super, interfaces, method name+desc, field names. Minimal class-file parser.
Usage: jarindex.py out.json jar1 [jar2 ...]
"""
import json, struct, sys, zipfile


def parse(data):
    if data[:4] != b'\xca\xfe\xba\xbe':
        return None
    i = 10
    n = struct.unpack('>H', data[8:10])[0]
    cp = [None] * n
    k = 1
    while k < n:
        tag = data[i]
        if tag == 1:
            ln = struct.unpack('>H', data[i + 1:i + 3])[0]
            cp[k] = data[i + 3:i + 3 + ln].decode('utf-8', 'replace')
            i += 3 + ln
        elif tag in (3, 4):
            i += 5
        elif tag in (5, 6):
            i += 9
            k += 1
        elif tag == 7 or tag == 8 or tag == 16 or tag == 19 or tag == 20:
            cp[k] = ('ref', struct.unpack('>H', data[i + 1:i + 3])[0]) if tag == 7 else None
            i += 3
        elif tag in (9, 10, 11, 12, 17, 18):
            i += 5
        elif tag == 15:
            i += 4
        else:
            raise ValueError('bad tag %d' % tag)
        k += 1

    def cname(idx):
        if idx == 0:
            return None
        return cp[cp[idx][1]]
    access, this, sup = struct.unpack('>HHH', data[i:i + 6])
    i += 6
    ni = struct.unpack('>H', data[i:i + 2])[0]
    i += 2
    itfs = [cname(struct.unpack('>H', data[i + 2 * j:i + 2 * j + 2])[0]) for j in range(ni)]
    i += 2 * ni

    def members(i):
        cnt = struct.unpack('>H', data[i:i + 2])[0]
        i += 2
        out = []
        for _ in range(cnt):
            acc, nm, ds, ac = struct.unpack('>HHHH', data[i:i + 8])
            i += 8
            for _ in range(ac):
                ln = struct.unpack('>I', data[i + 2:i + 6])[0]
                i += 6 + ln
            out.append((cp[nm], cp[ds], acc))
        return out, i
    fields, i = members(i)
    methods, i = members(i)
    return cname(this), cname(sup), itfs, fields, methods, access


def index(jars):
    out = {}
    for j in jars:
        z = zipfile.ZipFile(j)
        for n in z.namelist():
            if not n.endswith('.class') or n.startswith('META-INF/'):
                continue
            r = parse(z.read(n))
            if not r:
                continue
            this, sup, itfs, fields, methods, acc = r
            out[this] = {'super': sup, 'itf': itfs, 'f': sorted({f[0] for f in fields}),
                         'm': sorted({m[0] + m[1] for m in methods}), 'acc': acc}
    return out


if __name__ == '__main__':
    idx = index(sys.argv[2:])
    json.dump(idx, open(sys.argv[1], 'w'))
    print(len(idx), 'classes')
