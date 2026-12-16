package gg.kvas.client.gui;

import net.minecraft.client.gui.DrawContext;

public final class RoundedDraw {
    private RoundedDraw() {}
    public static int alpha(int color, float a) {
        return ((int)(((color >>> 24) & 255) * Math.max(0, Math.min(1, a))) << 24) | (color & 0xFFFFFF);
    }
    public static int mix(int a, int b, float t) {
        t = Math.max(0, Math.min(1, t));
        int aa=(a>>>24)&255, ar=(a>>>16)&255, ag=(a>>>8)&255, ab=a&255;
        int ba=(b>>>24)&255, br=(b>>>16)&255, bg=(b>>>8)&255, bb=b&255;
        return ((int)(aa+(ba-aa)*t)<<24)|((int)(ar+(br-ar)*t)<<16)|((int)(ag+(bg-ag)*t)<<8)|(int)(ab+(bb-ab)*t);
    }
    public static void rect(DrawContext c,int x,int y,int w,int h,int r,int color) {
        if(w<=0||h<=0)return; r=Math.max(0,Math.min(r,Math.min(w,h)/2));
        c.fill(x+r,y,x+w-r,y+h,color);
        if(r==0)return;
        c.fill(x,y+r,x+r,y+h-r,color); c.fill(x+w-r,y+r,x+w,y+h-r,color);
        for(int i=0;i<r;i++){ double d=r-i-.5; int inset=r-(int)Math.round(Math.sqrt(Math.max(0,r*r-d*d)));
            c.fill(x+inset,y+i,x+w-inset,y+i+1,color);
            c.fill(x+inset,y+h-1-i,x+w-inset,y+h-i,color);
        }
    }
}