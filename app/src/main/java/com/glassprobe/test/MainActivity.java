package com.glassprobe.test;
import android.app.*; import android.os.*; import android.content.*; import android.graphics.*; import android.graphics.drawable.*; import android.view.*; import android.widget.*;
public class MainActivity extends Activity {
 String p="com.hihonor.android.graphics.material."; TextView report,glass; StringBuilder log=new StringBuilder();
 void line(String s){log.append(s).append("\n");report.setText(log.toString());}
 Class<?> c(String n)throws Exception{return Class.forName(p+n);}
 Object make(String n)throws Exception{return c(n).getConstructor().newInstance();}
 void call(Object o,String n,Class<?> t,Object v)throws Exception{o.getClass().getMethod(n,t).invoke(o,v);}
 public void onCreate(Bundle b){super.onCreate(b); ScrollView sc=new ScrollView(this); LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(24,24,24,24);sc.addView(l);setContentView(sc);
 TextView title=new TextView(this);title.setText("Glass Probe 0.1");title.setTextSize(28);l.addView(title);
 android.widget.FrameLayout scene=new FrameLayout(this);scene.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff3949ab,0xffec407a,0xffffb74d}));l.addView(scene,new LinearLayout.LayoutParams(-1,240));
 glass=new TextView(this);glass.setText("GLASS");glass.setTextSize(24);glass.setTextColor(-1);glass.setGravity(17);FrameLayout.LayoutParams fp=new FrameLayout.LayoutParams(200,140,17);scene.addView(glass,fp);
 Button run=new Button(this);run.setText("Запустить диагностику");l.addView(run);Button copy=new Button(this);copy.setText("Копировать отчёт");l.addView(copy);report=new TextView(this);report.setTextIsSelectable(true);l.addView(report);
 run.setOnClickListener(v->probe());copy.setOnClickListener(v->{((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Glass Probe",log.toString()));Toast.makeText(this,"Скопировано",0).show();});}
 void probe(){log.setLength(0);line(Build.MANUFACTURER+" "+Build.MODEL+" Android "+Build.VERSION.RELEASE+" SDK "+Build.VERSION.SDK_INT);line(Build.DISPLAY);
 for(String n:new String[]{"HnMaterialManager","HnLiquidGlassMaterial","HnMaterialOpt","atomiceffect.BlurParamEx","atomiceffect.GlassParamEx","atomiceffect.ShapeParamEx"}){try{c(n);line(n+": найден");}catch(Throwable e){line(n+": "+e);}}
 try{Class.forName("android.graphics.material.LiquidGlassMaterial");line("Android LiquidGlassMaterial: найден");}catch(Throwable e){line("Android LiquidGlassMaterial: "+e);}
 try{if(Build.VERSION.SDK_INT>=33){new RuntimeShader("half4 main(float2 p){return half4(1,0,0,1);}");line("AGSL: компиляция успешна");}else line("AGSL: SDK < 33");}catch(Throwable e){line("AGSL: "+e);}
 try{line("Cross-window blur: "+getSystemService(WindowManager.class).isCrossWindowBlurEnabled());}catch(Throwable e){line("Blur: "+e);}
 try{Object m=make("HnLiquidGlassMaterial"),opt=make("HnMaterialOpt"),blur=make("atomiceffect.BlurParamEx");call(blur,"setRadius",float.class,20f);call(blur,"setScale",float.class,.25f);call(m,"setBlurParamEx",c("atomiceffect.BlurParamEx"),blur);call(opt,"setLayerBackdrop",boolean.class,true);c("HnMaterialManager").getMethod("setHnMaterial",View.class,c("HnMaterial"),c("HnMaterialOpt")).invoke(null,glass,m,opt);glass.invalidate();line("Нативный материал: вызов успешен. Проверьте визуально; это не доказательство преломления.");}catch(Throwable e){line("Нативный материал: "+e+" причина: "+e.getCause());}
 line("Лаунчер: не модифицируется. Импорт темы не тестируется.");}
}