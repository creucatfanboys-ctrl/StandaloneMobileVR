package com.example.standalonevr;

import android.app.Activity;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.opengl.GLSurfaceView;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.view.MotionEvent;

public class MainActivity extends Activity implements SensorEventListener {
    private GLSurfaceView gl;
    private VRRenderer renderer;
    private SensorManager sensors;
    private Sensor gyro;
    private float yaw = 0, pitch = 0;
    private long lastTime = 0;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
        renderer = new VRRenderer();
        gl = new GLSurfaceView(this);
        gl.setEGLContextClientVersion(2);
        gl.setRenderer(renderer);
        gl.setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
        setContentView(gl);
        sensors = (SensorManager)getSystemService(SENSOR_SERVICE);
        gyro = sensors.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
    }
    @Override protected void onResume() {
        super.onResume(); gl.onResume();
        if (gyro != null) sensors.registerListener(this, gyro, SensorManager.SENSOR_DELAY_GAME);
    }
    @Override protected void onPause() {
        sensors.unregisterListener(this); gl.onPause(); super.onPause();
    }
    @Override public void onSensorChanged(SensorEvent e) {
        if (e.sensor.getType() != Sensor.TYPE_GYROSCOPE) return;
        long now = System.nanoTime();
        if (lastTime != 0) {
            float dt = Math.min((now-lastTime)/1_000_000_000f, 0.05f);
            yaw += e.values[1] * dt;
            pitch += e.values[0] * dt;
            pitch = Math.max(-1.35f, Math.min(1.35f, pitch));
            renderer.setHeadRotation(yaw, pitch);
        }
        lastTime = now;
    }
    @Override public void onAccuracyChanged(Sensor s, int a) {}

    // Touch and gamepad input can be extended for teleport/movement.
    @Override public boolean onTouchEvent(MotionEvent e) {
        return true;
    }
}
