package com.glassprobe.test;

import android.content.*;
import android.graphics.*;
import android.os.*;
import java.io.*;

final class Scene {
    static final int COUNT=12;
    static final String[] names={"Преломление","Толщина","Глубина","Молочность","Дисперсия","Размытие","Блики","Размер, dp","Отступ сверху, %","Шаг рядов, %","Колонки"};
    static final int[] defaults={65,58,67,24,32,35,85,62,17,14,4};
    static final int[] min={0,0,0,0,0,0,0,36,6,7,3};
    static final int[] max={100,100,100,100,100,100,100,88,58,20,6};
    final Context context;
    final SharedPreferences prefs;
    final float dp;
    final float[] x=new float[COUNT],y=new float[COUNT];
    final Paint bg=new Paint(3),glass=new Paint(3);
    final Matrix matrix=new Matrix();
    final RectF rect=new RectF();
    int w,h;
    float r;
    Bitmap image;
    BitmapShader source;
    RuntimeShader shader;
    String error;
    long version=-1;
    Scene(Context c){
        context=c;
        dp=c.getResources().getDisplayMetrics().density;
        prefs=c.getSharedPreferences("desktop",0);
        if(Build.VERSION.SDK_INT>=33){
            try(InputStream in=c.getAssets().open("lens.agsl")){
                ByteArrayOutputStream out=new ByteArrayOutputStream();
                byte[] buffer=new byte[2048];
                int k;
                while((k=in.read(buffer))>0)out.write(buffer,0,k);
                shader=new RuntimeShader(out.toString("UTF-8"));
                glass.setShader(shader);
            }catch(Exception ex){error=ex.toString();}
        }else error="Для стекла нужен Android 13 или новее";
    }
    int value(int i){return prefs.getInt("v"+i,defaults[i]);}
    float f(int i){return value(i)/100f;}
    void resize(int width,int height){
        if(width<=0||height<=0)return;
        w=width; h=height;
        long v=prefs.getLong("image",0);
        if(version!=v){
            version=v;
            image=v==0?null:BitmapFactory.decodeFile(new File(context.getFilesDir(),"photo.jpg").getPath());
            if(image==null){
                image=Bitmap.createBitmap(960,1920,Bitmap.Config.ARGB_8888);
                Canvas c=new Canvas(image);
                Paint p=new Paint(3);
                p.setShader(new LinearGradient(0,0,750,1800,new int[]{0xff101d50,0xff6462db,0xffff9187,0xffffbe81},null,Shader.TileMode.CLAMP));
                c.drawPaint(p);
                for(int i=0;i<3;i++){
                    Path path=new Path();
                    path.moveTo(-50,1460-i*195);
                    path.cubicTo(510,1230-i*310,580,270+i*220,1050,160+i*140);
                    path.lineTo(1050,1950);path.lineTo(-50,1950);path.close();
                    p.setShader(new LinearGradient(100,980-i*220,850,1560-i*180,
                        new int[]{0xfffbb6e0,0xff7d39db,0xff3136aa,0xff10296e,0xff16bdd5},null,Shader.TileMode.CLAMP));
                    c.drawPath(path,p);
                }
            }
            source=new BitmapShader(image,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP);
            bg.setShader(source);
        }
        int cols=value(10);
        r=Math.min(value(7)*dp/2,Math.min(w*.47f/cols,h*f(9)*.46f));
        for(int i=0;i<COUNT;i++){
            x[i]=bound(w*prefs.getFloat("x"+i,(i%cols+.5f)/cols),w);
            y[i]=bound(h*prefs.getFloat("y"+i,Math.min(.91f,f(8)+(i/cols)*f(9))),h);
        }
        if(shader!=null){
            shader.setFloatUniform("size",r);
            shader.setFloatUniform("optics",f(0),f(1),f(2),f(3));
            shader.setFloatUniform("finish",f(4),f(5),f(6));
        }
    }
    float bound(float v,int limit){return Math.max(r,Math.min(limit-r,v));}
    void draw(Canvas c,float motion,float tilt){
        if(source==null)return;
        float scale=Math.max(w/(float)image.getWidth(),h/(float)image.getHeight())*1.065f;
        matrix.setScale(scale,scale);
        matrix.postTranslate((w-image.getWidth()*scale)/2+w*.03f*motion,(h-image.getHeight()*scale)/2);
        source.setLocalMatrix(matrix);
        c.drawPaint(bg);
        if(shader==null||!c.isHardwareAccelerated())return;
        shader.setInputShader("photo",source);
        shader.setFloatUniform("light",-.7f+tilt,-.85f);
        for(int i=0;i<COUNT;i++){
            if(!enabled(i))continue;
            shader.setFloatUniform("center",x[i],y[i]);
            rect.set(x[i]-r,y[i]-r,x[i]+r,y[i]+r);
            c.drawRect(rect,glass);
        }
    }
    boolean enabled(int i){return prefs.getBoolean("show"+i,true);}
}
