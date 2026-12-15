import sqlite3
c = sqlite3.connect('server/data/zjh.db')
c.row_factory = sqlite3.Row
for r in c.execute('select id,name,grade,exp,money,hp,max_hp from roles'):
    print(dict(r))
