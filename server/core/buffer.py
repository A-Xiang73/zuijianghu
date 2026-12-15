"""§6.2 core/buffer：IoBuffer 镜像 —— 大端 Reader / Writer。"""

from __future__ import annotations

import struct


class Reader:
    __slots__ = ("data", "pos")

    def __init__(self, data: bytes):
        self.data = data
        self.pos = 0

    def _take(self, n: int) -> bytes:
        if self.pos + n > len(self.data):
            raise ValueError(f"read past end: need {n} at {self.pos}, len {len(self.data)}")
        out = self.data[self.pos:self.pos + n]
        self.pos += n
        return out

    def u8(self) -> int:
        return self._take(1)[0]

    def i8(self) -> int:
        return struct.unpack(">b", self._take(1))[0]

    def u16(self) -> int:
        return struct.unpack(">H", self._take(2))[0]

    def i16(self) -> int:
        return struct.unpack(">h", self._take(2))[0]

    def i32(self) -> int:
        return struct.unpack(">i", self._take(4))[0]

    def u32(self) -> int:
        return struct.unpack(">I", self._take(4))[0]

    def i64(self) -> int:
        return struct.unpack(">q", self._take(8))[0]

    def string(self) -> str:
        n = self.u16()
        if n == 0:
            return ""
        return self._take(n).decode("utf-8", "replace")

    def remaining(self) -> int:
        return len(self.data) - self.pos


class Writer:
    __slots__ = ("buf",)

    def __init__(self):
        self.buf = bytearray()

    def u8(self, v: int) -> "Writer":
        self.buf.append(v & 0xFF)
        return self

    def i8(self, v: int) -> "Writer":
        self.buf.extend(struct.pack(">b", v))
        return self

    def u16(self, v: int) -> "Writer":
        self.buf.extend(struct.pack(">H", v & 0xFFFF))
        return self

    def i16(self, v: int) -> "Writer":
        self.buf.extend(struct.pack(">h", v))
        return self

    def i32(self, v: int) -> "Writer":
        self.buf.extend(struct.pack(">i", v))
        return self

    def u32(self, v: int) -> "Writer":
        self.buf.extend(struct.pack(">I", v & 0xFFFFFFFF))
        return self

    def i64(self, v: int) -> "Writer":
        self.buf.extend(struct.pack(">q", v))
        return self

    def string(self, s: str) -> "Writer":
        raw = (s or "").encode("utf-8")
        if len(raw) > 0xFFFF:
            raw = raw[:0xFFFF]
        self.buf.extend(struct.pack(">H", len(raw)))
        self.buf.extend(raw)
        return self

    def raw(self, b: bytes) -> "Writer":
        self.buf.extend(b)
        return self

    def data(self) -> bytes:
        return bytes(self.buf)
