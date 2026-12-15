import struct, re, sys, json

path = sys.argv[1] if len(sys.argv) > 1 else r'E:\dev\game\醉江湖\work\analysis\classes.dex'
d = open(path, 'rb').read()
u4 = lambda o: struct.unpack_from('<I', d, o)[0]
n = u4(0x38); off = u4(0x3c)
strs = []
for i in range(n):
    o = u4(off + i * 4); shift = 0; ln = 0
    while True:
        b = d[o]; o += 1; ln |= (b & 0x7f) << shift; shift += 7
        if not b & 0x80: break
    end = d.index(b'\x00', o)
    strs.append(d[o:end].decode('utf-8', 'replace'))

urls = sorted({s for s in strs if re.search(r'https?://', s)})
ips = sorted({s for s in strs if re.fullmatch(r'\d{1,3}(\.\d{1,3}){3}(:\d+)?', s)})
classes = sorted({s[1:-1].replace('/', '.') for s in strs if s.startswith('L') and s.endswith(';') and '/' in s})
pkgs = sorted({'/'.join(c.split('/')[:3]) for c in classes if c.startswith(('com/t4game', 'com/zjh', 'cn/'))})
print('## URLS', len(urls))
for s in urls: print(s)
print('## IPS', len(ips), ips)
print('## T4 classes', len([c for c in classes if c.startswith('com.t4game')]))
for c in [c for c in classes if c.startswith('com.t4game')][:200]: print(c)
print('## all third-party roots')
roots = {}
for c in classes:
    parts = c.split('.')
    if len(parts) >= 2:
        roots['.'.join(parts[:2])] = roots.get('.'.join(parts[:2]), 0) + 1
for k, v in sorted(roots.items(), key=lambda x: -x[1])[:40]: print(k, v)
