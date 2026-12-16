Shader "Jianghu/TerrainDetail" {
    Properties { _MainTex ("Landscape", 2D) = "white" {} }
    SubShader {
        Pass {
            ZTest Always ZWrite Off Cull Off
            CGPROGRAM
            #pragma target 3.0
            #pragma vertex vert_img
            #pragma fragment frag
            #include "UnityCG.cginc"
            sampler2D _MainTex;
            float4 _MainTex_TexelSize;
            #define SAMPLE_LAND(coord) tex2D(_MainTex,coord).rgb
            #include "TerrainKernel.cginc"
            float4 frag(v2f_img i) : SV_Target {
                return float4(terrainColor(i.uv,_MainTex_TexelSize.zw),1.0);
            }
            ENDCG
        }
    }
    Fallback Off
}
