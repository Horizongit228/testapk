package com.glassprobe.test;

import android.service.wallpaper.WallpaperService;
import android.graphics.Canvas;
import android.view.*;
import android.content.*;

public class GlassWallpaper extends WallpaperService {
    @Override public Engine onCreateEngine(){return new Desktop();}
    final class Desktop extends Engine implements SharedPreferences.OnSharedPreferenceChangeListener, Choreographer.FrameCallback {
        final Scene scene=new Scene(GlassWallpaper.this);
        final Choreographer clock=Choreographer.getInstance();
        boolean active,ready,dirty=true;
        float offset,target,light;
        public void onCreate(SurfaceHolder holder){
            super.onCreate(holder);
            scene.prefs.registerOnSharedPreferenceChangeListener(this);
            setTouchEventsEnabled(true);
        }
        void schedule(){
            clock.removeFrameCallback(this);
            if(ready&&active)clock.postFrameCallback(this);
        }
        public void onSharedPreferenceChanged(SharedPreferences p,String key){dirty=true;schedule();}
        public void onVisibilityChanged(boolean visible){active=visible;schedule();}
        public void onSurfaceChanged(SurfaceHolder holder,int format,int width,int height){
            ready=true;dirty=true;schedule();
        }
        public void onSurfaceRedrawNeeded(SurfaceHolder holder){if(ready)render();}
        public void onOffsetsChanged(float x,float y,float xs,float ys,int px,int py){
            target=Math.max(-1,Math.min(1,2*x-1));schedule();
        }
        public void onTouchEvent(MotionEvent e){
            light=e.getActionMasked()==MotionEvent.ACTION_UP||e.getActionMasked()==MotionEvent.ACTION_CANCEL?0:2*e.getX()/Math.max(1,scene.w)-1;
            schedule();
        }
        public void doFrame(long time){
            if(!ready||!active)return;
            offset+=(target-offset)*.14f;
            render();
            if(Math.abs(target-offset)>.001f||scene.prefs.getBoolean("flow",true))schedule();
        }
        void render(){
            SurfaceHolder holder=getSurfaceHolder();
            if(!holder.getSurface().isValid())return;
            Canvas c;
            try{c=holder.lockHardwareCanvas();}catch(RuntimeException e){return;}
            if(c==null)return;
            try{
                if(dirty||scene.w!=c.getWidth()||scene.h!=c.getHeight()){
                    scene.resize(c.getWidth(),c.getHeight());dirty=false;
                }
                float wave=scene.prefs.getBoolean("flow",true)?(float)Math.sin(android.os.SystemClock.uptimeMillis()*.00048):0;
                scene.draw(c,offset*.45f+wave*.55f,light+offset*.6f+wave*.7f);
            }finally{holder.unlockCanvasAndPost(c);}
        }
        public void onSurfaceDestroyed(SurfaceHolder h){ready=false;schedule();super.onSurfaceDestroyed(h);}
        public void onDestroy(){
            scene.prefs.unregisterOnSharedPreferenceChangeListener(this);
            clock.removeFrameCallback(this);super.onDestroy();
        }
    }
}
