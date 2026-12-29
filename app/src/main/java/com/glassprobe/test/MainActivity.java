package com.glassprobe.test;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.*;
import android.provider.*;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.util.*;

public class MainActivity extends Activity {
    Scene s;
    Icons icons;
    Desktop desktop;
    SharedPreferences prefs;
    boolean settings;
    int dp(float v){return Math.round(getResources().getDisplayMetrics().density*v);}
    void toast(String text){Toast.makeText(this,text,Toast.LENGTH_LONG).show();}
    public void onCreate(Bundle saved){
        super.onCreate(saved);
        s=new Scene(this);icons=new Icons(this);prefs=s.prefs;
        getWindow().setStatusBarColor(Color.TRANSPARENT);
        getWindow().setNavigationBarColor(Color.TRANSPARENT);
        getWindow().setDecorFitsSystemWindows(false);
        showHome();
        if(s.error!=null)toast(s.error);
    }
    TextView text(String title,int size){
        TextView t=new TextView(this);
        t.setText(title);t.setTextColor(Color.WHITE);t.setTextSize(size);
        t.setPadding(dp(6),dp(10),dp(6),dp(10));return t;
    }
    TextView action(String label,Runnable fn){
        TextView t=text(label,15);
        t.setGravity(Gravity.CENTER);t.setMinHeight(dp(48));
        GradientDrawable pill=new GradientDrawable();
        pill.setCornerRadius(dp(26));pill.setColor(0x99242a46);
        pill.setStroke(dp(1),0x45ffffff);t.setBackground(pill);
        t.setOnClickListener(v->fn.run());return t;
    }
    void showHome(){
        settings=false;
        FrameLayout root=new FrameLayout(this);
        desktop=new Desktop();
        root.addView(desktop);
        LinearLayout bar=new LinearLayout(this);
        bar.setGravity(Gravity.CENTER);
        bar.addView(action("Настроить",this::options),new LinearLayout.LayoutParams(0,-2,1));
        bar.addView(new View(this),dp(8),1);
        bar.addView(action("На рабочий стол",this::install),new LinearLayout.LayoutParams(0,-2,1.35f));
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM);
        lp.setMargins(dp(18),0,dp(18),dp(20));
        root.addView(bar,lp);
        bar.setOnApplyWindowInsetsListener((v,in)->{
            v.setPadding(0,0,0,in.getInsets(WindowInsets.Type.systemBars()).bottom);return in;
        });
        setContentView(root);
    }
    class Desktop extends View {
        final Paint label=new Paint(3);
        int drag=-1;float startX,startY,dx,dy;
        boolean moved,held;
        final Runnable hold=()->{if(drag>=0&&!moved){held=true;performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);menu(drag);}};
        Desktop(){
            super(MainActivity.this);
            label.setTextAlign(Paint.Align.CENTER);label.setTextSize(dp(12));label.setColor(-1);
            label.setShadowLayer(dp(4),0,dp(1),0xcc000000);
        }
        protected void onSizeChanged(int w,int h,int a,int b){s.resize(w,h);}
        protected void onDraw(Canvas c){
            s.draw(c,0,drag<0?0:s.x[drag]/s.w*2-1);
            for(int i=0;i<Scene.COUNT;i++){
                if(!s.enabled(i))continue;
                icons.paint(c,i,s.x[i],s.y[i],s.r*1.15f);
                if(prefs.getBoolean("labels",true))c.drawText(name(i),s.x[i],s.y[i]+s.r+dp(16),label);
            }
            if(!prefs.getBoolean("tip",false))c.drawText("Перетащите значок или удерживайте для выбора",s.w/2f,s.h*.79f,label);
        }
        public boolean onTouchEvent(MotionEvent e){
            float x=e.getX(),y=e.getY();
            if(e.getActionMasked()==MotionEvent.ACTION_DOWN){
                drag=-1;
                for(int i=Scene.COUNT-1;i>=0;i--)if(s.enabled(i)&&Math.abs(x-s.x[i])<=s.r&&Math.abs(y-s.y[i])<=s.r){drag=i;break;}
                if(drag<0)return false;
                startX=x;startY=y;dx=s.x[drag]-x;dy=s.y[drag]-y;
                moved=held=false;postDelayed(hold,ViewConfiguration.getLongPressTimeout());return true;
            }
            if(drag<0)return false;
            if(e.getActionMasked()==MotionEvent.ACTION_MOVE&&!held){
                if(Math.hypot(x-startX,y-startY)>dp(5))moved=true;
                if(moved){
                    removeCallbacks(hold);
                    s.x[drag]=s.bound(x+dx,s.w);s.y[drag]=s.bound(y+dy,s.h);invalidate();
                }
            }
            if(e.getActionMasked()==MotionEvent.ACTION_UP||e.getActionMasked()==MotionEvent.ACTION_CANCEL){
                removeCallbacks(hold);
                int i=drag;drag=-1;
                if(e.getActionMasked()==MotionEvent.ACTION_CANCEL)s.resize(s.w,s.h);
                else if(moved)prefs.edit().putFloat("x"+i,s.x[i]/s.w).putFloat("y"+i,s.y[i]/s.h).putBoolean("tip",true).apply();
                else if(!held)launch(i);
                invalidate();
            }
            return true;
        }
    }
    String name(int i){return prefs.getString("name"+i,Icons.labels[i]);}
    Intent target(int i){
        String pkg=prefs.getString("pkg"+i,null);
        if(pkg!=null)return getPackageManager().getLaunchIntentForPackage(pkg);
        switch(i){
            case 0:return new Intent(Intent.ACTION_DIAL);
            case 1:return new Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA);
            case 2:return new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MESSAGING);
            case 3:return new Intent(Settings.ACTION_SETTINGS);
            case 4:return new Intent(Intent.ACTION_VIEW,Uri.parse("https://www.google.com"));
            case 5:return new Intent(Intent.ACTION_VIEW,MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            case 6:return new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_EMAIL);
            case 7:return new Intent(Intent.ACTION_VIEW,Uri.parse("geo:0,0"));
            case 8:return new Intent(AlarmClock.ACTION_SHOW_ALARMS);
            case 9:return new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALENDAR);
            case 10:return new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MUSIC);
            default:return new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_FILES);
        }
    }
    void launch(int i){
        try{Intent intent=target(i);if(intent==null)choose(i);else startActivity(intent);}
        catch(RuntimeException e){choose(i);}
    }
    void choose(int i){
        PackageManager pm=getPackageManager();
        List<ResolveInfo> apps=new ArrayList<>(pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0));
        apps.sort(new ResolveInfo.DisplayNameComparator(pm));
        String[] list=new String[apps.size()];
        for(int j=0;j<list.length;j++)list[j]=apps.get(j).loadLabel(pm).toString();
        new AlertDialog.Builder(this).setTitle("Приложение для значка").setItems(list,(dialog,j)->{
            prefs.edit().putString("pkg"+i,apps.get(j).activityInfo.packageName).putString("name"+i,list[j]).apply();
            desktop.invalidate();if(settings)options();
        }).show();
    }
    void menu(int i){
        new AlertDialog.Builder(this).setTitle(name(i)).setItems(new String[]{"Выбрать приложение","Закрепить ярлык","Скрыть линзу"},(d,k)->{
            if(k==0)choose(i);
            if(k==1)pin(i);
            if(k==2){prefs.edit().putBoolean("show"+i,false).apply();desktop.invalidate();}
        }).show();
    }
    void pin(int i){
        ShortcutManager sm=getSystemService(ShortcutManager.class);
        if(!sm.isRequestPinShortcutSupported()){toast("Лаунчер не поддерживает закрепление");return;}
        Intent intent=target(i);
        if(intent==null){choose(i);return;}
        Bitmap mark=Bitmap.createBitmap(192,192,Bitmap.Config.ARGB_8888);
        icons.paint(new Canvas(mark),i,96,96,121);
        try{
            ShortcutInfo info=new ShortcutInfo.Builder(this,"glass"+i).setShortLabel(name(i))
                .setIntent(intent).setIcon(Icon.createWithBitmap(mark)).build();
            if(!sm.requestPinShortcut(info,null))toast("Лаунчер отклонил запрос");
        }catch(RuntimeException ex){toast("Выберите приложение для ярлыка");choose(i);}
    }
    void install(){
        new AlertDialog.Builder(this).setTitle("Стекло на рабочем столе")
            .setMessage("1. Установите живые обои.\n\n2. Совместите линзы со значками, перетаскивая их в редакторе.\n\n3. Для белых символов удерживайте значок здесь и выберите «Закрепить ярлык».\n\nMagicOS может добавить фон и метку ярлыка. Обои не видят перемещения значков и отображают одну раскладку на всех страницах.")
            .setPositiveButton("Установить обои",(d,k)->{
                try{startActivity(new Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).putExtra(WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,new ComponentName(this,GlassWallpaper.class)));}
                catch(RuntimeException ex){try{startActivity(new Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER));}catch(RuntimeException err){toast("Выберите Glass Probe в системном меню живых обоев");}}
            }).setNegativeButton("Закрыть",null).show();
    }
    void add(LinearLayout l,String label,Runnable fn){
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(9);l.addView(action(label,fn),lp);
    }
    void reset(SharedPreferences.Editor edit){
        for(int i=0;i<Scene.COUNT;i++)edit.remove("x"+i).remove("y"+i);
        edit.apply();
    }
    void options(){
        if(desktop!=null)desktop.removeCallbacks(desktop.hold);
        settings=true;
        ScrollView sc=new ScrollView(this);sc.setBackgroundColor(0xff101326);
        LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(20),dp(46),dp(20),dp(54));sc.addView(l);
        add(l,"Готово",this::showHome);
        l.addView(text("Стекло  /  0.6",30));
        add(l,"Выбрать фото",()->startActivityForResult(new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("image/*"),7));
        add(l,"Вернуть встроенные обои",()->prefs.edit().remove("image").apply());
        for(int j=0;j<Scene.names.length;j++){
            final int i=j;
            if(i==7)l.addView(text("Сетка",24));
            if(i==8)l.addView(text("Изменение сетки сбрасывает ручные позиции.",13));
            TextView title=text(Scene.names[i]+"   "+s.value(i),16);l.addView(title);
            SeekBar b=new SeekBar(this);b.setMax(Scene.max[i]);b.setMin(Scene.min[i]);b.setProgress(s.value(i));
            b.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){
                public void onProgressChanged(SeekBar b,int v,boolean user){
                    if(!user)return;
                    title.setText(Scene.names[i]+"   "+v);
                    SharedPreferences.Editor edit=prefs.edit().putInt("v"+i,v);
                    if(i>=8)reset(edit);else edit.apply();
                }
                public void onStartTrackingTouch(SeekBar b){}
                public void onStopTrackingTouch(SeekBar b){}
            });
            l.addView(b,-1,dp(36));
        }
        add(l,"Сбросить позиции",()->reset(prefs.edit()));
        CheckBox flow=new CheckBox(this);flow.setText("Плавное движение обоев");flow.setChecked(prefs.getBoolean("flow",true));
        flow.setOnCheckedChangeListener((v,checked)->prefs.edit().putBoolean("flow",checked).apply());l.addView(flow);
        l.addView(text("Видимые линзы",24));
        for(int j=-1;j<Scene.COUNT;j++){
            final int i=j;
            CheckBox box=new CheckBox(this);box.setText(i<0?"Подписи в редакторе":name(i));box.setChecked(i<0?prefs.getBoolean("labels",true):s.enabled(i));
            box.setOnCheckedChangeListener((v,checked)->prefs.edit().putBoolean(i<0?"labels":"show"+i,checked).apply());l.addView(box);
        }
        add(l,"Диагностика HONOR",()->startActivity(new Intent(this,Diagnostics.class)));
        if(s.error!=null)l.addView(text(s.error,13));
        add(l,"Вернуться на рабочий стол",this::showHome);
        setContentView(sc);
    }
    public void onBackPressed(){if(settings)showHome();else super.onBackPressed();}
    protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request!=7||result!=RESULT_OK||data==null||data.getData()==null)return;
        Uri uri=data.getData();
        new Thread(()->{
            try{
                Bitmap bitmap=ImageDecoder.decodeBitmap(ImageDecoder.createSource(getContentResolver(),uri),(decoder,info,src)->{
                    decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                    int w=info.getSize().getWidth(),h=info.getSize().getHeight();
                    float scale=Math.min(1f,2560f/Math.max(w,h));
                    decoder.setTargetSize(Math.max(1,(int)(w*scale)),Math.max(1,(int)(h*scale)));
                });
                File temp=File.createTempFile("wall",".tmp",getFilesDir());
                try(FileOutputStream out=new FileOutputStream(temp)){
                    if(!bitmap.compress(Bitmap.CompressFormat.JPEG,96,out))throw new IOException();
                }
                if(!temp.renameTo(new File(getFilesDir(),"photo.jpg")))throw new IOException();
                prefs.edit().putLong("image",System.currentTimeMillis()).apply();
                runOnUiThread(()->{if(!isDestroyed())showHome();});
            }catch(Exception e){runOnUiThread(()->toast("Не удалось прочитать фото"));}
        }).start();
    }
}
