package gg.kvas.client.gui;

import net.minecraft.client.gui.DrawContext;
import java.util.Random;

public final class Wireframe {
    private static final int COUNT=48;
    private final float[] x=new float[COUNT], y=new float[COUNT], vx=new float[COUNT], vy=new float[COUNT], phase=new float[COUNT];
    private boolean seeded; private int width,height; private float time;
    public void draw(DrawContext c,int w,int h,float dt) {
        if(w<=0||h<=0)return;
        if(!seeded||w!=width||h!=height) seed(w,h);
        width=w;height=h;time+=dt;
        for(int i=0;i<COUNT;i++){x[i]+=vx[i]*dt;y[i]+=vy[i]*dt;if(x[i]<0)x[i]+=w;else if(x[i]>w)x[i]-=w;if(y[i]<0)y[i]+=h;else if(y[i]>h)y[i]-=h;}
        for(int i=0;i<COUNT;i++)for(int j=i+1;j<COUNT;j++){
            float dx=x[j]-x[i],dy=y[j]-y[i],d=(float)Math.sqrt(dx*dx+dy*dy);
            if(d<112){float pulse=.72f+.28f*(float)Math.sin(time*1.6f+phase[i]+phase[j]);int a=(int)(34*(1-d/112)*pulse);line(c,x[i],y[i],x[j],y[j],(a<<24)|0xFFFFFF);}
        }
        for(int i=0;i<COUNT;i++){int a=(int)(42+25*(.5+.5*Math.sin(time*1.8f+phase[i])));int px=Math.round(x[i]),py=Math.round(y[i]);c.fill(px-1,py-1,px+2,py+2,(a<<24)|0xFFFFFF);}
    }
    private void seed(int w,int h){seeded=true;Random r=new Random(7319);for(int i=0;i<COUNT;i++){x[i]=r.nextFloat()*w;y[i]=r.nextFloat()*h;double a=r.nextDouble()*Math.PI*2;float s=5+r.nextFloat()*13;vx[i]=(float)Math.cos(a)*s;vy[i]=(float)Math.sin(a)*s;phase[i]=r.nextFloat()*6.28f;}}
    private static void line(DrawContext c,float x0,float y0,float x1,float y1,int color){int n=Math.max(1,(int)(Math.max(Math.abs(x1-x0),Math.abs(y1-y0))/5));for(int i=0;i<=n;i++){int x=Math.round(x0+(x1-x0)*i/n),y=Math.round(y0+(y1-y0)*i/n);c.fill(x,y,x+1,y+1,color);}}
}