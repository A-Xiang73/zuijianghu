using System;
using System.Runtime.Versioning;
using System.Runtime.InteropServices.JavaScript;
using Jianghu;

[SupportedOSPlatform("browser")]
public static partial class Bridge {
    static ScreenModel ui;
    static readonly Figure[] figures=new Figure[7];
    public static void Main(){}
    [JSExport] public static void Start(string config){ui=new ScreenModel(new Level(config));}
    [JSExport] public static double[] Vertices(int i){
        var fig=figures[i]=new Figure(i);
        return Array.ConvertAll(fig.Vertices.ToArray(),f=>(double)f);
    }
    [JSExport] public static int[] Indices(int i)=>figures[i].Indices.ToArray();
    [JSExport] public static int GetLens()=>ui.Lens;
    [JSExport] public static void SetLens(int value)=>ui.SetLens(value);
    [JSExport] public static void ShiftLens(int delta)=>ui.ShiftLens(delta);
    [JSExport] public static double ModelScale()=>ui.ModelScale;
    [JSExport] public static void Tap(double x,double y)=>ui.Tap(x,y);
    [JSExport] public static void Key(int key)=>ui.Key(key);
    [JSExport] public static double[] Frame(double dt,double x,double y){
        ui.S.Tick(dt,x,y);ui.Render();
        double[] a=new double[ui.Commands.Count*8];int j=0;
        foreach(var c in ui.Commands){
            a[j++]=c.Image;a[j++]=c.X;a[j++]=c.Y;a[j++]=c.W;a[j++]=c.H;
            a[j++]=c.Alpha;a[j++]=c.Color;a[j++]=c.Size;
        }
        return a;
    }
    [JSExport] public static string[] Text(){
        return ui.Commands.FindAll(c=>c.Image==-2).ConvertAll(c=>c.Text).ToArray();
    }
    [JSExport] public static double[] Actors(){
        var a=new double[ui.Actors.Count*6];int j=0;
        foreach(var c in ui.Actors){
            a[j++]=c.Id;a[j++]=c.X;a[j++]=c.Y;a[j++]=c.Yaw;a[j++]=c.Swing;a[j++]=c.Cast;
        }
        return a;
    }
    [JSExport] public static string Status(){
        var s=ui.S;
        return string.Join("|",s.Stage,s.Window,(int)s.Player.X,(int)s.Player.Y,s.Exp,s.Money,s.Medicine,(int)s.Mana,s.Path.Count,s.Grid,s.Bar,s.Selected);
    }
}
