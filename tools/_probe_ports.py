# -*- coding: utf-8 -*-
"""对原服主机做常见端口探测（只做 TCP connect，判断是否有可用的管理面）。"""
import socket, concurrent.futures, time
HOST = 'pay.zjh.open91.cc.cd'
try:
    ip = socket.gethostbyname(HOST)
    print('resolve', HOST, '->', ip, flush=True)
except Exception as e:
    print('resolve fail', e); raise SystemExit(1)
ports = [21,22,23,25,80,110,143,443,445,873,1080,1433,1521,2049,2375,3000,3306,3389,5432,5601,5672,5900,6379,7001,8000,8080,8081,8443,8888,9000,9090,9200,10000,11211,27017,29001]
ports += list(range(29000, 29021))
def probe(p):
    s = socket.socket(); s.settimeout(1.2)
    try:
        s.connect((ip, p)); return p, True
    except Exception:
        return p, False
    finally:
        s.close()
t0 = time.time()
with concurrent.futures.ThreadPoolExecutor(max_workers=64) as ex:
    res = list(ex.map(probe, sorted(set(ports))))
opens = [p for p, ok in res if ok]
print('open:', opens, 'elapsed %.1fs' % (time.time()-t0), flush=True)
