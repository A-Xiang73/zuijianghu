// Shared by the Unity blit and the WebGL terrain pass. Work in source texels.
// A bounded Catmull-Rom reconstruction preserves rock and foliage edges.
// The luma-only detail term is capped to avoid changing the hue of flowers.
float3 rowSample(float3 a,float3 b,float3 c,float3 d,float t){
    return b+0.5*t*(c-a+t*(2.0*a-5.0*b+4.0*c-d+t*(3.0*(b-c)+d-a)));
}
float3 terrainColor(float2 uv,float2 size){
    float2 pixel=uv*size-0.5;
    float2 base=floor(pixel);
    float2 t=pixel-base;
    float2 invSize=1.0/size;
    float2 center=(base+0.5)*invSize;
    #define READ_TILE(ix,iy) SAMPLE_LAND(center+float2(ix,iy)*invSize)
    float3 a=READ_TILE(-1,-1),b=READ_TILE(0,-1),c=READ_TILE(1,-1),d=READ_TILE(2,-1);
    float3 e=READ_TILE(-1,0), f=READ_TILE(0,0), g=READ_TILE(1,0), h=READ_TILE(2,0);
    float3 i=READ_TILE(-1,1), j=READ_TILE(0,1), k=READ_TILE(1,1), l=READ_TILE(2,1);
    float3 m=READ_TILE(-1,2), n=READ_TILE(0,2), o=READ_TILE(1,2), p=READ_TILE(2,2);
    #undef READ_TILE
    float3 value=rowSample(rowSample(a,b,c,d,t.x),rowSample(e,f,g,h,t.x),
                           rowSample(i,j,k,l,t.x),rowSample(m,n,o,p,t.x),t.y);
    float3 low=min(min(f,g),min(j,k)), high=max(max(f,g),max(j,k));
    value=clamp(value,low-0.018,high+0.018);
    float2 wa=1.0-t, wb=2.0-t, wc=1.0+t;
    float3 avg=((wa.x*a+wb.x*b+wc.x*c+t.x*d)*wa.y+
                (wa.x*e+wb.x*f+wc.x*g+t.x*h)*wb.y+
                (wa.x*i+wb.x*j+wc.x*k+t.x*l)*wc.y+
                (wa.x*m+wb.x*n+wc.x*o+t.x*p)*t.y)/16.0;
    float3 weights=float3(0.25,0.65,0.10);
    float contrast=dot(high-low,weights);
    float strength=0.68-0.34*smoothstep(0.14,0.50,contrast);
    float detail=dot(value-avg,weights)*strength;
    detail=clamp(detail,-0.065,0.065);
    return clamp(value+detail,float3(0.0,0.0,0.0),float3(1.0,1.0,1.0));
}
