using System.Collections.Generic;
using UnityEngine;

namespace Jianghu.UnityView {
    public sealed class FigureStage {
        const int Layer=28;
        readonly MeshRenderer[] models=new MeshRenderer[7];
        readonly Mesh[] meshes=new Mesh[7];
        readonly Material[] materials=new Material[7];
        readonly Shader shader;
        readonly Transform parent;
        public RenderTexture Target { get; private set; }
        readonly Camera camera;
        public void Resize(float scale) {
            int blocks=Mathf.Clamp(Mathf.RoundToInt(scale*40),40,160);
            if(Target!=null && Target.width==blocks*16)return;
            if(Target!=null){camera.targetTexture=null;Target.Release();Object.Destroy(Target);}
            Target=new RenderTexture(blocks*16,blocks*9,24,RenderTextureFormat.ARGB32);
            Target.name="Bitao actors";Target.Create();
            camera.targetTexture=Target;camera.aspect=16f/9;
        }
        public FigureStage(Transform parent) {
            this.parent=parent;
            shader=Resources.Load<Shader>("PeachToon");
            camera=new GameObject("Orthographic characters").AddComponent<Camera>();
            camera.transform.SetParent(parent,false);
            camera.transform.localPosition=new Vector3(320,180,-650);
            camera.orthographic=true;camera.orthographicSize=180;
            camera.nearClipPlane=.1f;camera.farClipPlane=1400;
            camera.cullingMask=1<<Layer;camera.backgroundColor=Color.clear;
            camera.clearFlags=CameraClearFlags.SolidColor;camera.allowHDR=false;
        }
        void Build(int id) {
            var obj=new GameObject("Actor "+id,typeof(MeshFilter),typeof(MeshRenderer));
            obj.transform.SetParent(parent,false);obj.layer=Layer;
            var fig=new Figure(id);
            var data=fig.Vertices;int count=data.Count/Figure.Stride;
            var p=new Vector3[count];var n=new Vector3[count];
            var c=new Color[count];var uv=new Vector2[count];
            for(int i=0;i<count;i++){
                int k=i*Figure.Stride;
                p[i]=new Vector3(data[k],data[k+1],data[k+2]);
                n[i]=new Vector3(data[k+3],data[k+4],data[k+5]);
                c[i]=new Color(data[k+6],data[k+7],data[k+8],1);
                uv[i]=new Vector2(data[k+9],0);
            }
            var mesh=meshes[id]=new Mesh();
            mesh.vertices=p;mesh.normals=n;mesh.colors=c;mesh.uv=uv;
            mesh.triangles=fig.Indices.ToArray();
            mesh.bounds=new Bounds(new Vector3(0,45,0),new Vector3(150,150,150));
            obj.GetComponent<MeshFilter>().sharedMesh=mesh;
            models[id]=obj.GetComponent<MeshRenderer>();
            models[id].sharedMaterial=materials[id]=new Material(shader);
        }
        public void Sync(List<Pose> poses,float scale) {
            foreach(var m in models)if(m!=null)m.enabled=false;
            foreach(var a in poses) {
                int i=a.Id;
                if(models[i]==null)Build(i);
                var renderer=models[i];renderer.enabled=true;
                renderer.transform.localScale=Vector3.one*scale;
                renderer.transform.localPosition=new Vector3((float)a.X,360-(float)a.Y,-.75f*(float)a.Y);
                materials[i].SetFloat("_Yaw",(float)a.Yaw);
                materials[i].SetFloat("_Swing",(float)a.Swing);
                materials[i].SetFloat("_Gesture",(float)a.Cast);
            }
        }
        public void Release() {
            if(camera!=null)camera.targetTexture=null;
            if(Target!=null){Target.Release();Object.Destroy(Target);}
            foreach(var mesh in meshes)if(mesh!=null)Object.Destroy(mesh);
            foreach(var mat in materials)if(mat!=null)Object.Destroy(mat);
        }
    }
}
