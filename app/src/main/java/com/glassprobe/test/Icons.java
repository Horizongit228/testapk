package com.glassprobe.test;

import android.graphics.*;
import android.graphics.drawable.Drawable;

final class Icons {
    static final String[] labels={"Телефон","Камера","Сообщения","Настройки","Браузер","Галерея","Почта","Карты","Часы","Календарь","Музыка","Файлы"};

    final Drawable[] shapes=new Drawable[12];
    Icons(android.content.Context c){
        int[] ids={R.drawable.symbol0,R.drawable.symbol1,R.drawable.symbol2,R.drawable.symbol3,R.drawable.symbol4,R.drawable.symbol5,R.drawable.symbol6,R.drawable.symbol7,R.drawable.symbol8,R.drawable.symbol9,R.drawable.symbol10,R.drawable.symbol11};
        for(int i=0;i<12;i++)shapes[i]=c.getDrawable(ids[i]);
    }
    void paint(Canvas c,int i,float x,float y,float size){
        int r=Math.round(size/2);
        c.save();c.translate(x,y);
        shapes[i].setBounds(-r,-r,r,r);
        shapes[i].draw(c);c.restore();
    }
}
