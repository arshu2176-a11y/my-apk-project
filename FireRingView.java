package com.arshu.dragonoverlay;

import android.content.Context;
import android.graphics.*;
import android.view.View;
import android.view.animation.AnimationUtils;

public class FireRingView extends View {
    public static final String[] EFFECTS = {"Lightning","Comet","Orbit","Aurora","Helix","Pulse","Rainbow","Normal"};
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF r = new RectF();
    private final float density;
    private long start = AnimationUtils.currentAnimationTimeMillis();
    private String effect = "Pulse";

    public FireRingView(Context c) {
        super(c);
        density = getResources().getDisplayMetrics().density;
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }
    public void setEffect(String name) { effect = name == null ? "Pulse" : name; invalidate(); }
    public String getEffect() { return effect; }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        float w=getWidth(), h=getHeight();
        if(w<=0 || h<=0) return;
        float t=(AnimationUtils.currentAnimationTimeMillis()-start)/1000f;
        float pad=13*density;
        r.set(pad,pad,w-pad,h-pad);
        float rad=42*density;
        if ("Normal".equals(effect)) {
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2.5f*density);
            p.setColor(0xFFB8C2D8); p.setShader(null); p.clearShadowLayer();
            c.drawRoundRect(r,rad,rad,p);
        } else if ("Rainbow".equals(effect)) {
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(9*density);
            p.setShader(new SweepGradient(w/2,h/2,new int[]{Color.RED,0xFFFFD600,Color.GREEN,Color.CYAN,Color.BLUE,0xFFFF00CC,Color.RED},null));
            p.setShadowLayer(12*density,0,0,0xFF8C42FF);
            c.drawRoundRect(r,rad,rad,p); p.setShader(null); p.clearShadowLayer();
        } else {
            int color = "Aurora".equals(effect)?0xFF28F0B5:("Lightning".equals(effect)?0xFF65E8FF:0xFFFF6A18);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(14*density);
            p.setColor(color); p.setAlpha(65); p.setShadowLayer(20*density,0,0,color);
            c.drawRoundRect(r,rad,rad,p);
            p.setStrokeWidth(3*density); p.setAlpha(255); p.setShadowLayer(7*density,0,0,color);
            c.drawRoundRect(r,rad,rad,p); p.clearShadowLayer();
            p.setStyle(Paint.Style.FILL);
            if ("Pulse".equals(effect)) drawPulse(c,t,color);
            else if ("Comet".equals(effect)) drawComet(c,t,color);
            else if ("Orbit".equals(effect)) drawOrbit(c,t,color);
            else if ("Helix".equals(effect)) drawHelix(c,t,color);
            else if ("Aurora".equals(effect)) drawAurora(c,t);
            else if ("Lightning".equals(effect)) drawLightning(c,t);
        }
        postInvalidateOnAnimation();
    }
    private void drawPulse(Canvas c,float t,int color) {
        for(int i=0;i<28;i++){
            float a=((i/28f)+(t*.22f))%1f;
            float[] q=point(a); float glow=.45f+.55f*(float)Math.abs(Math.sin(t*5+i));
            p.setColor(i%3==0?0xFFB5FFE7:color); p.setAlpha((int)(235*glow));
            c.drawCircle(q[0],q[1],(2.1f+(i%3)*.55f)*density,p);
        }
    }
    private void drawComet(Canvas c,float t,int color) {
        float a=(t*.18f)%1f;
        for(int i=12;i>=0;i--){
            float[] q=point((a-i*.012f+1)%1f);
            p.setColor(color); p.setAlpha(255-i*17);
            c.drawCircle(q[0],q[1],(5-i*.28f)*density,p);
        }
    }
    private void drawOrbit(Canvas c,float t,int color) {
        float x=(float)(getWidth()/2+Math.cos(t*1.4)*getWidth()*.30);
        float y=(float)(getHeight()/2+Math.sin(t*1.4)*getHeight()*.30);
        p.setColor(color); p.setAlpha(210); c.drawCircle(x,y,8*density,p);
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(2*density);
        c.drawCircle(getWidth()/2f,getHeight()/2f,Math.min(getWidth(),getHeight())*.18f,p);
        p.setStyle(Paint.Style.FILL);
    }
    private void drawHelix(Canvas c,float t,int color) {
        for(int i=0;i<2;i++){
            float a=(t*.22f+i*.5f)%1f; float[] q=point(a);
            p.setColor(i==0?color:0xFFFF4FCB); c.drawCircle(q[0],q[1],5*density,p);
        }
    }
    private void drawAurora(Canvas c,float t) {
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(5*density);
        p.setShader(new SweepGradient(getWidth()/2,getHeight()/2,new int[]{0x0033FFAA,0xFF23E8A4,0xFF55B7FF,0x0033FFAA},null));
        c.drawRoundRect(r,42*density,42*density,p); p.setShader(null); p.setStyle(Paint.Style.FILL);
    }
    private void drawLightning(Canvas c,float t) {
        p.setColor(0xFFB7F7FF); p.setStrokeWidth(3*density); p.setStyle(Paint.Style.STROKE);
        Path path=new Path(); float x=getWidth()*.5f, y=18*density;
        path.moveTo(x,y); path.lineTo(x-13*density,y+16*density); path.lineTo(x+4*density,y+24*density);
        path.lineTo(x-8*density,y+42*density); c.drawPath(path,p); p.setStyle(Paint.Style.FILL);
    }
    private float[] point(float a) {
        float rad=42*density, top=r.width()-2*rad, side=r.height()-2*rad;
        float arc=(float)(Math.PI*rad/2), total=2*(top+side)+4*arc, d=(a%1f)*total;
        if(d<top)return new float[]{r.left+rad+d,r.top}; d-=top;
        if(d<arc){double z=-Math.PI/2+d/rad;return new float[]{(float)(r.right-rad+rad*Math.cos(z)),(float)(r.top+rad+rad*Math.sin(z))};}d-=arc;
        if(d<side)return new float[]{r.right,r.top+rad+d};d-=side;
        if(d<arc){double z=d/rad;return new float[]{(float)(r.right-rad+rad*Math.cos(z)),(float)(r.bottom-rad+rad*Math.sin(z))};}d-=arc;
        if(d<top)return new float[]{r.right-rad-d,r.bottom};d-=top;
        if(d<arc){double z=Math.PI/2+d/rad;return new float[]{(float)(r.left+rad+rad*Math.cos(z)),(float)(r.bottom-rad+rad*Math.sin(z))};}d-=arc;
        if(d<side)return new float[]{r.left,r.bottom-rad-d};d-=side;
        double z=Math.PI+d/rad;return new float[]{(float)(r.left+rad+rad*Math.cos(z)),(float)(r.top+rad+rad*Math.sin(z))};
    }
}
