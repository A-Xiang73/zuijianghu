import socket, struct, time, sys

HOST = '198.18.1.155'
PORT = 29001

def sstr(s):
    b = s.encode('utf-8')
    return struct.pack('>H', len(b)) + b

def frame(cmd, payload, ftype=0):
    # 实测服务端 length 字段 = 2 + body，body = type(1) + cmd(2) + payload
    return struct.pack('>HHBH', 9253, len(payload) + 5, ftype, cmd & 0xffff) + payload

def recv_frame(s, timeout=8):
    s.settimeout(timeout)
    buf = b''
    # find magic
    while True:
        b = s.recv(1)
        if not b:
            return None
        buf += b
        if len(buf) >= 2:
            if buf[-2:] == b'\x24\x25':
                break
            buf = buf[-1:]
    hdr = s.recv(2)
    if len(hdr) < 2:
        return None
    ln = struct.unpack('>H', hdr)[0]
    data = b''
    while len(data) < ln - 2:
        chunk = s.recv(ln - 2 - len(data))
        if not chunk:
            break
        data += chunk
    return data

def dump(data):
    if data is None:
        print('  <no frame>')
        return
    print('  hex:', data.hex())
    for off in (0, 1, 2):
        if len(data) >= off + 2:
            cmd = struct.unpack_from('>H', data, off)[0]
            print(f'  cmd@{off}={cmd} ({cmd-65536 if cmd>32767 else cmd})')
    for off in range(0, min(len(data), 16)):
        if len(data) >= off + 2:
            n = struct.unpack_from('>H', data, off)[0]
            if 0 < n <= len(data) - off - 2:
                try:
                    txt = data[off+2:off+2+n].decode('utf-8')
                    if all(ord(c) >= 32 or c in '\r\n\t' for c in txt):
                        print(f'  str@{off}: {txt!r}')
                except Exception:
                    pass

def session(payload, cmd, ftype=0, label=''):
    print(f'== {label} cmd={cmd} ==')
    s = socket.create_connection((HOST, PORT), timeout=8)
    s.sendall(frame(99, b'\x00', ftype))
    try:
        d = recv_frame(s, 3)
        print(' after 99:'); dump(d)
    except socket.timeout:
        print(' after 99: timeout')
    s.sendall(frame(cmd, payload, ftype))
    try:
        d = recv_frame(s, 8)
        print(' reply:'); dump(d)
    except socket.timeout:
        print(' reply: timeout')
    s.close()

if __name__ == '__main__':
    # quick register (cmd 39)
    reg = bytes([2, 1, 9, 0, 61, 0, 0]) + sstr('0001') + sstr('') + b'\x00' + sstr('')
    session(reg, 39, 0, 'quick register')
    time.sleep(1)
    # quick login (cmd 22) with empty creds
    login = bytes([2, 1, 9, 0, 61]) + sstr('0001') + sstr('') + sstr('') + sstr('') + b'\x00' + sstr('')
    session(login, 22, 0, 'quick login')
