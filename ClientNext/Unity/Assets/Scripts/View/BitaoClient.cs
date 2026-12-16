using UnityEngine;
using UnityEngine.UI;
using System.Collections.Generic;

namespace Jianghu.UnityView {
    // Entry point is the one root component in Assets/Scenes/Bitao.unity.
    public sealed class BitaoClient:MonoBehaviour {
        Texture2D mountain,atlas;
        RenderTexture terrain;
        Material reconstruction;
        // Spend the extra sampling work only on map load, never on the HUD.
        Texture WorldTexture(){
            if(reconstruction==null)return mountain;
            if(terrain!=null && terrain.IsCreated())return terrain;
            if(terrain==null){
                terrain=new RenderTexture(mountain.width*2,mountain.height*2,0,RenderTextureFormat.ARGB32);
                terrain.name="Bitao terrain";
                terrain.filterMode=FilterMode.Bilinear;
                terrain.wrapMode=TextureWrapMode.Clamp;
            }
            if(!terrain.Create()){Destroy(reconstruction);reconstruction=null;return mountain;}
            var previous=RenderTexture.active;
            Graphics.Blit(mountain,terrain,reconstruction);
            RenderTexture.active=previous;
            return terrain;
        }
        Font face;
        ScreenModel ui;
        FigureStage stage;
        RectTransform root;
        Canvas canvas;
        float scale,left,top;
        int stick=-1;
        Vector2 axis;
        static readonly Vector2 TopLeft=new Vector2(0,1);
        readonly List<RawImage> images=new List<RawImage>();
        readonly List<Text> texts=new List<Text>();
        int usedImages,usedTexts;
        void Awake(){
            Application.targetFrameRate=60;
            Screen.orientation=ScreenOrientation.LandscapeLeft;
            mountain=Resources.Load<Texture2D>("Mountain");atlas=Resources.Load<Texture2D>("Hud");
            face=Resources.Load<Font>("JianghuUI");
            ui=new ScreenModel(new Level(Resources.Load<TextAsset>("Bitao").text));
            var shader=Resources.Load<Shader>("TerrainDetail");
            if(shader!=null && shader.isSupported &&
               SystemInfo.maxTextureSize>=Mathf.Max(mountain.width,mountain.height)*2 &&
               (SystemInfo.systemMemorySize==0 || SystemInfo.systemMemorySize>=3000))
                reconstruction=new Material(shader);
            stage=new FigureStage(transform);
            var clear=new GameObject("Screen clear").AddComponent<Camera>();
            clear.transform.SetParent(transform,false);clear.cullingMask=0;
            clear.clearFlags=CameraClearFlags.SolidColor;clear.backgroundColor=Color.black;
            canvas=new GameObject("HUD",typeof(RectTransform),typeof(Canvas)).GetComponent<Canvas>();
            canvas.renderMode=RenderMode.ScreenSpaceOverlay;
            var bg=new GameObject("Letterbox",typeof(RectTransform),typeof(RawImage)).GetComponent<RawImage>();
            bg.transform.SetParent(canvas.transform,false); bg.color=new Color(.03f,.1f,.13f);
            bg.rectTransform.anchorMin=Vector2.zero;bg.rectTransform.anchorMax=Vector2.one;
            bg.rectTransform.offsetMin=bg.rectTransform.offsetMax=Vector2.zero;
            root=new GameObject("640x360 safe area",typeof(RectTransform),typeof(RectMask2D)).GetComponent<RectTransform>();
            root.SetParent(canvas.transform,false);root.anchorMin=root.anchorMax=Vector2.zero;root.pivot=TopLeft;
            root.sizeDelta=new Vector2(1280,720);
        }
        void Resize(){
            Rect r=Screen.safeArea;
            if(r.width<1 || r.height<1)r=new Rect(0,0,Screen.width,Screen.height);
            scale=Mathf.Min(r.width/640,r.height/360);
            stage.Resize(scale);
            left=r.center.x-320*scale;top=r.center.y+180*scale;
            root.localScale=Vector3.one*(scale*.5f);root.anchoredPosition=new Vector2(left,top);
        }
        void Pointer(int id,Vector2 xy,bool start,bool end){
            var q=new Vector2((xy.x-left)/scale,(top-xy.y)/scale);
            if(end){if(stick==id){stick=-1;axis=Vector2.zero;}return;}
            if(start){
                if(ui.S.Window==Panel.None && new Rect(7,222,121,121).Contains(q))stick=id;
                else ui.Tap(q.x,q.y);
            }
            if(stick==id){
                axis=q-new Vector2(67.5f,282.5f);
                if(axis.sqrMagnitude<100)axis=Vector2.zero;
            }
        }
        void OnApplicationFocus(bool active){if(!active){stick=-1;axis=Vector2.zero;}}
        void Controls(){
            if(Input.touchCount>0){
                for(int i=0;i<Input.touchCount;i++){
                    Touch t=Input.GetTouch(i);
                    Pointer(t.fingerId,t.position,t.phase==TouchPhase.Began,t.phase==TouchPhase.Canceled||t.phase==TouchPhase.Ended);
                }
            }else if(!Input.touchSupported || Application.isEditor || !Application.isMobilePlatform){
                if(Input.GetMouseButton(0)||Input.GetMouseButtonUp(0))
                    Pointer(-2,Input.mousePosition,Input.GetMouseButtonDown(0),Input.GetMouseButtonUp(0));
            }
            if(Input.GetKeyDown(KeyCode.Escape))ui.Key(0);
            float wheel=Input.mouseScrollDelta.y;
            if(wheel>.01f || Input.GetKeyDown(KeyCode.Equals) || Input.GetKeyDown(KeyCode.KeypadPlus))ui.ShiftLens(-1);
            if(wheel<-.01f || Input.GetKeyDown(KeyCode.Minus) || Input.GetKeyDown(KeyCode.KeypadMinus))ui.ShiftLens(1);
            if(Input.GetKeyDown(KeyCode.Return))ui.Key(9);
            for(int i=1;i<=8;i++)if(Input.GetKeyDown((KeyCode)((int)KeyCode.Alpha0+i)))ui.Key(i);
            Vector2 v=axis;
            if(stick==-1){
                if(Input.GetKey(KeyCode.W)||Input.GetKey(KeyCode.UpArrow))v.y--;
                if(Input.GetKey(KeyCode.S)||Input.GetKey(KeyCode.DownArrow))v.y++;
                if(Input.GetKey(KeyCode.A)||Input.GetKey(KeyCode.LeftArrow))v.x--;
                if(Input.GetKey(KeyCode.D)||Input.GetKey(KeyCode.RightArrow))v.x++;
            }
            ui.S.Tick(Time.unscaledDeltaTime,v.x,v.y);
        }
        T Slot<T>(List<T> pool,int index) where T:Graphic {
            if(index>=pool.Count){
                var obj=new GameObject(typeof(T).Name,typeof(RectTransform),typeof(CanvasRenderer));
                obj.transform.SetParent(root,false);
                var a=obj.AddComponent<T>();a.raycastTarget=false;pool.Add(a);
                a.rectTransform.anchorMin=a.rectTransform.anchorMax=a.rectTransform.pivot=TopLeft;
                if(a is Text t){
                    t.font=face;t.alignment=TextAnchor.MiddleCenter;
                    t.verticalOverflow=VerticalWrapMode.Overflow;t.horizontalOverflow=HorizontalWrapMode.Overflow;
                    var edge=obj.AddComponent<Outline>();edge.effectColor=new Color(.05f,.09f,.12f,.96f);
                    edge.effectDistance=new Vector2(1.7f,-1.7f);
                }
            }
            var el=pool[index];if(!el.gameObject.activeSelf)el.gameObject.SetActive(true);
            return el;
        }
        void Paint(){
            usedImages=usedTexts=0;
            int order=0;
            foreach(Draw c in ui.Commands){
                Graphic g;
                if(c.Image==-2){
                    var label=Slot(texts,usedTexts++);label.text=c.Text;label.fontSize=c.Size*2;g=label;
                }else{
                    var img=Slot(images,usedImages++);g=img;
                    img.texture=c.Image==-4?(Texture)stage.Target:c.Image==-3?(c.W>640?WorldTexture():mountain):c.Image>=0?atlas:Texture2D.whiteTexture;
                    img.uvRect=c.Image<0?new Rect(0,0,1,1):new Rect(
                        (c.Image%8*256+8)/2048f,1-(c.Image/8*256+248)/1280f,240/2048f,240/1280f);
                }
                int rgb=c.Color;
                g.color=new Color32((byte)(rgb>>16),(byte)(rgb>>8),(byte)rgb,(byte)(255*c.Alpha));
                var t=g.rectTransform;
                if(t.GetSiblingIndex()!=order)t.SetSiblingIndex(order);
                order++;
                t.anchoredPosition=new Vector2(2*(float)c.X,-2*(float)c.Y);
                t.sizeDelta=new Vector2(2*(float)c.W,2*(float)c.H);
            }
            for(int i=usedImages;i<images.Count;i++)if(images[i].gameObject.activeSelf)images[i].gameObject.SetActive(false);
            for(int i=usedTexts;i<texts.Count;i++)if(texts[i].gameObject.activeSelf)texts[i].gameObject.SetActive(false);
        }
        void Update(){Resize();Controls();ui.Render();stage.Sync(ui.Actors,(float)ui.ModelScale);Paint();}
        void OnDestroy(){
            stage?.Release();
            if(canvas!=null)Destroy(canvas.gameObject);
            if(terrain!=null){terrain.Release();Destroy(terrain);}
            if(reconstruction!=null)Destroy(reconstruction);
        }
    }
}
