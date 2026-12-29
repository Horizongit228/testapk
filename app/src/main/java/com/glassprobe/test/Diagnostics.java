package com.glassprobe.test;
import android.app.*; import android.os.*; import android.content.*; import android.graphics.*; import android.view.*; import android.widget.*; import java.lang.reflect.*;
public class Diagnostics extends Activity {
 String p="com.hihonor.android.graphics.material."; TextView report,glass; FrameLayout scene; Grid bg; StringBuilder log=new StringBuilder(); int radius=20; float refraction=.47f,dispersion=.25f,thickness=.4f,depth=.35f,opacity=.15f; Object windowSurface; boolean windowOn=false; boolean moving=false; boolean software=false, bitmapMode=false; RuntimeShader shader; Bitmap wallpaper; boolean gridMode=false; Bitmap nativeBitmap; float dx,dy;
 int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 void line(String s){log.append(s).append("\n");report.setText(log.toString());}
 Class<?> c(String n)throws Exception{return Class.forName(p+n);}
 Object make(String n)throws Exception{return c(n).getConstructor().newInstance();}
 void call(Object o,String n,Class<?> t,Object v)throws Exception{o.getClass().getMethod(n,t).invoke(o,v);}
 class Grid extends View {
 Paint paint=new Paint(3); Grid(){super(Diagnostics.this);}
 void pattern(Canvas a){if(!gridMode){if(wallpaper!=null){float scale=Math.max(getWidth()/(float)wallpaper.getWidth(),getHeight()/(float)wallpaper.getHeight());float w=wallpaper.getWidth()*scale,h=wallpaper.getHeight()*scale;a.drawBitmap(wallpaper,null,new RectF((getWidth()-w)/2,(getHeight()-h)/2,(getWidth()+w)/2,(getHeight()+h)/2),paint);}else{paint.setShader(new LinearGradient(0,0,getWidth(),getHeight(),new int[]{0xffff729a,0xff00aaff,0xffffa000,0xff5420aa},null,Shader.TileMode.CLAMP));a.drawPaint(paint);paint.setShader(null);}return;} int s=dp(24); for(int y=0;y<getHeight();y+=s)for(int x=0;x<getWidth();x+=s){paint.setColor(((x/s+y/s)%2==0)?0xff182c58:0xffe8edf7);a.drawRect(x,y,x+s,y+s,paint);}
 float pos=moving?(SystemClock.uptimeMillis()%4000)/4000f*getWidth():getWidth()*.43f; paint.setColor(0xffff496c);a.drawCircle(pos,getHeight()/2f,dp(40),paint);paint.setColor(0xff00d5aa);a.drawRect(getWidth()-pos,0,getWidth()-pos+dp(24),getHeight(),paint);}
 protected void onDraw(Canvas a){super.onDraw(a);pattern(a);if(software&&glass!=null&&shader!=null){float x=glass.getX(),y=glass.getY(),w=glass.getWidth(),h=glass.getHeight();if(w>0&&h>0){shader.setFloatUniform("center",x+w/2,y+h/2);shader.setFloatUniform("halfSize",w/2,h/2);shader.setFloatUniform("strength",refraction);shader.setFloatUniform("tint",opacity);shader.setFloatUniform("chroma",dispersion);shader.setFloatUniform("thick",thickness);shader.setFloatUniform("deep",depth);paint.setShader(shader);a.drawRoundRect(x,y,x+w,y+h,dp(20),dp(20),paint);paint.setShader(null);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(2));paint.setColor(0xffeeeeff);a.drawRoundRect(x,y,x+w,y+h,dp(20),dp(20),paint);paint.setStyle(Paint.Style.FILL);}}if(moving)postInvalidateOnAnimation();}
 }
 void tile(){if(glass!=null)scene.removeView(glass);glass=new TextView(this);glass.setText("☎");glass.setTextSize(38);glass.setTextColor(-1);glass.setShadowLayer(dp(2),0,0,0xff000000);glass.setGravity(17);glass.setSingleLine(true);android.graphics.drawable.GradientDrawable shape=new android.graphics.drawable.GradientDrawable();shape.setColor(0x11000000);shape.setCornerRadius(dp(20));glass.setBackground(shape);glass.setClipToOutline(true);scene.addView(glass,new FrameLayout.LayoutParams(dp(84),dp(84),17));
 glass.setOnTouchListener((v,e)->{switch(e.getActionMasked()){case MotionEvent.ACTION_DOWN:dx=e.getRawX()-v.getTranslationX();dy=e.getRawY()-v.getTranslationY();scene.getParent().requestDisallowInterceptTouchEvent(true);return true;case MotionEvent.ACTION_MOVE:v.setTranslationX(Math.max(-scene.getWidth()/2f+v.getWidth()/2f,Math.min(scene.getWidth()/2f-v.getWidth()/2f,e.getRawX()-dx)));v.setTranslationY(Math.max(-scene.getHeight()/2f+v.getHeight()/2f,Math.min(scene.getHeight()/2f-v.getHeight()/2f,e.getRawY()-dy)));bg.invalidate();return true;case MotionEvent.ACTION_UP:case MotionEvent.ACTION_CANCEL:scene.getParent().requestDisallowInterceptTouchEvent(false);return true;}return true;});}
 Button button(LinearLayout l,String t,Runnable r){Button b=new Button(this);b.setText(t);l.addView(b);b.setOnClickListener(v->r.run());return b;}
 public void onCreate(Bundle b){super.onCreate(b);ScrollView sc=new ScrollView(this);LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(12),dp(12),dp(12),dp(12));sc.addView(l);setContentView(sc);
 TextView title=new TextView(this);title.setText("Диагностика · 0.6");title.setTextSize(26);l.addView(title);
 scene=new FrameLayout(this);l.addView(scene,new LinearLayout.LayoutParams(-1,dp(430)));bg=new Grid();scene.addView(bg,new FrameLayout.LayoutParams(-1,-1));tile();
 button(l,"Выбрать обои из галереи",()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,42);});button(l,"Сетка / обои",()->{gridMode=!gridMode;if(software)softwareGlass();else bg.invalidate();});button(l,"AGSL: видимое преломление (не HONOR)",()->softwareGlass());button(l,"HONOR · G2Rect / View",()->reference(false));
 button(l,"HONOR · G2Rect / RenderNode",()->reference(true));
 button(l,"HONOR: стекло",()->{bitmapMode=false;apply(true);});button(l,"HONOR: фон Bitmap",()->{bitmapMode=true;apply(true);});button(l,"Без эффекта",()->{software=false;if(windowOn)windowGlass();tile();bg.invalidate();line("Контроль без эффекта");});button(l,"SurfaceControl: вкл / выкл",()->windowGlass());TextView label=new TextView(this);label.setText("Радиус размытия: 20");l.addView(label);SeekBar bar=new SeekBar(this);bar.setMax(100);bar.setProgress(20);l.addView(bar);bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar b,int v,boolean u){radius=v;label.setText("Радиус размытия: "+v);}public void onStartTrackingTouch(SeekBar b){}public void onStopTrackingTouch(SeekBar b){}} );
 slider(l,"Преломление",47,v->refraction=v);slider(l,"Дисперсия",25,v->dispersion=v);slider(l,"Толщина",40,v->thickness=v);slider(l,"Глубина",35,v->depth=v);slider(l,"Непрозрачность",15,v->opacity=v);button(l,"Пауза / движение",()->{moving=!moving;bg.invalidate();});button(l,"Диагностика методов",()->probe());button(l,"Копировать отчёт",()->{((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Glass Probe",log.toString()));Toast.makeText(this,"Скопировано",0).show();});report=new TextView(this);report.setTextIsSelectable(true);l.addView(report);line("Выберите движок");line(Build.MANUFACTURER+" "+Build.MODEL+" Android "+Build.VERSION.RELEASE+" SDK "+Build.VERSION.SDK_INT);}
 interface FloatChange{void set(float v);}
 void slider(LinearLayout l,String name,int start,FloatChange change){TextView label=new TextView(this);label.setText(name+": "+start+"/100");l.addView(label);SeekBar b=new SeekBar(this);b.setMax(100);b.setProgress(start);l.addView(b);b.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int v,boolean u){change.set(v/100f);bg.invalidate();label.setText(name+": "+v+"/100");}public void onStartTrackingTouch(SeekBar s){}public void onStopTrackingTouch(SeekBar s){}});}
 Object glassParams()throws Exception{Object g=make("atomiceffect.GlassParamEx");call(g,"setRefraction",float.class,refraction);call(g,"setDispersion",float.class,dispersion);call(g,"setThickness",float.class,thickness);call(g,"setDepth",float.class,depth);call(g,"setOpacity",float.class,opacity);line("Glass: "+g);return g;}
 void windowGlass(){try{if(!windowOn){software=false;tile();bg.invalidate();}Class<?> mgr=c("HnMaterialManager");Class<?> sc=Class.forName("android.view.SurfaceControl");Object surface=windowOn?windowSurface:mgr.getMethod("getSurfaceControl",View.class).invoke(null,getWindow().getDecorView());if(surface==null){line("SurfaceControl: null");return;}Object m=make("HnLiquidGlassMaterial");Object blur=make("atomiceffect.BlurParamEx");call(blur,"setRadius",float.class,(float)radius);call(blur,"setScale",float.class,.25f);call(m,"setBlurParamEx",blur.getClass(),blur);Object shape=make("atomiceffect.ShapeParamEx");call(shape,"setRadius",float.class,(float)dp(20));call(shape,"setAlpha",float.class,1f);call(m,"setShapeParamEx",shape.getClass(),shape);Object g=glassParams();call(m,"setGlassParamEx",g.getClass(),g);mgr.getMethod("setWindowLiquidGlassEnable",sc,boolean.class,c("HnLiquidGlassMaterial")).invoke(null,surface,!windowOn,m);windowOn=!windowOn;windowSurface=surface;line("SurfaceControl собственного окна: "+windowOn+"; визуальный эффект не подтверждён");}catch(Throwable e){line("SurfaceControl: "+e+" / "+e.getCause());}}
 void apply(boolean extra){if(windowOn)windowGlass();software=false;tile();bg.invalidate();glass.post(()->nativeApply(extra));}
 void nativeApply(boolean extra){try{Object m=make("HnLiquidGlassMaterial"),opt=make("HnMaterialOpt"),blur=make("atomiceffect.BlurParamEx");call(blur,"setRadius",float.class,(float)radius);call(blur,"setScale",float.class,.25f);call(m,"setBlurParamEx",c("atomiceffect.BlurParamEx"),blur);call(opt,"setLayerBackdrop",boolean.class,true);call(opt,"setLayer",boolean.class,true);if(bitmapMode){nativeBitmap=Bitmap.createBitmap(bg.getWidth(),bg.getHeight(),Bitmap.Config.ARGB_8888);bg.pattern(new Canvas(nativeBitmap));opt.getClass().getMethod("setBitmap",Bitmap.class,float.class,float.class).invoke(opt,nativeBitmap,glass.getX(),glass.getY());line("Bitmap передан; смысл координат экспериментальный");}
 if(extra){for(String n:new String[]{"Glass","Shape"}){try{Object param=n.equals("Glass")?glassParams():make("atomiceffect.ShapeParamEx");if(n.equals("Shape")){call(param,"setRadius",float.class,(float)dp(20));call(param,"setAlpha",float.class,1f);call(param,"setEnableAA",boolean.class,true);call(param,"setClipEnabled",boolean.class,true);call(param,"setRect",RectF.class,new RectF(0,0,dp(84),dp(84)));}call(m,"set"+n+"ParamEx",param.getClass(),param);line(n+": параметры переданы");}catch(Throwable e){line(n+": "+e+" / "+e.getCause());}}}
 try{c("HnMaterialManager").getMethod("setBlurEnableForView",View.class,boolean.class).invoke(null,glass,true);}catch(Throwable e){line("BlurEnable: "+e);} Object result=c("HnMaterialManager").getMethod("setHnMaterial",View.class,c("HnMaterial"),c("HnMaterialOpt")).invoke(null,glass,m,opt);glass.invalidate();line("HONOR: вызов завершён, результат="+result+"; радиус="+radius+"; визуальный эффект не подтверждён");}catch(Throwable e){line("HONOR: "+e+" / "+e.getCause());}}
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request==42&&result==RESULT_OK&&data!=null){try{wallpaper=android.graphics.ImageDecoder.decodeBitmap(android.graphics.ImageDecoder.createSource(getContentResolver(),data.getData()),(decoder,info,src)->{decoder.setAllocator(android.graphics.ImageDecoder.ALLOCATOR_SOFTWARE);int w=info.getSize().getWidth(),h=info.getSize().getHeight();float scale=Math.min(1f,1600f/Math.max(w,h));decoder.setTargetSize(Math.max(1,(int)(w*scale)),Math.max(1,(int)(h*scale)));});gridMode=false;if(software)softwareGlass();else bg.invalidate();line("Обои загружены");}catch(Throwable e){line("Обои: "+e);}}}
 void softwareGlass(){try{if(windowOn)windowGlass();tile();glass.setBackgroundColor(0x00000000);glass.setText("☎");glass.setClipToOutline(false);if(Build.VERSION.SDK_INT<33){line("AGSL requires SDK 33");return;}Bitmap b=Bitmap.createBitmap(bg.getWidth(),bg.getHeight(),Bitmap.Config.ARGB_8888);moving=false;bg.pattern(new Canvas(b));shader=new RuntimeShader("uniform shader source; uniform float2 center; uniform float2 halfSize; uniform float strength; uniform float tint; uniform float chroma; uniform float thick; uniform float deep; half4 main(float2 p){float2 q=(p-center)/max(halfSize,float2(1));float edge=pow(clamp(max(abs(q.x),abs(q.y)),0.0,1.0),2.0);float2 shift=(p-center)*(0.12+strength*0.65+deep*0.2)*(0.3+edge);float2 uv=p-shift;half4 c=source.eval(uv);c.r=source.eval(uv+q*chroma*12.0).r;c.b=source.eval(uv-q*chroma*12.0).b;return mix(c,half4(1),half(clamp(tint*0.35+edge*thick*0.25,0.0,0.8)));}");shader.setInputShader("source",new BitmapShader(b,Shader.TileMode.CLAMP,Shader.TileMode.CLAMP));software=true;bg.invalidate();line("AGSL: отдельный программный тест преломления; не HONOR. Фон остановлен для точного сравнения.");}catch(Throwable e){software=false;line("AGSL: "+e);}}
 void dump(String name){try{Class<?> k=Class.forName(name);line("\n"+name);for(Constructor<?> a:k.getDeclaredConstructors())line(a.toString());for(Method m:k.getDeclaredMethods())line(m.toString());}catch(Throwable e){line(name+": "+e);}}
 void probe(){line(Build.DISPLAY);line("Cross-window blur: "+getSystemService(WindowManager.class).isCrossWindowBlurEnabled());for(String n:new String[]{"HnMaterialManager","HnLiquidGlassMaterial","HnMaterialOpt","atomiceffect.BlurParamEx","atomiceffect.GlassParamEx","atomiceffect.ShapeParamEx","atomiceffect.EdgeLightParamEx","atomiceffect.EnvironmentLightParamEx"})dump(p+n);dump("android.graphics.material.LiquidGlassMaterial");line("Лаунчер не изменяется.");}
 void reference(boolean nodeMode){
    if(windowOn)windowGlass();
    software=false;
    tile();
    bg.invalidate();
    TextView host=glass;
    host.setBackground(null);
    host.setClipToOutline(false);
    host.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener(){
        public boolean onPreDraw(){
            host.getViewTreeObserver().removeOnPreDrawListener(this);
            if(host==glass && host.isAttachedToWindow())attachMaterial(host,nodeMode);
            return true;
        }
    });
 }
 void attachMaterial(TextView host,boolean nodeMode){
    try{
        int w=host.getWidth(),h=host.getHeight();
        line("HWUI="+host.isHardwareAccelerated()+" "+w+"×"+h);
        if(!host.isHardwareAccelerated()||w==0||h==0)return;
        Class<?> type=c("atomiceffect.ShapeParamEx$Shape");
        Object shape=c("atomiceffect.ShapeParamEx").getConstructor(type,float.class,RectF.class)
            .newInstance(type.getField("G2Rect").get(null),(float)dp(20),new RectF(0,0,w,h));
        call(shape,"setEnableAA",boolean.class,true);
        call(shape,"setHighQualitySdfEnabled",boolean.class,true);
        Object m=make("HnLiquidGlassMaterial"),opt=make("HnMaterialOpt");
        Object b=make("atomiceffect.BlurParamEx"),g=make("atomiceffect.GlassParamEx");
        call(b,"setRadius",float.class,(float)radius);
        call(b,"setBlurMode",int.class,2);
        call(b,"setSigma",float.class,2f);
        call(b,"setSaturation",float.class,1.1f);
        call(g,"setMaskColor",int.class,0);
        call(g,"setRefraction",float.class,refraction);
        call(g,"setDispersion",float.class,dispersion);
        call(g,"setDepth",float.class,depth);
        call(g,"setThickness",float.class,thickness);
        call(m,"setShapeParamEx",shape.getClass(),shape);
        call(m,"setGlassParamEx",g.getClass(),g);
        call(m,"setBlurParamEx",b.getClass(),b);
        call(opt,"setLayerBackdrop",boolean.class,true);
        call(opt,"setClearBackground",boolean.class,false);
        Class<?> manager=c("HnMaterialManager");
        if(nodeMode){
            RenderNode node=new RenderNode("Lens");
            node.setPosition(0,0,w,h);
            RecordingCanvas canvas=node.beginRecording();
            host.draw(canvas);
            node.endRecording();
            manager.getMethod("setHnMaterial",RenderNode.class,c("HnMaterial"),opt.getClass()).invoke(null,node,m,opt);
            host.setText("");
            host.setBackground(new android.graphics.drawable.Drawable(){
                public void draw(Canvas canvas){if(canvas.isHardwareAccelerated())canvas.drawRenderNode(node);}
                public void setAlpha(int a){}
                public void setColorFilter(ColorFilter f){}
                public int getOpacity(){return PixelFormat.TRANSLUCENT;}
            });
        }else{
            manager.getMethod("setHnMaterial",View.class,c("HnMaterial"),opt.getClass()).invoke(null,host,m,opt);
        }
        host.invalidate();
        line("G2Rect "+(nodeMode?"RenderNode":"View")+" · вызов завершён. Для изменения параметров повторите нажатие.");
    }catch(Throwable e){line("G2Rect: "+e+" "+e.getCause());}
 }
}
