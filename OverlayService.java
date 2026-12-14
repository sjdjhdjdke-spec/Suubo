package com.carrom.ai.overlay;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;

public class OverlayService extends Service {
    WindowManager wm; View panel; WindowManager.LayoutParams params; int angle=0, power=50; boolean compact=false;
    @Override public void onCreate() {
        super.onCreate(); startForeground(41, notification());
        wm=(WindowManager)getSystemService(WINDOW_SERVICE); buildPanel();
    }
    Notification notification() {
        String channel="carrom_overlay";
        if(Build.VERSION.SDK_INT>=26){ NotificationChannel c=new NotificationChannel(channel,"Carrom AI Overlay",NotificationManager.IMPORTANCE_LOW); ((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c); }
        return new Notification.Builder(this,channel).setContentTitle("Carrom AI panel active").setContentText("Manual guidance overlay is running").setSmallIcon(android.R.drawable.ic_menu_compass).build();
    }
    GradientDrawable bg(int color) { GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(22); d.setStroke(2,0xffef3434); return d; }
    TextView text(String s,int size) { TextView t=new TextView(this); t.setText(s); t.setTextColor(0xffffffff); t.setTextSize(size); t.setPadding(8,7,8,7); return t; }
    Button btn(String s) { Button b=new Button(this); b.setText(s); b.setTextSize(11); b.setTextColor(-1); b.setAllCaps(false); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xffa91220)); return b; }
    void buildPanel() {
        LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(10,8,10,8); box.setBackground(bg(0xee111111));
        LinearLayout head=new LinearLayout(this); head.setGravity(Gravity.CENTER_VERTICAL);
        TextView title=text("CARROM AI",16); title.setTypeface(null,1); head.addView(title,new LinearLayout.LayoutParams(0,-2,1));
        Button fold=btn("—"); head.addView(fold); Button close=btn("×"); head.addView(close); box.addView(head);
        TextView angleText=text("Angle: 0°",14); box.addView(angleText);
        LinearLayout arow=new LinearLayout(this); Button minus=btn("− 5°"), plus=btn("+ 5°"); arow.addView(minus,new LinearLayout.LayoutParams(0,-2,1)); arow.addView(plus,new LinearLayout.LayoutParams(0,-2,1)); box.addView(arow);
        TextView powerText=text("Power: 50%",14); box.addView(powerText);
        SeekBar seek=new SeekBar(this); seek.setMax(100); seek.setProgress(50); box.addView(seek);
        AimView aim=new AimView(this); box.addView(aim,new LinearLayout.LayoutParams(-1,100));
        TextView hint=text("Manual guide only • No auto-shoot",10); hint.setTextColor(0xffffaaaa); box.addView(hint);
        minus.setOnClickListener(v->{angle=Math.max(-90,angle-5);angleText.setText("Angle: "+angle+"°");aim.invalidate();});
        plus.setOnClickListener(v->{angle=Math.min(90,angle+5);angleText.setText("Angle: "+angle+"°");aim.invalidate();});
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener(){public void onProgressChanged(SeekBar s,int p,boolean u){power=p;powerText.setText("Power: "+p+"%");} public void onStartTrackingTouch(SeekBar s){} public void onStopTrackingTouch(SeekBar s){}});
        fold.setOnClickListener(v->{compact=!compact; angleText.setVisibility(compact?View.GONE:View.VISIBLE); arow.setVisibility(compact?View.GONE:View.VISIBLE); powerText.setVisibility(compact?View.GONE:View.VISIBLE); seek.setVisibility(compact?View.GONE:View.VISIBLE); aim.setVisibility(compact?View.GONE:View.VISIBLE); hint.setVisibility(compact?View.GONE:View.VISIBLE); fold.setText(compact?"+":"—");});
        close.setOnClickListener(v->stopSelf());
        panel=box;
        params=new WindowManager.LayoutParams(dp(240),WindowManager.LayoutParams.WRAP_CONTENT,Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE,WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
        params.gravity=Gravity.TOP|Gravity.RIGHT; params.x=12; params.y=140;
        box.setOnTouchListener(new View.OnTouchListener(){int sx,sy,wx,wy; public boolean onTouch(View v,android.view.MotionEvent e){if(e.getAction()==0){sx=(int)e.getRawX();sy=(int)e.getRawY();wx=params.x;wy=params.y;return false;} if(e.getAction()==2){params.x=wx+(sx-(int)e.getRawX());params.y=wy+((int)e.getRawY()-sy);wm.updateViewLayout(panel,params);return true;}return false;}});
        wm.addView(panel,params);
    }
    int dp(int n){return (int)(n*getResources().getDisplayMetrics().density);}
    class AimView extends View {
        Paint p=new Paint(3);
        AimView(Context c){super(c);}
        protected void onDraw(Canvas c){super.onDraw(c); float w=getWidth(),h=getHeight(); p.setColor(0xff333333);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);c.drawRoundRect(3,3,w-3,h-3,12,12,p); p.setColor(0xffeeeeee);p.setStrokeWidth(5);c.drawCircle(w*.22f,h*.5f,9,p);p.setColor(0xffff4040);p.setStrokeWidth(3);double r=Math.toRadians(angle);float x=(float)(w*.22f+Math.cos(r)*w*.62f);float y=(float)(h*.5f-Math.sin(r)*h*.38f);c.drawLine(w*.22f,h*.5f,x,y,p);p.setStyle(Paint.Style.FILL);c.drawCircle(x,y,5,p);}
    }
    @Override public int onStartCommand(Intent i,int f,int id){return START_STICKY;}
    @Override public void onDestroy(){if(panel!=null)try{wm.removeView(panel);}catch(Exception ignored){} super.onDestroy();}
    @Override public IBinder onBind(Intent i){return null;}
}