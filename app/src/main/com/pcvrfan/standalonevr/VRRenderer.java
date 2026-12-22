package com.example.standalonevr;

import android.opengl.GLSurfaceView;
import android.opengl.GLES20;
import android.opengl.Matrix;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class VRRenderer implements GLSurfaceView.Renderer {
    private int program, positionHandle, colorHandle, mvpHandle;
    private FloatBuffer vertices;
    private volatile float yaw=0, pitch=0;
    private int width, height;
    private final float[] projection=new float[16], view=new float[16], model=new float[16], mvp=new float[16];

    // Simple colored cube mesh; scene is a room, floor, and floating targets.
    private final float[] cube = {
      -1,-1,-1,  1,-1,-1,  1,1,-1, -1,1,-1,
      -1,-1,1,   1,-1,1,   1,1,1,  -1,1,1
    };
    private final short[] indices = {
      0,1,2,0,2,3, 4,6,5,4,7,6, 0,4,5,0,5,1,
      3,2,6,3,6,7, 1,5,6,1,6,2, 0,3,7,0,7,4
    };
    private FloatBuffer indexBuffer;
    private final String vertexShader =
      "attribute vec3 aPos; uniform mat4 uMVP; void main(){ gl_Position=uMVP*vec4(aPos,1.0); }";
    private final String fragmentShader =
      "precision mediump float; uniform vec4 uColor; void main(){ gl_FragColor=uColor; }";

    public void setHeadRotation(float y, float p){ yaw=y; pitch=p; }
    @Override public void onSurfaceCreated(GL10 g, EGLConfig c) {
        GLES20.glClearColor(0.035f,0.055f,0.09f,1);
        GLES20.glEnable(GLES20.GL_DEPTH_TEST);
        program=link(vertexShader,fragmentShader);
        positionHandle=GLES20.glGetAttribLocation(program,"aPos");
        mvpHandle=GLES20.glGetUniformLocation(program,"uMVP");
        colorHandle=GLES20.glGetUniformLocation(program,"uColor");
        vertices=ByteBuffer.allocateDirect(cube.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        vertices.put(cube).position(0);
        indexBuffer=ByteBuffer.allocateDirect(indices.length*2).order(ByteOrder.nativeOrder()).asShortBuffer();
        indexBuffer.put(indices).position(0);
    }
    @Override public void onSurfaceChanged(GL10 g,int w,int h){ width=w;height=h; GLES20.glViewport(0,0,w,h); }
    @Override public void onDrawFrame(GL10 g) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT|GLES20.GL_DEPTH_BUFFER_BIT);
        GLES20.glUseProgram(program);
        int half=width/2;
        for(int eye=0;eye<2;eye++){
            GLES20.glViewport(eye*half,0,half,height);
            float eyeOffset=(eye==0?-0.035f:0.035f);
            Matrix.perspectiveM(projection,0,82f,(float)half/height,0.1f,60f);
            Matrix.setLookAtM(view,0,eyeOffset,1.55f,0, eyeOffset+(float)Math.sin(yaw),1.55f+(float)Math.sin(pitch),-(float)Math.cos(yaw), 0,1,0);
            // Room walls, floor and colorful floating cubes.
            drawCube(-0.0f,-1.0f,-0.0f, 8,0.15f,8, 0.18f,0.22f,0.29f);
            drawCube(0,2.5f,-4,8,5,0.15f,0.10f,0.20f,0.32f);
            drawCube(-4,2.5f,0,0.15f,5,8,0.12f,0.18f,0.28f);
            drawCube(4,2.5f,0,0.15f,5,8,0.12f,0.18f,0.28f);
            drawCube(0,5,0,8,0.15f,8,0.16f,0.20f,0.30f);
            drawCube(-1,1.3f,-2,0.5f,0.5f,0.5f,0.2f,0.8f,1);
            drawCube(1,1.3f,-2,0.5f,0.5f,0.5f,1,0.35f,0.25f);
            drawCube(0,2,-3,0.35f,0.35f,0.35f,0.75f,0.3f,1);
        }
    }
    private void drawCube(float x,float y,float z,float sx,float sy,float sz,float r,float gr,float b){
        Matrix.setIdentityM(model,0); Matrix.translateM(model,0,x,y,z); Matrix.scaleM(model,0,sx,sy,sz);
        Matrix.multiplyMM(mvp,0,view,0,model,0); Matrix.multiplyMM(mvp,0,projection,0,mvp,0);
        GLES20.glUniformMatrix4fv(mvpHandle,1,false,mvp,0);
        GLES20.glUniform4f(colorHandle,r,gr,b,1);
        GLES20.glEnableVertexAttribArray(positionHandle);
        GLES20.glVertexAttribPointer(positionHandle,3,GLES20.GL_FLOAT,false,0,vertices);
        GLES20.glDrawElements(GLES20.GL_TRIANGLES,indices.length,GLES20.GL_UNSIGNED_SHORT,indexBuffer);
        GLES20.glDisableVertexAttribArray(positionHandle);
    }
    private int link(String vs,String fs){
        int v=GLES20.glCreateShader(GLES20.GL_VERTEX_SHADER); GLES20.glShaderSource(v,vs); GLES20.glCompileShader(v);
        int f=GLES20.glCreateShader(GLES20.GL_FRAGMENT_SHADER); GLES20.glShaderSource(f,fs); GLES20.glCompileShader(f);
        int p=GLES20.glCreateProgram(); GLES20.glAttachShader(p,v); GLES20.glAttachShader(p,f); GLES20.glLinkProgram(p); return p;
    }
}
