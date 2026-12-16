"""Subset local Noto CJK (OFL) into the glyphs used by the prototype."""
from pathlib import Path
from fontTools.ttLib import TTFont
from fontTools import subset
import sys,string
r=Path(__file__).resolve().parents[1]/'Unity'/'Assets'
chars=string.printable+'♡' + (r/'Resources/Bitao.txt').read_text(encoding="utf-8")+''.join(p.read_text(encoding="utf-8") for p in r.rglob('*.cs'))
f=TTFont(sys.argv[1],fontNumber=2)
ss=subset.Subsetter()
ss.populate(text=chars)
ss.subset(f)
for record in f['name'].names:
    if record.nameID in [1,3,4,6,16]:
        record.string=('JianghuUI' if record.nameID!=6 else 'JianghuUI-Bold').encode(record.getEncoding())
f.save(r/'Resources/JianghuUI.otf')
print('Missing:',set(chars)-set(map(chr,f.getBestCmap()))-set(string.whitespace)-{'♡'})
