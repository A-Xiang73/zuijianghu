import socket, sys, time

def probe(host, port, timeout=6):
    t0 = time.time()
    try:
        s = socket.create_connection((host, port), timeout=timeout)
        s.settimeout(timeout)
        print('connected', host, port, 'in', round((time.time()-t0)*1000), 'ms')
        try:
            data = s.recv(64)
            print('banner', data.hex())
        except socket.timeout:
            print('no banner')
        s.close()
        return True
    except Exception as e:
        print('fail', host, port, type(e).__name__, e)
        return False

for hp in [('198.18.1.155', 29001), ('198.18.1.155', 2888), ('39.109.109.38', 29001), ('39.109.109.38', 2888), ('39.109.109.38', 443)]:
    probe(*hp)
