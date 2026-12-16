"""Build a static, portable browser host. Requires .NET SDK 8 and its browser runtime pack."""
from pathlib import Path
import shutil,subprocess,sys
base=Path(__file__).resolve().parents[1]
out=Path(sys.argv[1]).resolve() if len(sys.argv)>1 else base/'Build'/'Web'
if '--static' not in sys.argv:
    subprocess.run(['dotnet','publish','Preview','-c','Release','-o',str(out),'-p:UseSharedCompilation=false'],cwd=base,check=True)
web=out/'wwwroot'
shutil.copytree(base/'Preview/wwwroot',web,dirs_exist_ok=True)
for item in (base/'Unity/Assets/Resources').iterdir():
    if item.suffix in ['.txt','.otf','.png']:shutil.copy2(item,web)
print(web)
