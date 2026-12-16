using System;
using System.Collections.Generic;
using static System.Math;

namespace Jianghu {
    // Interleaved xyz, normal, albedo and rigid joint. Positive z faces the viewer.
    // 0 torso, 1/2 sleeves, 3/4 legs, 5 hair. Geometry is generated once per model.
    public sealed class Figure {
        public const int Stride=10;
        public readonly List<float> Vertices=new List<float>();
        public readonly List<int> Indices=new List<int>();
        void Ball(int rgb,double x,double y,double z,double w,double h,double d,
                  double roll=0,int bone=0,double taper=0,int rings=8) {
            int start=Vertices.Count/Stride, n=rings*2;
            double c=Cos(roll),s=Sin(roll);
            for(int j=0;j<=rings;j++){
                double t=PI*(j/(double)rings-.5),v=Sin(t),f=Cos(t),k=1-taper*v;
                for(int i=0;i<=n;i++){
                    double a=i*PI*2/n,u=f*Cos(a),q=f*Sin(a);
                    double px=w*u*k,py=h*v;
                    double nx=u/w,ny=(v*k+taper*f*f)/h,nz=q/d;
                    double inv=1/Sqrt(nx*nx+ny*ny+nz*nz);
                    Vertices.Add((float)(x+px*c-py*s)); Vertices.Add((float)(y+px*s+py*c)); Vertices.Add((float)(z+q*k*d));
                    Vertices.Add((float)((nx*c-ny*s)*inv));Vertices.Add((float)((nx*s+ny*c)*inv));Vertices.Add((float)(nz*inv));
                    Vertices.Add((rgb>>16)/255f);Vertices.Add(((rgb>>8)&255)/255f);Vertices.Add((rgb&255)/255f);Vertices.Add(bone);
                    int b=start+j*(n+1)+i;
                    if(i<n && j<rings)Indices.AddRange(new[]{b,b+n+1,b+1,b+1,b+n+1,b+n+2});
                }
            }
        }
        public Figure(int id) {
            bool host=id==6, girl=host||id==2||id==3||id==5;
            int hair=new[]{0x492131,0x2c2030,0x112762,0x301c3d,0x4e2216,0x9c92aa,0x291c38}[id];
            int coat=new[]{0xb85326,0x1e626a,0x4d91d6,0xc64663,0x765096,0x327d53,0x8843bd}[id];
            int gold=0xffbd42, skin=0xffc49b, linen=girl?0xffe7ff:0xffedc9;
            int sash=girl?0x34c3c8:0x502638,boot=girl?0x492860:0x362436;
            if(girl) {
                Ball(hair,0,42,-11,15,23,9,0,5);
                Ball(coat,0,23,0,13,16,10,0,0,.52);
                Ball(0xffc4ef,0,13,0,14.4,2,10.8);
                Ball(coat,0,14,0,14.4,2.6,10.8);
            }
            for(int s=-1;s<=1;s+=2) {
                int arm=s<0?1:2, leg=arm+2;
                Ball(linen,6*s,18,0,5.8,10,5.9,-s*.09,leg);
                Ball(boot,6.7*s,8,0,4.5,7,5,0,leg);
                Ball(boot,6.7*s,3.5,2,5.1,3.8,7.6,0,leg);
                Ball(gold,6.7*s,11,0,4.65,1.4,5.2,0,leg);
                Ball(coat,s*7,23,0,6.3,10,7,s*.46,0,.3);
                Ball(linen,s*14,33,0,5.4,10,5.7,s*.33,arm,.28);
                Ball(girl?0xb174df:boot,s*16,27,1,5.5,4.6,6,s*.28,arm);
                Ball(gold,s*16,25,1.5,5.5,1.9,5.7,s*.28,arm);
                Ball(skin,s*16.5,22,2.6,3.7,4.4,4,0,arm);
                Ball(coat,s*11,40,0,6.3,5,6.4,-s*.4,arm);
            }
            Ball(coat,0,34,0,11.6,13,8);
            Ball(linen,-2,39,6,2.8,9,2,.6);Ball(linen,2,38,6.5,2.8,10,2,-.66);
            Ball(coat,0,30,2,10,5,7);
            Ball(sash,0,28,0,12.9,4,10);
            Ball(gold,0,28,10,3.4,3.5,1.8);
            for(int s=-1;s<=1;s+=2)Ball(girl?sash:gold,s*3,20,9.9,2,9,1,s*.24,0,.15);
            // Hair silhouette, ears and cheek volume.
            Ball(hair,0,62,-2,20.3,19.4,17.9,0,0,-.09,12);
            Ball(skin,0,57,2,17.5,15.5,15,0,0,-.14,14);
            for(int s=-1;s<=1;s+=2){
                Ball(skin,s*16,55,1,3,4,3);
                if(girl)Ball(gold,s*17,51,3,1,3,1);
                Ball(hair,16.3*s,61,8,3.8,11,4.5,-s*.08,0,-.32);
                Ball(hair,10*s,71,11,6,12,5,s*.81,0,-.22);
                Ball(girl?0x54365c:0x843f25,10*s,73,14.5,1.8,7,1.4,s*.89);
                Ball(0x391b28,7*s,61.6,16,4.6,.94,1,s*.25);
                Ball(0x321933,7*s,56.5,15.8,3.4,4.8,1.7);
                Ball(girl?0x9653c1:0xa3502b,7*s,55.3,17,2.35,3,.83);
                Ball(0x221535,7*s,57.1,17.3,1.95,2.7,.9);
                Ball(0xffffff,7*s-.7,58.9,18,1.02,1.12,.73);
                Ball(0xff927a,10*s,51.8,13.5,2.4,1.0,.95);
                if(!girl)for(int i=0;i<3;i++)
                    Ball(i==1?0x70301f:hair,s*(18-i*4),65+i*5,-4,6,12,7,-s*(1.28-i*.28),5,.72);
            }
            Ball(0xa6343c,0,49,15,2.2,.65,.64);
            if(host){
                Ball(0xbb267c,0,48,10,15,7.1,7.6,0,0,-.29);
                Ball(0xf573af,0,52.6,11,13,1.15,6.9);
            }
            if(girl){
                Ball(hair,0,81,-2,9,8,8);
                Ball(coat,0,77,0,10.6,2.4,10);
                Ball(gold,0,77,0,19,.88,1,.12);
                for(int i=0;i<5;i++){
                    double a=i*PI*.4;
                    Ball(0xff81b3,14+3.5*Cos(a),71+3.5*Sin(a),13,2.7,2.7,2);
                }
                Ball(gold,14,71,15,2.4,2.4,2);
            }else{
                Ball(0x713420,-4,76,0,7,12,8,.55,5,.66);
                Ball(0x2e2236,2,70,15,3.9,8.9,3,-.44,0,-.65);
            }
        }
    }
}
