using System;
using System.Collections.Generic;

namespace Jianghu {
    public enum Panel { None, Talk, Map, Menu, List, Detail, Player, End, Help, Quest }
    public enum Phase { Meet, Accepted, Practice, Travel, Arrived }

    // Offline authority. No persistent progress and no writes to the legacy server.
    public sealed class Session {
        public readonly Level L;
        public Pt Player;
        public Phase Stage;
        public Panel Window;
        public int Selected=-1, Group, ActiveSkill=-1, Bar;
        public string Detail="",Notice="";
        public double Now,Flash,Timer,Mana=100,Yaw=.38,Stride;
        public readonly double[] Cooldown=new double[8];
        public readonly string[] Skills={"普通攻击","破空斩","玄冰诀","凝霜剑雨","冰心回气","寒霜护体","千里冰封","太虚神剑诀"};
        public bool Moving,Grid;
        public int Exp,Money,Medicine;
        public List<Pt> Path=new List<Pt>();
        int approach=-1;
        bool inDoor;
        public Session(Level l) { L=l; Player=l.Spawn; }
        public void Toast(string s){ Notice=s; Timer=1.9; }
        public void Stop(){ Path.Clear();approach=-1;Moving=false; }
        public void Open(Panel p){ Window=p;Stop(); Timer=0; }
        public void WalkTo(Pt p,int resident=-1) {
            Stop();
            var route=L.Route(Player,p);
            if(route==null){ Toast("前方不通，试试别处");return; }
            Path=route;approach=resident;
        }
        public void Visit(int i) {
            Open(Panel.None);Selected=i;
            if(Player.Distance(L.Residents[i].Pos)<=46)Open(Panel.Talk);
            else WalkTo(L.Residents[i].Pos,i);
        }
        public void Guide() {
            Open(Panel.None);
            if(Stage<Phase.Practice)Visit(L.Host);
            else if(Stage==Phase.Practice)Cast(2);
            else if(Stage==Phase.Arrived)Open(Panel.End);
            else { Selected=-1;WalkTo(L.Door);Toast("正在前往东南山口"); }
        }
        public void Advance() {
            if(Window==Panel.Talk) {
                if(Selected==L.Host) {
                    if(Stage==Phase.Meet){ Stage=Phase.Accepted;return; }
                    if(Stage==Phase.Accepted) {
                        Exp+=int.Parse(L.Quest[4]); Money+=int.Parse(L.Quest[5]); Medicine+=int.Parse(L.Quest[7]);
                        Stage=Phase.Practice;Open(Panel.None);Selected=-1;
                        Toast("经验 +"+Exp+"   铜钱 +"+Money+"   "+L.Quest[6]+" ×"+Medicine);return;
                    }
                }
                Open(Panel.None);return;
            }
            if(Window==Panel.End) { Restart();return; }
            if(Window==Panel.Quest){Guide();return;}
            if(Window!=Panel.None){ Open(Panel.None);return; }
            if(Selected>=0)Visit(Selected);else Guide();
        }
        public void Restart(){
            Stage=Phase.Meet; Exp=Money=Medicine=Bar=0; Flash=0;Mana=100;ActiveSkill=-1;
            Array.Clear(Cooldown,0,8);Selected=-1;Player=L.Spawn;inDoor=false;
            Yaw=.38;Grid=false;Open(Panel.None);
        }
        public void Select() {
            Stop();
            var nearby=new List<int>();
            for(int i=0;i<L.Residents.Count;i++)nearby.Add(i);
            nearby.Sort((a,b)=>Player.Distance(L.Residents[a].Pos).CompareTo(Player.Distance(L.Residents[b].Pos)));
            int next=nearby[(nearby.IndexOf(Selected)+1)%nearby.Count];
            Selected=next;Toast("已选中 "+L.Residents[next].Name+"，按确定前往");
        }
        public void Cast(int i) {
            if(Window!=Panel.None || i<0 || i>7)return;
            if(Cooldown[i]>0){Toast(Skills[i]+" 尚在冷却");return;}
            int cost=i==2?14:i==0||i==4?0:8;
            if(Mana<cost){Toast("内力不足，试试冰心回气");return;}
            Mana=Math.Min(100,Mana-cost+(i==4?22:0));
            Cooldown[i]=i==2?4:i==0?.55:2;
            ActiveSkill=i;Flash=1.15;Timer=0;
            if(Stage==Phase.Practice && i==2){Stage=Phase.Travel;Selected=-1;}
        }
        public void Tick(double dt,double dx,double dy){
            dt=Math.Min(.1,Math.Max(0,dt)); Now+=dt;
            Timer=Math.Max(0,Timer-dt); Flash=Math.Max(0,Flash-dt);
            for(int i=0;i<8;i++)Cooldown[i]=Math.Max(0,Cooldown[i]-dt);
            Moving=false;
            if(Window!=Panel.None)return;
            if(Flash==0)Mana=Math.Min(100,Mana+dt*3);
            double len=Math.Sqrt(dx*dx+dy*dy);
            if(len>.01)Stop();
            for(double left=dt*143;left>.00001;){
                if(approach>=0 && Player.Distance(L.Residents[approach].Pos)<=44) {
                    Yaw=L.Residents[approach].Pos.X>=Player.X?.62:-.62;Open(Panel.Talk);return;
                }
                double step=Math.Min(1.5,left);
                double x,y;
                if(len>.01){x=dx/len;y=dy/len;}
                else {
                    if(Path.Count==0)break;
                    var end=Path[0];double d=Player.Distance(end);
                    if(d<.0001){Path.RemoveAt(0);continue;}
                    x=(end.X-Player.X)/d;y=(end.Y-Player.Y)/d;step=Math.Min(step,d);
                }
                var p=new Pt(Player.X+x*step,Player.Y+y*step);
                if(!L.StepOk(Player,p)){
                    if(len>.01 && x*y!=0 && L.Walk(new Pt(p.X,Player.Y)))p=new Pt(p.X,Player.Y);
                    else if(len>.01 && x*y!=0 && L.Walk(new Pt(Player.X,p.Y)))p=new Pt(Player.X,p.Y);
                    else {Stop();break;}
                }
                Yaw=Math.Atan2(x,y);Player=p;Moving=true;Stride+=step*.115;left-=step;
                bool at=L.IsDoor(p);
                if(at && !inDoor){
                    inDoor=true;
                    if(Stage==Phase.Travel){Stage=Phase.Arrived; Open(Panel.End);return;}
                    if(Stage<Phase.Travel)Toast("先完成碧桃的指引，再下山");
                }
                inDoor=at;
            }
            if(inDoor && Stage==Phase.Travel){Stage=Phase.Arrived;Open(Panel.End);}
        }
    }
}
