"""Turn a published .NET 8 browser build into a local double-clickable HTML."""
from pathlib import Path
import re,base64,json,sys
base=Path(sys.argv[1])
fw=base/'_framework'
def uri(p,kind):
    data=p.read_bytes()
    if p.name.startswith('dotnet.native.') and p.suffix=='.js':
        # Inline JS modules have data: URLs. The fallback wasm URL cannot be relative.
        data=data.replace(b'new URL("dotnet.native.wasm",import.meta.url).href',b'"dotnet.native.wasm"')
    return 'data:'+kind+';base64,'+base64.b64encode(data).decode()
html=(base/'index.html').read_text(encoding='utf8').replace('./JianghuUI.otf',uri(base/'JianghuUI.otf','font/otf'))
loader=(fw/'dotnet.js').read_text(encoding='utf8')
name=re.search(r'(\w+) as dotnet[,}]',loader).group(1)
data={f.name:uri(f,{'.js':'text/javascript','.json':'application/json','.wasm':'application/wasm'}[f.suffix]) for f in fw.iterdir() if f.suffix in ('.js','.wasm','.json') and f.name!='dotnet.js'}
stage=(base/'stage.js').read_text(encoding='utf8')
game=(base/'game.js').read_text(encoding='utf8').split('\n',2)[-1]
game=game.replace("dotnet.withConfigSrc(new URL('./_framework/blazor.boot.json',import.meta.url).href)", "dotnet.withConfigSrc('blazor.boot.json').withResourceLoader((t,n)=>t==='dotnetjs'?assets[n]:fetch(assets[n]))")
for f,m in [('Bitao.txt','text/plain'),('Hud.png','image/png'),('Mountain.png','image/png')]:
    game=game.replace('./'+f,uri(base/f,m))
game=game.replace('，通过 HTTP 访问','')
scripts='<script type="module">\n'+loader+'\nwindow.loader8='+name+';\n</script>\n'
scripts+='<script type="module">\nconst dotnet=window.loader8,assets='+json.dumps(data)+';\n'+stage+'\n'+game+'\n</script>'
html=html.replace('<script type="module" src="./game.js"></script>',scripts)
Path(sys.argv[2]).write_text(html,encoding='utf8')
