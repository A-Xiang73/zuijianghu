using System;
using System.Collections.Generic;
using static System.Math;

namespace Jianghu {
    public struct Draw {
        public int Image,Color,Size;
        public double X,Y,W,H,Alpha;
        public string Text;
    }
    public struct Pose {
        public int Id;
        public double X,Y,Yaw,Swing,Cast;
    }
    public sealed class ScreenModel {
        public readonly Session S;
        public readonly List<Draw> Commands=new List<Draw>(150);
        public readonly List<Pose> Actors=new List<Pose>(7);
        readonly List<Hit> hits=new List<Hit>(40);
        struct Hit { public int Id;public double X,Y,W,H; }
        const int Cream=0xfff9dc,Gold=0xffdf8d,Mint=0x89ffdb,Dark=0x082838;
        // Only the world camera changes. The HUD and touch input stay in 640 x 360.
        static readonly double[] ZoomLevels={1.31,1.00,.84};
        static readonly string[] ZoomNames={"近景","标准","远景"};
        public int Lens {get;private set;}=1;
        public double Zoom=>ZoomLevels[Lens];
        public double ModelScale=>Zoom/ZoomLevels[0];
        public void SetLens(int index){
            Lens=Math.Max(0,Math.Min(ZoomLevels.Length-1,index));
            Render();
        }
        public void ShiftLens(int direction){
            if(S.Window==Panel.None)SetLens(Lens+direction);
        }
        readonly int[] xs={173,223,273,323,373,511,533,583},ys={300,300,300,300,300,288,238,228};
        readonly string[] directives={"与碧桃交谈","交付任务","施展玄冰诀","前往山口","试炼完成"};
        double camX,camY;
        Level L=>S.L;
        public ScreenModel(Level l){S=new Session(l);Render();}
        // Map calibration is independent of the authoritative world coordinates.
        static double Clamp(double a,double b,double c)=>Max(b,Min(a,c));
        static double T(double y)=>Clamp((330-y)/140,0,1);
        static double U(double x)=>Clamp((500-x)/380,0,1);
        // Control points move the stone crossing and the lower bridge onto the painted path.
        // The deformation is monotone in Y, including the transition to adjacent banks.
        static double Depth(double x,double y){
            double stones=Clamp(1-Abs(x-579)/120,0,1);
            double bridge=Clamp(1-Abs(x-622)/150,0,1);
            return y+24*T(y)+stones*58*Clamp(1-Abs(y-382)/81,0,1)
                +bridge*36*Clamp(1-Abs(y-627)/95,0,1);
        }
        public static Pt Project(Pt p)=>new Pt(p.X+48*T(p.Y)*U(p.X),Depth(p.X,p.Y));
        public static Pt Unproject(Pt p) {
            double lo=-30,hi=880;
            for(int i=0;i<36;i++){
                double mid=(lo+hi)*.5;
                double x0=BaseX(p.X,mid);
                if(Depth(x0,mid)<p.Y)lo=mid;else hi=mid;
            }
            double y=(lo+hi)*.5;
            return new Pt(BaseX(p.X,y),y);
        }
        static double BaseX(double projected,double y){
            double shift=48*T(y);
            return projected<=120+shift?projected-shift:projected>=500?projected:(projected-shift*500/380)/(1-shift/380);
        }
        public Pt At(Pt p){var a=Project(p);return new Pt(a.X*Zoom-camX,a.Y*Zoom-camY);}
        void Pic(int id,double x,double y,double w,double h,double alpha=1,int color=0xffffff,string text=null,int sz=0){
            if(x+w<=0||y+h<=0||x>=640||y>=360)return;
            Commands.Add(new Draw{Image=id,X=x,Y=y,W=w,H=h,Alpha=alpha,Color=color,Text=text,Size=sz});
        }
        void Label(string text,double x,double y,int size=13,int color=Cream,double a=1){
            Pic(-2,x-215,y-size,430,2*size,a,color,text,size);
        }
        void Area(int id,double x,double y,double w,double h) {
            hits.Add(new Hit{Id=id,X=x,Y=y,W=w,H=h});
        }
        void Icon(int id,int pic,double x,double y,double w,double h){
            Pic(pic,x,y,w,h);Area(id,x,y,w,h);
        }
        void Button(int id,string title,double cx,double cy,double w=120,bool emphasize=false){
            Icon(id,emphasize?30:29,cx-w/2,cy-17,w,34);Label(title,cx,cy,13);
        }
        void World(){
            Pt hero=Project(S.Player);
            double scale=ModelScale;
            camX=Clamp(hero.X*Zoom-315,0,900*Zoom-640);
            camY=Clamp(hero.Y*Zoom-212,0,840*Zoom-360);
            Pic(-3,-camX,-camY,900*Zoom,840*Zoom);
            double t=S.Now;
            if(S.Grid)Cells();
            Pt prev=S.Player;
            foreach(Pt end in S.Path) {
                double d=prev.Distance(end);
                for(double n=0;n<d;n+=15){
                    Pt p=At(new Pt(prev.X+(end.X-prev.X)*n/d,prev.Y+(end.Y-prev.Y)*n/d));
                    Pic(27,p.X-5,p.Y-5,10,10);
                }
                prev=end;
            }
            var gate=At(L.Door);
            Pic(33,gate.X-55*scale,gate.Y-22*scale,110*scale,44*scale);
            if(gate.X>=0 && gate.X<=640 && gate.Y>25 && gate.Y<=360){
                double labelX=Clamp(gate.X,42,597),labelY=gate.Y-38*scale;
                if(labelY>222 && labelX>508)labelX=Min(labelX,gate.X-85);
                Label("前往"+L.Destination,labelX,labelY,14,Gold);
                Area(70,labelX-38,labelY-12,76,24);
                Area(70,gate.X-45*scale,gate.Y-28*scale,90*scale,52*scale);
            }
            for(int i=-1;i<L.Residents.Count;i++){
                bool pc=i<0;
                var p=At(pc?S.Player:L.Residents[i].Pos);
                double x=p.X,y=p.Y;
                if(x< -25*scale || y<0 || x>640+25*scale || y>360+89*scale)continue;
                // Skip fully covered bystanders under the status panel and upper toolbar.
                if(!pc && ((x<125 && y<103) || (x>381 && y<40) || (x>570 && y<87)))continue;
                Pic(25,x-31*scale,y-9*scale,62*scale,21*scale);
                if(pc || S.Selected==i)Pic(pc?26:33,x-33*scale,y-12*scale,66*scale,24*scale);
                double swing=pc&&S.Moving?Sin(S.Stride):0;
                double bounce=pc&&S.Moving?Abs(swing)*3:.85*Sin(t*2+i);
                Actors.Add(new Pose{Id=i+1,X=x,Y=y-bounce*scale,Yaw=pc?S.Yaw:(i%2==1?-.32:.3),
                    Swing=swing,Cast=pc?Max(0,Sin(Clamp((1.15-S.Flash)*PI*1.9,0,PI))):0});
            }
            // Single transparent 3D camera layer. The UI and shadows are never depth tested.
            Pic(-4,0,0,640,360);
            foreach(var a in Actors){
                if(a.Id==0)continue;
                int i=a.Id-1;
                double nameY=a.Y-89*scale-13;
                double half=Max(23,31*scale);
                Area(100+i,a.X-half,a.Y-89*scale,2*half,89*scale+8);
                if(a.X<18 || a.X>622 || a.Y>362 || nameY<10)continue;
                double nameX=Clamp(a.X,32,608);
                if((nameY<102 && nameX<164) || (nameY<49 && nameX>352)
                    || (nameY<166 && nameX>551) || (nameY>211 && nameX<154)
                    || (nameY>214 && nameX>485) || nameY>286)continue;
                Label(L.Residents[i].Name,nameX,nameY,14,S.Selected==i?Mint:Cream);
                if(i==L.Host && S.Stage<Phase.Practice){
                    double y=nameY-22+Sin(t*3)*2;
                    Pic(27,nameX-17,y-17,34,34,.65);Label(S.Stage==Phase.Meet?"!":"?",nameX,y,24,Gold);
                }
                Area(100+i,nameX-29,nameY-11,58,22);
                if(i==L.Host && S.Stage<Phase.Practice)Area(100+i,nameX-14,nameY-36,28,27);
            }
            Pt h=At(S.Player);
            if(S.Flash>0){
                double k=1-S.Flash/1.15,r=(30+51*k)*scale,fade=Min(1,4*(1-k));
                Pic(26,h.X-r,h.Y-r*.47,r*2,r*.94,fade);
                for(int i=0;i<9;i++){
                    double a=i*2*PI/9+3*k,x=h.X+Cos(a)*r,y=h.Y+Sin(a)*r*.41-(12+k*42)*scale;
                    Pic(S.ActiveSkill==2?31:27,x-19*scale,y-24*scale,38*scale,48*scale,fade);
                    if(S.ActiveSkill==2)Pic(32,x-7*scale,y-21*scale,14*scale,33*scale,fade);
                }
                Label(S.Skills[S.ActiveSkill],h.X,h.Y-(91+27*k)*scale,17,0xcaffff,fade);
            }
            for(int i=0;i<14;i++){
                double y=(i*87+t*(12+i%5))%380;
                double x=(i*157+t*10+12*Sin(t+i)+650-camX*.5)%665;
                Pic(34,x,y,3+2*Sin(t*2+i),3,.66);
            }
        }
        void Cells(){
            for(int i=0;i<L.Width*L.Height;i++){
                var c=L.Center(i);
                if(!L.Walk(c))continue;
                Pt a=At(new Pt(c.X-10,c.Y-10)),b=At(new Pt(c.X+10,c.Y+10));
                Pic(-1,a.X,a.Y,b.X-a.X-1,b.Y-a.Y-1,.32,L.IsDoor(c)?Gold:0x23ffdf);
            }
        }
        void MapView(double x,double y,double w,double h){
            Pic(-3,x,y,w,h);
            double left=x+w*camX/(900*Zoom), top=y+h*camY/(840*Zoom);
            double width=w*640/(900*Zoom), height=h*360/(840*Zoom);
            double line=w<100?.7:1.2;
            Pic(-1,left,top,width,line,.92,Cream);
            Pic(-1,left,top+height-line,width,line,.92,Cream);
            Pic(-1,left,top,line,height,.92,Cream);
            Pic(-1,left+width-line,top,line,height,.92,Cream);
        }
        void Hud(){
            int hudStart=Commands.Count;
            Icon(1,8,8,6,126,48);
            if(S.Mana<100)Pic(-1,56+72*S.Mana/100,38,72*(1-S.Mana/100),8,.94,0x0a2338);
            Icon(2,9,8,58,117,35);
            Label(directives[(int)S.Stage]+"  ›",75,75,12);
            for(int i=0;i<3;i++)Icon(i+3,i+10,380+i*63,4,57,38);
            Pic(-1,569,6,65,80,1,Gold);Pic(-1,570,7,63,78,1,Dark);
            Label("碧桃山",601,16,12);
            MapView(571,25,61,59);var m=Project(S.Player);Pic(38,567+61*m.X/900,21+59*m.Y/840,8,8);
            Area(6,569,6,65,80);
            Icon(7,13,7,222,121,121);Icon(8,14,582,109,50,50);
            Icon(9,15,569,288,65,65);Icon(10,16,423,300,44,44);
            for(int i=0;i<8;i++){
                int x=xs[i],y=ys[i];
                if(i==2 && S.Stage==Phase.Practice && S.Bar==0)Pic(27,x-12,y-12,68,68,.8+.2*Sin(S.Now*6));
                Icon(20+i,S.Bar==0?i:17+i,x,y,44,44);
                if(S.Bar==0 && S.Cooldown[i]>0){
                    Pic(37,x+4,y+4,36,36);Label(Ceiling(S.Cooldown[i]).ToString(),x+22,y+22,17);
                }
            }
            Pic(-1,178,348,284,3,.87,Dark);Pic(-1,178,348,S.Exp>0?284:6,3,1,0x67ed99);
            // The camera stops at the map boundary. Keep the hero visible below action keys.
            var hero=At(S.Player);
            if(hero.Y>209 || hero.X<156){
                for(int n=hudStart;n<Commands.Count;n++){
                    var item=Commands[n];
                    if(item.Image<0 || item.Image==9)continue;
                    if(hero.X+17*ModelScale<item.X || hero.X-17*ModelScale>item.X+item.W ||
                       hero.Y+4<item.Y || hero.Y-83*ModelScale>item.Y+item.H)continue;
                    item.Alpha*=.42;
                    Commands[n]=item;
                }
            }
            if(S.Timer>0 && S.Window==Panel.None){Pic(36,166,254,308,32);Label(S.Notice,320,270,13,Gold);}
        }
        void Modal(){
            hits.Clear();Pic(-1,0,0,640,360,.50,0x031522);
            Pic(28,100,35,440,290);
            Button(40,"关闭",490,63,70);
            var q=L.Quest;
            string title="";
            switch(S.Window){
                case Panel.Map:
                    title="碧桃山";
                    MapView(119,88,237,221);
                    for(int i=0;i<L.Residents.Count;i++){
                        Pt a=Project(L.Residents[i].Pos);
                        Pic(39,114+a.X*237/900,83+a.Y*221/840,10,10);
                        Button(100+i,L.Residents[i].Name,405+(i%2)*82,109+(i/2)*41,77,i==L.Host);
                    }
                    Pt b=Project(S.Player);Pic(38,112+b.X*237/900,81+b.Y*221/840,14,14);
                    Pic(33,119+L.Door.X*237/900-11,88+L.Door.Y*221/840-8,22,16);
                    Area(71,119,88,237,221);
                    Button(70,"东南山口",405,232,77);Button(72,S.Grid?"隐藏格子":"通行格",487,232,77,S.Grid);
                    Label("视距",445,261,12,Gold);
                    for(int j=0;j<ZoomNames.Length;j++)
                        Button(74+j,ZoomNames[j],391+j*54,291,50,Lens==j);
                    break;
                case Panel.Talk:
                    title=L.Residents[S.Selected].Name;
                    bool host=S.Selected==L.Host;
                    Label(host?q[1]:"山中问候",320,112,17,Mint);
                    Label(host?(S.Stage==Phase.Meet?q[2]:q[3]):"沿着山路向东，绕过莲池，再过木桥便是山口。",320,161,14);
                    if(host && S.Stage<Phase.Practice)Label("经验 "+q[4]+"    铜钱 "+q[5]+"    "+q[6]+" ×"+q[7],320,212,14,Gold);
                    Button(9,!host||S.Stage>=Phase.Practice?"告辞":S.Stage==Phase.Meet?"接取任务":"交付并领取",320,273,165,true);
                    break;
                case Panel.Menu:
                    title="江湖百事";
                    for(int i=0;i<8;i++){
                        int x=170+i%4*100,y=130+i/4*104;
                        Icon(50+i,17+i,x-29,y-29,58,58);Label(L.Menus[i][1],x,y+43,14);
                        Area(50+i,x-40,y-36,80,101);
                    }
                    break;
                case Panel.List:
                    var items=L.Menus[S.Group];title=items[1];
                    for(int i=2;i<items.Length;i++)Button(80+i,items[i],230+(i%2)*180,116+(i-2)/2*48,166);
                    Button(5,"返回",150,63,70);
                    break;
                case Panel.Player:
                    title="人物属性";Pic(17,144,104,103,103);
                    Label("少侠    /    等级 1",377,117,17,Gold);
                    Label("气血 100    内力 "+(int)S.Mana,377,154);
                    Label("经验 "+S.Exp+"    铜钱 "+S.Money,377,186);
                    Label(q[6]+" × "+S.Medicine+"    ·    离线体验角色",320,232,14,Mint);
                    Button(61,"操作说明",320,278,148);
                    break;
                case Panel.Quest:
                    title="任务明细"; Label(q[1],320,121,17,Mint);
                    Label("当前目标    "+directives[(int)S.Stage],320,171,15);
                    Label("接取与交付后可体验本地施法和山口引导",320,213,13,Gold);
                    Button(62,"继续指引",320,268,150,true);break;
                case Panel.Help:
                    title="操作说明";
                    Label("点地面或用方向盘移动，点人物自动走近并交谈。",320,113);
                    Label("左上任务条可引路，右上地图可查看通行区。",320,150);
                    Label("数字 1 至 8 施法，翻页键切换功能快捷栏。",320,187);
                    Label("在地图里切换视距，也可用滚轮或加减键。",320,224);
                    Button(73,"重新试炼",320,274,137);break;
                case Panel.Detail:
                    title=S.Detail;
                    if(title=="药品")Label(q[6]+"   × "+S.Medicine,320,169,17);
                    else if(title=="武功技能"){
                        for(int i=0;i<8;i++)Label((i+1)+"  "+S.Skills[i],228+184*(i%2),111+i/2*38,14);
                        Label("玄冰诀   /   内力 14    冷却 4 秒",320,270,14,Mint);
                    }else{
                        Label("离线原型保留了这个入口",320,150,16);
                        Label("此功能尚未连接游戏服务端",320,191,14,Mint);
                    }
                    Button(5,"功能",150,63,70);
                    break;
                case Panel.End:
                    title="试炼完成";
                    Label("碧桃山   ·   东南山口",320,112,18,Mint);
                    Label("你已拜访碧桃、施展玄冰诀，抵达通往鹤渡镇的山口。",320,159);
                    Label("经验 +"+S.Exp+"    铜钱 +"+S.Money+"    "+q[6]+" ×"+S.Medicine,320,198,14,Gold);
                    Label("本次试玩到此为止，关闭后仍可自由探索。",320,231);
                    Button(9,"再走一次",320,279,154,true);
                    break;
            }
            Label(title,320,64,18,Gold);
            Pic(-1,121,86,398,1,.6,Gold);
        }
        public void Render(){
            Commands.Clear();Actors.Clear();hits.Clear();World();Hud();
            if(S.Window!=Panel.None)Modal();
        }
        public void Key(int key){
            if(key==0)S.Open(Panel.None);
            else if(key==9)S.Advance();
            else if(S.Window==Panel.None && key>=1 && key<=8)Act(19+key,0,0);
            Render();
        }
        public void Tap(double x,double y) {
            if(x<0||x>=640||y<0||y>=360)return;
            for(int i=hits.Count-1;i>=0;i--){
                Hit a=hits[i];
                if(x>=a.X && y>=a.Y && x<a.X+a.W && y<a.Y+a.H){ Act(a.Id,x,y);Render();return; }
            }
            if(S.Window==Panel.None)S.WalkTo(Unproject(new Pt((x+camX)/Zoom,(y+camY)/Zoom)));
            Render();
        }
        void Act(int id,double x,double y){
            if(id>=100)S.Visit(id-100);
            else if(id>=82)Detail(L.Menus[S.Group][id-80]);
            else if(id>=50 && id<=58){S.Group=id-50;S.Open(Panel.List);}
            else if(id>=20 && id<28){
                if(S.Bar==0)S.Cast(id-20);else Act(id+30,x,y);
            }else switch(id) {
                case 1:S.Open(Panel.Player);break;
                case 2:S.Guide();break;
                case 3:Detail("聊天查看");break;
                case 4:Act(58,x,y);break;
                case 5:S.Open(Panel.Menu);break;
                case 6:S.Open(Panel.Map);break;
                case 8:S.Select();break;
                case 9:S.Advance();break;
                case 10:S.Bar=1-S.Bar;S.Toast(S.Bar==0?"武功快捷栏":"功能快捷栏");break;
                case 40:S.Open(Panel.None);break;
                case 61:S.Open(Panel.Help);break;
                case 62:S.Guide();break;
                case 70:S.Open(Panel.None);S.Selected=-1;S.WalkTo(L.Door);break;
                case 71:S.Open(Panel.None);S.WalkTo(Unproject(new Pt((x-119)*900/237,(y-88)*840/221)));break;
                case 72:S.Grid=!S.Grid;S.Open(Panel.None);break;
                case 73:S.Restart();break;
                case 74:case 75:case 76:
                    S.Open(Panel.None);
                    Lens=id-74;
                    break;
            }
        }
        void Detail(string title){
            S.Detail=title;
            S.Open(title=="人物属性"?Panel.Player:title=="当前地图"?Panel.Map:title=="任务明细"?Panel.Quest:
                title=="常规设定"||title=="设置按键"?Panel.Help:Panel.Detail);
        }
    }
}
