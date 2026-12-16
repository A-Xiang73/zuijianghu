// Orthographic mesh pass. The camera is shared with the Unity view in 640 x 360 units.
export function createStage(api){
 const canvas=document.createElement('canvas');canvas.width=1280;canvas.height=720;
 const gl=canvas.getContext('webgl2',{alpha:true,antialias:true,premultipliedAlpha:true});
 if(!gl)throw new Error('WebGL 2 unavailable');
 const program=gl.createProgram();
 function shader(kind,source){
   const sh=gl.createShader(kind);gl.shaderSource(sh,source);gl.compileShader(sh);
   if(!gl.getShaderParameter(sh,gl.COMPILE_STATUS))throw Error(gl.getShaderInfoLog(sh));
   gl.attachShader(program,sh);
 }
 shader(gl.VERTEX_SHADER,'#version 300 es\n'+[
 'layout(location=0) in vec3 pos;layout(location=1) in vec3 normal;',
 'layout(location=2) in vec3 color;layout(location=3) in float bone;',
 'uniform vec4 pose;uniform float gesture;out vec3 n;out vec3 albedo;',
 'mat2 rot(float a){float c=cos(a),s=sin(a);return mat2(c,s,-s,c);}',
 'void main(){vec3 p=pos;n=normal;albedo=color;',
 'if(bone>0.5 && bone<4.5){bool arm=bone<2.5;float pivot=arm?40.:20.;',
 'float side=mod(bone,2.)==1.?1.:-1.;float angle=pose.w*side*(arm?.58:-.73)-(arm?gesture*1.65:0.);',
 'p.y-=pivot;p.yz=rot(angle)*p.yz;n.yz=rot(angle)*n.yz;p.y+=pivot;}',
 'p.xz=rot(-pose.z)*p.xz;n.xz=rot(-pose.z)*n.xz;',
 'gl_Position=vec4((pose.x+p.x)/320.-1.,1.-(pose.y-p.y)/180.,-.0015*pose.y-.002*p.z,1.);}'
 ].join('\n'));
 shader(gl.FRAGMENT_SHADER,'#version 300 es\nprecision highp float;\nin vec3 n;in vec3 albedo;out vec4 frag;\n'+
 'void main(){vec3 m=normalize(n);float l=dot(m,vec3(-.42,.67,.61));float a=.72+.38*smoothstep(-.21,.12,l)+.13*max(0.,l);float rim=pow(1.-abs(m.z),3.);frag=vec4(albedo*a+vec3(.18,.14,.10)*rim+.07*pow(max(0.,l),14.),1.);}');
 gl.linkProgram(program);if(!gl.getProgramParameter(program,gl.LINK_STATUS))throw Error(gl.getProgramInfoLog(program));
 gl.useProgram(program);gl.enable(gl.DEPTH_TEST);gl.clearColor(0,0,0,0);
 const models=[],pose=gl.getUniformLocation(program,'pose'),gesture=gl.getUniformLocation(program,'gesture');
 function build(i){
   const vao=gl.createVertexArray();gl.bindVertexArray(vao);
   gl.bindBuffer(gl.ARRAY_BUFFER,gl.createBuffer());gl.bufferData(gl.ARRAY_BUFFER,new Float32Array(api.Vertices(i)),gl.STATIC_DRAW);
   for(let k=0;k<4;k++){gl.enableVertexAttribArray(k);gl.vertexAttribPointer(k,k===3?1:3,gl.FLOAT,false,40,12*k)}
   const indices=api.Indices(i);gl.bindBuffer(gl.ELEMENT_ARRAY_BUFFER,gl.createBuffer());
   gl.bufferData(gl.ELEMENT_ARRAY_BUFFER,new Uint32Array(indices),gl.STATIC_DRAW);
   return {vao,count:indices.length}
 }
 return a=>{
   gl.clear(gl.COLOR_BUFFER_BIT|gl.DEPTH_BUFFER_BIT);
   for(let j=0;j<a.length;j+=6){
     const id=a[j],m=models[id]??=build(id);gl.bindVertexArray(m.vao);
     gl.uniform4f(pose,a[j+1],a[j+2],a[j+3],a[j+4]);gl.uniform1f(gesture,a[j+5]);
     gl.drawElements(gl.TRIANGLES,m.count,gl.UNSIGNED_INT,0)
   }
   return canvas;
 }
}
