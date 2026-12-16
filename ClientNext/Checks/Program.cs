using System;
using System.IO;
using System.Linq;
using Jianghu;

void Check(bool ok,string what) { if(!ok)throw new Exception(what); }
var l=new Level(File.ReadAllText("Unity/Assets/Resources/Bitao.txt"));
var view=new ScreenModel(l);
var s=view.S;
void Until(Func<bool> predicate,int limit=3000){
    for(int t=0;t<limit&&!predicate();t++){s.Tick(1.0/60,0,0); Check(l.Walk(s.Player),"blocked cell");}
    Check(predicate(),"timed out "+s.Stage+" "+s.Window+" "+s.Player.X+" "+s.Player.Y);
    view.Render();
}
int count=0,doors=0,paths=0;
for(int i=0;i<l.Width*l.Height;i++){
    var p=l.Center(i);
    Check(ScreenModel.Unproject(ScreenModel.Project(p)).Distance(p)<.00001,"projection");
    if(l.IsDoor(p))doors++;
    if(!l.Walk(p))continue;
    count++;
    var r=l.Route(l.Spawn,p);
    if(r==null)continue;
    var a=l.Spawn;
    foreach(var b in r){
        int steps=(int)Math.Ceiling(a.Distance(b));
        for(int j=1;j<=steps;j++)Check(l.Walk(new Pt(a.X+(b.X-a.X)*j/steps,a.Y+(b.Y-a.Y)*j/steps)),"path sample");
        a=b;
    }
    paths++;
}
Check(count==687 && doors==12 && paths==687,"walkable/exit/reachable "+count+"/"+doors+"/"+paths);
Console.WriteLine($"PASS level 1001: {count} open, {paths} reachable, {doors} gate cells; paths sampled every <=1 world unit");
foreach(var pair in new[]{(new Pt(730,330),new Pt(710,410)),(new Pt(290,430),new Pt(170,550))}){
    s.Player=pair.Item1; s.WalkTo(pair.Item2);
    Until(()=>s.Player.Distance(pair.Item2)<.01);
}
Check(l.Route(l.Spawn,new Pt(283,133))==null,"obstruction");
s.Restart();
for(int i=0;i<l.Residents.Count;i++){
    s.Visit(i);Until(()=>s.Window==Panel.Talk);Check(s.Selected==i && s.Player.Distance(l.Residents[i].Pos)<=46,"approach");s.Restart();
}
Console.WriteLine("PASS both turn regressions and all 6 NPC approaches");
view.Render();view.Tap(56,76);Until(()=>s.Window==Panel.Talk);
view.Tap(320,273);Check(s.Stage==Phase.Accepted,"accept");
view.Key(0);view.Key(9);view.Key(9);Check(s.Stage==Phase.Practice,"deliver");
s.Visit(l.Host);s.Advance();Check(s.Money==35 && s.Exp==100 && s.Medicine==2,"duplicate rewards");
view.Render();view.Tap(295,321);view.Key(3);
Check(s.Stage==Phase.Travel&&s.Mana==86&&s.Cooldown[2]==4,"skill gating");
view.Tap(67,73);Until(()=>s.Window==Panel.End);
Check(l.IsDoor(s.Player) && s.Stage==Phase.Arrived,"portal");
view.Key(9);Check(s.Player.Distance(l.Spawn)==0&&s.Exp==0&&s.Stage==Phase.Meet,"restart");
Console.WriteLine("PASS accept, close, deliver, idempotence, cooldown, portal and restart");
s.WalkTo(l.Door);s.Tick(.03,0,1);Check(s.Path.Count==0,"manual override");
for(int n=0;n<200;n++)s.Tick(.033,-1,-1);
Check(l.Walk(s.Player),"edge");
view.Tap(534,26);Check(s.Window==Panel.Menu,"menu");view.Tap(168,130);view.Tap(230,116);
Check(s.Window==Panel.Player,"player");view.Key(0);view.Tap(604,50);view.Tap(443,290);Check(s.Grid,"map");
Check(l.Menus.Take(8).Sum(a=>a.Length-2)==39,"menu count");
for(int i=0;i<7;i++){
    Figure m=new Figure(i);
    Check(m.Indices.Max()<m.Vertices.Count/Figure.Stride && m.Vertices.All(float.IsFinite),"mesh");
}
Console.WriteLine("PASS bounds, manual override, menu 8/39, map toggle, 7 meshes");
