# -*- coding: utf-8 -*-
import os, subprocess, sys, time
BASE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
LOG = os.path.join(BASE, 'work', 'out', '_farm_super.log')
os.environ['PYTHONIOENCODING'] = 'utf-8'
while True:
    with open(LOG, 'a', encoding='utf-8') as f:
        f.write('\n=== %s start ===\n' % time.strftime('%H:%M:%S')); f.flush()
        p = subprocess.Popen([sys.executable, '-u', os.path.join(BASE, 'tools', '_farm_v6.py'), '7200', '1008', '22'],
                             stdout=f, stderr=subprocess.STDOUT, cwd=BASE)
        rc = p.wait()
    if rc == 3:
        break
    time.sleep(3)
