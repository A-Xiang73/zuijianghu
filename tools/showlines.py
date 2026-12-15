import io, sys
p = sys.argv[1]
a = int(sys.argv[2])
b = int(sys.argv[3])
L = io.open(p, encoding="utf-8", errors="replace").read().splitlines()
print("total", len(L))
for i in range(a - 1, min(b, len(L))):
    print("%d: %s" % (i + 1, L[i]))
