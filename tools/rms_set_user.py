import sqlite3, sys
p = sys.argv[1]
acct = sys.argv[2].encode()
c = sqlite3.connect(p)
row = c.execute("select record_pk, bytes, length(bytes) from record where recordstore_fk=7").fetchone()
print("before", row[0], row[2])
b = row[1]
assert b[0] == 1 and b[1:3] == b"\x00\x07", b[:6].hex()
old = b[3:10]
new = acct.ljust(7, b"0")[:7]
nb = b[:3] + new + b[10:]
c.execute("update record set bytes=? where record_pk=?", (nb, row[0]))
c.commit()
print("old", old, "new", nb[3:10], "len", len(nb))
