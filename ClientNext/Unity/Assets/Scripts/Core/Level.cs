using System;
using System.Collections.Generic;

namespace Jianghu {
    public readonly struct Pt {
        public readonly double X,Y;
        public Pt(double x,double y) { X=x;Y=y; }
        public double Distance(Pt b) { double x=b.X-X,y=b.Y-Y; return Math.Sqrt(x*x+y*y); }
    }

    public sealed class Resident {
        public Pt Pos;
        public string Name;
        public int ObjectId, SpriteId;
    }

    public sealed class Level {
        public readonly int Width,Height,Size;
        public readonly Pt Spawn,Door;
        public readonly List<Resident> Residents=new List<Resident>();
        public readonly List<string[]> Menus=new List<string[]>();
        public readonly string[] Quest;
        public readonly int Host;
        public readonly string Destination;
        readonly bool[] floor;
        readonly HashSet<int> exit=new HashSet<int>();
        public Level(string data) {
            var lines=data.Replace("\r","").Trim().Split('\n');
            var a=Array.ConvertAll(lines[0].Split('|'),int.Parse);
            Width=a[1]; Height=a[2]; Size=a[3]; Spawn=new Pt(a[4],a[5]);
            floor=new bool[Width*Height];
            for (int i=0;i<floor.Length;i++) floor[i]=lines[1+i/Width][i%Width]=='0';
            for (int i=Height+1;i<lines.Length;i++) {
                var t=lines[i].Split('|');
                switch(t[0]) {
                    case "n":
                        Residents.Add(new Resident {Pos=new Pt(int.Parse(t[1]),int.Parse(t[2])),
                            Name=t[3],ObjectId=int.Parse(t[4]),SpriteId=int.Parse(t[5])});
                        break;
                    case "p":
                        Destination=t[1]; Door=new Pt(int.Parse(t[3]),int.Parse(t[4]));
                        for(int k=5;k<t.Length;k++)exit.Add(int.Parse(t[k]));
                        break;
                    case "q": Quest=t;break;
                    case "m": Menus.Add(t);break;
                }
            }
            Host=Residents.FindIndex(n=>n.ObjectId==1031);
            if(Host<0 || !Walk(Spawn) || !IsDoor(Door) || Menus.Count!=9 || Quest==null)
                throw new FormatException("Invalid 1001 export");
        }
        public int Cell(Pt p) => p.X>=0 && p.Y>=0 && p.X<Width*Size && p.Y<Height*Size
            ? (int)p.Y/Size*Width+(int)p.X/Size : -1;
        public bool Walk(Pt p) { int c=Cell(p); return c>=0 && floor[c]; }
        public bool IsDoor(Pt p)=>exit.Contains(Cell(p));
        public Pt Center(int i)=>new Pt((i%Width+.5)*Size,(i/Width+.5)*Size);
        // Adjacent cells only. Diagonals require both orthogonal neighbours.
        public bool StepOk(Pt a,Pt b) {
            if(!Walk(a)||!Walk(b))return false;
            int i=Cell(a),j=Cell(b);
            return Math.Abs(i%Width-j%Width)<=1 && Math.Abs(i/Width-j/Width)<=1
                && Walk(new Pt(a.X,b.Y)) && Walk(new Pt(b.X,a.Y));
        }
        public List<Pt> Route(Pt from,Pt to) {
            if(!Walk(from)||!Walk(to))return null;
            int src=Cell(from),dst=Cell(to);
            int[] parent=new int[floor.Length];
            var open=new Queue<int>();
            open.Enqueue(src); parent[src]=src+1;
            while(open.Count>0 && parent[dst]==0) {
                int i=open.Dequeue();
                Pt a=Center(i);
                for(int dx=-1;dx<=1;dx++)for(int dy=-1;dy<=1;dy++) {
                    Pt b=new Pt(a.X+dx*Size,a.Y+dy*Size); int j=Cell(b);
                    if(j<0 || parent[j]!=0 || !StepOk(a,b))continue;
                    open.Enqueue(j); parent[j]=i+1;
                }
            }
            if(parent[dst]==0)return null;
            var path=new List<Pt>{to};
            if(src!=dst)for(int i=dst;i!=src;i=parent[i]-1) {
                if(Center(i).Distance(path[path.Count-1])>.001)path.Add(Center(i));
            }
            path.Reverse();
            // Coalesce only collinear segments along the same direction.
            for(int i=path.Count-2;i>0;i--) {
                Pt a=path[i-1],b=path[i],c=path[i+1];
                if(Math.Abs(a.Distance(b)+b.Distance(c)-a.Distance(c))<1e-8)path.RemoveAt(i);
            }
            return path;
        }
    }
}
