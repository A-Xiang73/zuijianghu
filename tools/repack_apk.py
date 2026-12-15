# Replace classes.dex inside an APK, keeping every other entry untouched.
# Optional --add <entry-name> <file> appends extra entries (e.g. assets/zjh-offline.zip).
#
# usage: python tools/repack_apk.py <base.apk> <classes.dex> <out.apk> [--add NAME FILE]...
import sys
import zipfile


def main() -> None:
    argv = sys.argv[1:]
    extra = []
    rest = []
    i = 0
    while i < len(argv):
        if argv[i] == "--add":
            extra.append((argv[i + 1], argv[i + 2]))
            i += 3
        else:
            rest.append(argv[i])
            i += 1
    base, dex, out = rest[0], rest[1], rest[2]
    src = zipfile.ZipFile(base)
    with zipfile.ZipFile(out, "w") as dst:
        for info in src.infolist():
            if info.filename == "classes.dex":
                data = open(dex, "rb").read()
            else:
                data = src.read(info.filename)
            new = zipfile.ZipInfo(info.filename, date_time=info.date_time)
            new.compress_type = info.compress_type
            new.external_attr = info.external_attr
            new.internal_attr = info.internal_attr
            new.create_system = info.create_system
            dst.writestr(new, data)
        for name, path in extra:
            data = open(path, "rb").read()
            new = zipfile.ZipInfo(name, date_time=(2026, 11, 30, 0, 0, 0))
            new.compress_type = zipfile.ZIP_DEFLATED
            new.external_attr = 0o644 << 16
            dst.writestr(new, data)
    print(f"wrote {out}")


if __name__ == "__main__":
    main()
