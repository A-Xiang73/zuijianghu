import sqlite3, sys
p = sys.argv[1]
c = sqlite3.connect(p)
for name, sql in c.execute("select name, sql from sqlite_master where type='table'"):
    print('TABLE', name)
    print(' ', sql)
    try:
        rows = list(c.execute(f'select * from "{name}" limit 20'))
        for r in rows:
            print('   ', str(r)[:400])
    except Exception as e:
        print('   err', e)
