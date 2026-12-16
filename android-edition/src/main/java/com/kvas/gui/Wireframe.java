package com.kvas.gui;
import net.minecraft.client.gui.DrawContext;
import java.util.Random;
public final class Wireframe {
 private static final int N=56; private final float[] x=new float[N],y=new float[N],vx=new float[N],vy=new float[N],z=new float[N],p=new float[N]; private boolean seeded; private int w,h; private float time;
 public void draw(DrawContext c,int width,int height,float dt){if(width<=0||height<=0)return;if(!seeded||width!=w||height!=h)seed(width,height);w=width;h=height;time+=dt;
 for(int i=0;i<N;i++){x[i]+=vx[i]*z[i]*dt;y[i]+=vy[i]*z[i]*dt;if(x[i]<-16)x[i]+=w+32;else if(x[i]>w+16)x[i]-=w+32;if(y[i]<-16)y[i]+=h+32;else if(y[i]>h+16)y[i]-=h+32;}
 for(int i=0;i<N;i++)for(int j=i+1;j<N;j++){float dx=x[j]-x[i],dy=y[j]-y[i],d=(float)Math.sqrt(dx*dx+dy*dy);if(d>160)continue;float pulse=.75f+.25f*(float)Math.sin(time*1.4+p[i]+p[j]);float a=(.08f+.20f*(1-d/160))*pulse*(.45f+.55f*Math.min(z[i],z[j]));line(c,x[i],y[i],x[j],y[j],RoundedDraw.withAlpha(-1,a));}
 for(int i=0;i<N;i++){float a=(.20f+.35f*z[i])*(.85f+.15f*(float)Math.sin(time*2+p[i]));int r=z[i]>.7f?2:1,px=Math.round(x[i]),py=Math.round(y[i]);c.fill(px-r,py-r,px+r+1,py+r+1,RoundedDraw.withAlpha(-1,a));}}
 private void seed(int W,int H){seeded=true;Random r=new Random(7);for(int i=0;i<N;i++){x[i]=r.nextFloat()*W;y[i]=r.nextFloat()*H;z[i]=.35f+r.nextFloat()*.65f;float a=r.nextFloat()*(float)(Math.PI*2),s=6+r.nextFloat()*16;vx[i]=(float)Math.cos(a)*s;vy[i]=(float)Math.sin(a)*s;p[i]=r.nextFloat()*(float)(Math.PI*2);}}
 private static void line(DrawContext c,float x0,float y0,float x1,float y1,int color){float dx=x1-x0,dy=y1-y0;int n=Math.max(1,(int)(Math.max(Math.abs(dx),Math.abs(dy))/5));for(int k=0;k<=n;k++){int x=Math.round(x0+dx*k/n),y=Math.round(y0+dy*k/n);c.fill(x,y,x+1,y+1,color);}}
}