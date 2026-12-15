import sys
p = sys.argv[1]
off = int(sys.argv[2]) if len(sys.argv) > 2 else 0
n = int(sys.argv[3]) if len(sys.argv) > 3 else 128
d = open(p, "rb").read()
print(p, "size=%d" % len(d))
for i in range(off, min(len(d), off + n), 16):
    chunk = d[i:i + 16]
    print("%06x  %-47s  %s" % (i, chunk.hex(" "), "".join(chr(b) if 32 <= b < 127 else "." for b in chunk)))
