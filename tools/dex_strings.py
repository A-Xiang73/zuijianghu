import struct, sys, re, os

def parse(path, out_txt):
    d = open(path, 'rb').read()
    u4 = lambda o: struct.unpack_from('<I', d, o)[0]
    strs = []
    if d[:4] == b'dex\n':
        n = u4(0x38); off = u4(0x3c)
        for i in range(n):
            o = u4(off + i * 4); shift = 0; ln = 0
            while True:
                b = d[o]; o += 1; ln |= (b & 0x7f) << shift; shift += 7
                if not b & 0x80: break
            end = d.index(b'\x00', o)
            strs.append(d[o:end].decode('utf-8', 'replace'))
    else:
        # UTF-16LE string scan
        s = d.decode('utf-16-le', 'ignore')
        strs = re.findall(r'[\x20-\x7e\u4e00-\u9fff]{4,}', s)
    open(out_txt, 'w', encoding='utf-8').write('\n'.join(strs))
    return strs

if __name__ == '__main__':
    strs = parse(sys.argv[1], sys.argv[2])
    print('count', len(strs))
    for pat in ('http', '.com', '.cn', 'sdk', 'socket', 'login', 'Login', 'server', 'Server'):
        hits = [s for s in strs if pat in s]
        print('##', pat, len(hits))
        print('\n'.join(hits[:20]))
