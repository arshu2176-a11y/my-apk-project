package com.arshu.dragonoverlay;

import android.app.*;
import android.content.*;
import android.graphics.PixelFormat;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;

public class FireOverlayService extends Service {
    public static final String ACTION_START="com.arshu.dragonoverlay.START";
    private static final String CHANNEL="dragon_fire_overlay";
    private WindowManager wm; private FireRingView ring; private ImageView dragon;
    private View panel; private WindowManager.LayoutParams ringParams,dragonParams,panelParams;
    private boolean ringVisible=true;
    private String selected="Pulse";

    @Override public void onCreate(){
        super.onCreate(); wm=(WindowManager)getSystemService(WINDOW_SERVICE);
        createChannel(); startForeground(41,buildNotification()); addRing(); addDragon();
    }
    @Override public int onStartCommand(Intent i,int flags,int id){
        if(i!=null && "STOP".equals(i.getAction())) stopSelf();
        if(i!=null && i.hasExtra("effect")) setEffect(i.getStringExtra("effect"));
        return START_STICKY;
    }
    private int overlayType(){return Build.VERSION.SDK_INT>=26?WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY:WindowManager.LayoutParams.TYPE_PHONE;}
    private void addRing(){
        if(ring!=null)return; ring=new FireRingView(this); ring.setEffect(selected);
        ringParams=new WindowManager.LayoutParams(-1,-1,overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE|
            WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN|WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,PixelFormat.TRANSLUCENT);
        ringParams.gravity=Gravity.TOP|Gravity.START;
        try{wm.addView(ring,ringParams);}catch(Exception e){ring=null;}
    }
    private void addDragon(){
        if(dragon!=null)return; dragon=new ImageView(this); dragon.setImageResource(R.drawable.dragon_logo);
        dragon.setScaleType(ImageView.ScaleType.FIT_CENTER);
        int size=dp(76); dragonParams=new WindowManager.LayoutParams(size,size,overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
        dragonParams.gravity=Gravity.TOP|Gravity.START; dragonParams.x=dp(12); dragonParams.y=dp(160);
        dragon.setOnTouchListener(new View.OnTouchListener(){
            float dx,dy; int sx,sy;
            public boolean onTouch(View v,MotionEvent e){
                if(e.getAction()==MotionEvent.ACTION_DOWN){dx=e.getRawX();dy=e.getRawY();sx=dragonParams.x;sy=dragonParams.y;return true;}
                if(e.getAction()==MotionEvent.ACTION_MOVE){dragonParams.x=sx+(int)(e.getRawX()-dx);dragonParams.y=sy+(int)(e.getRawY()-dy);try{wm.updateViewLayout(dragon,dragonParams);}catch(Exception ignored){}return true;}
                if(e.getAction()==MotionEvent.ACTION_UP){if(Math.abs(e.getRawX()-dx)<dp(8)&&Math.abs(e.getRawY()-dy)<dp(8))togglePanel();return true;}
                return true;
            }});
        try{wm.addView(dragon,dragonParams);}catch(Exception e){dragon=null;}
    }
    private GradientDrawable bg(int color,int stroke){
        GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(16));d.setStroke(dp(1),stroke);return d;
    }
    private void togglePanel(){if(panel==null)showPanel();else hidePanel();}
    private void hidePanel(){if(panel!=null){try{wm.removeView(panel);}catch(Exception ignored){}panel=null;}}
    private void showPanel(){
        if(panel!=null)return;
        LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);box.setPadding(dp(12),dp(12),dp(12),dp(12));
        box.setBackground(bg(0xF20C1420,0xFFB47B28));
        TextView title=new TextView(this);title.setText("🐉  DRAGON FX  •  THEME");title.setTextColor(0xFFFFD36B);title.setTextSize(18);title.setPadding(dp(4),dp(4),dp(4),dp(10));box.addView(title);
        TextView sub=new TextView(this);sub.setText("Choose an animated visual effect");sub.setTextColor(0xFFB9C5D5);sub.setTextSize(12);box.addView(sub);
        ScrollView scroll=new ScrollView(this);LinearLayout list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);
        String[] names={"Lightning","Comet","Orbit","Aurora","Helix","Pulse","Rainbow","Normal"};
        String[] desc={"Electric arc glow","Moving comet beads","Orbiting energy ring","Flowing aurora glow","Double helix trails","Marching energy beads","Animated rainbow border","Clean static line"};
        for(int i=0;i<names.length;i++){
            final String name=names[i]; Button b=new Button(this);b.setAllCaps(false);
            b.setText(name+"   •   "+desc[i]+(selected.equals(name)?"   ✓":""));
            b.setTextColor(selected.equals(name)?0xFFFFD36B:Color.WHITE);
            b.setBackground(bg(selected.equals(name)?0xFF342B18:0xFF172231,selected.equals(name)?0xFFFFC34D:0xFF29394B));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(52));lp.topMargin=dp(6);list.addView(b,lp);
            b.setOnClickListener(v->{setEffect(name);hidePanel();showPanel();});
        }
        scroll.addView(list);LinearLayout.LayoutParams slp=new LinearLayout.LayoutParams(-1,dp(330));slp.topMargin=dp(8);box.addView(scroll,slp);
        Button toggle=new Button(this);toggle.setAllCaps(false);toggle.setText(ringVisible?"Hide FX":"Show FX");box.addView(toggle);
        toggle.setOnClickListener(v->{ringVisible=!ringVisible;if(ring!=null)ring.setVisibility(ringVisible?View.VISIBLE:View.GONE);toggle.setText(ringVisible?"Hide FX":"Show FX");});
        Button close=new Button(this);close.setAllCaps(false);close.setText("Close panel");box.addView(close);close.setOnClickListener(v->hidePanel());
        panel=box;panelParams=new WindowManager.LayoutParams(dp(310),dp(510),overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE|WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,PixelFormat.TRANSLUCENT);
        panelParams.gravity=Gravity.CENTER;try{wm.addView(panel,panelParams);}catch(Exception e){panel=null;}
    }
    private void setEffect(String e){selected=e;if(ring!=null)ring.setEffect(e);Toast.makeText(this,e+" FX selected",Toast.LENGTH_SHORT).show();}
    private Notification buildNotification(){
        Intent stop=new Intent(this,FireOverlayService.class);stop.setAction("STOP");int f=PendingIntent.FLAG_UPDATE_CURRENT;if(Build.VERSION.SDK_INT>=23)f|=PendingIntent.FLAG_IMMUTABLE;
        PendingIntent pi=PendingIntent.getService(this,1,stop,f);
        Notification.Builder b=Build.VERSION.SDK_INT>=26?new Notification.Builder(this,CHANNEL):new Notification.Builder(this);
        return b.setSmallIcon(R.drawable.dragon_logo).setContentTitle("Dragon FX is running").setContentText("Tap STOP to close the visual overlay").setOngoing(true).addAction(new Notification.Action.Builder(null,"STOP",pi).build()).build();
    }
    private void createChannel(){if(Build.VERSION.SDK_INT>=26){NotificationChannel c=new NotificationChannel(CHANNEL,"Dragon FX Overlay",NotificationManager.IMPORTANCE_LOW);((NotificationManager)getSystemService(NOTIFICATION_SERVICE)).createNotificationChannel(c);}}
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    @Override public void onDestroy(){hidePanel();if(wm!=null){if(ring!=null)try{wm.removeView(ring);}catch(Exception ignored){}if(dragon!=null)try{wm.removeView(dragon);}catch(Exception ignored){}}ring=null;dragon=null;super.onDestroy();}
    @Override public IBinder onBind(Intent i){return null;}
}
