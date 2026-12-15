import socket, struct, time

def sstr(s):
    b = s.encode('gbk', 'replace')
    return struct.pack('>H', len(b)) + b

payload = bytes([2, 1, 9, 0, 61]) + sstr('0001') + sstr('') + sstr('') + sstr('') + b'\x00' + sstr('')
frame = struct.pack('>HHB H', 9253, len(payload) + 3, 3, 1) + payload
print('frame', frame.hex())

for host, port in [('198.18.1.155', 29001), ('39.109.109.38', 29001), ('198.18.1.155', 2888)]:
    try:
        s = socket.create_connection((host, port), timeout=8)
        s.settimeout(12)
        s.sendall(frame)
        print(host, port, 'sent', len(frame))
        try:
            data = s.recv(4096)
            print('resp', len(data), data.hex())
        except socket.timeout:
            print('no response (timeout)')
        s.close()
    except Exception as e:
        print(host, port, 'ERR', type(e).__name__, e)
