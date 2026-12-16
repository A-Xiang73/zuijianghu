Shader "Jianghu/PeachToon" {
 Properties { _Yaw ("Direction",Float)=0 _Swing ("Step",Float)=0 _Gesture ("Cast",Float)=0 }
 SubShader {
  Tags { "RenderType"="Opaque" "Queue"="Geometry" }
  Pass {
   Cull Off ZWrite On ZTest LEqual
   CGPROGRAM
   #pragma vertex vert
   #pragma fragment frag
   #include "UnityCG.cginc"
   float _Yaw, _Swing, _Gesture;
   struct appdata { float4 pos:POSITION; float3 normal:NORMAL; float4 color:COLOR; float2 joint:TEXCOORD0; };
   struct outputData { float4 pos:SV_POSITION; float3 normal:TEXCOORD0; float3 albedo:COLOR; };
   float2 rotatePair(float2 v,float angle) {
      float c=cos(angle),s=sin(angle);
      return float2(v.x*c-v.y*s,v.x*s+v.y*c);
   }
   outputData vert(appdata v){
      float3 p=v.pos.xyz,n=v.normal;
      float joint=v.joint.x;
      if(joint>0.5 && joint<4.5){
        bool arm=joint<2.5;
        float pivot=arm?40:20;
        float side=(fmod(joint,2.0)>0.5)?1:-1;
        float angle=_Swing*side*(arm?0.58:-0.73)-(arm?_Gesture*1.65:0.0);
        p.y-=pivot; p.yz=rotatePair(p.yz,angle); p.y+=pivot;
        n.yz=rotatePair(n.yz,angle);
      }
      p.xz=rotatePair(p.xz,-_Yaw);n.xz=rotatePair(n.xz,-_Yaw);
      outputData o;
      o.pos=UnityObjectToClipPos(float4(p.x,p.y,-p.z,1));
      o.normal=n; o.albedo=v.color.rgb;
      return o;
   }
   fixed4 frag(outputData i):SV_Target {
      float3 n=normalize(i.normal);
      float light=dot(n,float3(-.42,.67,.61));
      float gain=.72+.38*smoothstep(-.21,.12,light)+.13*max(0.0,light);
      float rim=pow(saturate(1.0-abs(n.z)),3.0);
      return fixed4(i.albedo*gain+float3(.18,.14,.10)*rim+.07*pow(max(0.0,light),14.0),1);
   }
   ENDCG
  }
 }
}
