package com.kvas.gui;
import net.minecraft.client.gui.DrawContext;
public final class RoundedDraw {
 private RoundedDraw(){}
 public static int withAlpha(int c,float a){int al=(int)(((c>>>24)&255)*Math.max(0,Math.min(1,a)));return(al<<24)|(c&0xffffff);}
 public static int lerpColor(int a,int b,float t){int r=(int)(((a>>16)&255)+(((b>>16)&255)-((a>>16)&255))*t),g=(int)(((a>>8)&255)+(((b>>8)&255)-((a>>8)&255))*t),bl=(int)((a&255)+((b&255)-(a&255))*t),al=(int)(((a>>>24)&255)+(((b>>>24)&255)-((a>>>24)&255))*t);return(al<<24)|(r<<16)|(g<<8)|bl;}
 public static void rect(DrawContext c,int x,int y,int w,int h,int r,int color){if(w<=0||h<=0)return;r=Math.max(0,Math.min(r,Math.min(w,h)/2));c.fill(x+r,y,x+w-r,y+h,color);if(r==0)return;c.fill(x,y+r,x+r,y+h-r,color);c.fill(x+w-r,y+r,x+w,y+h-r,color);for(int i=0;i<r;i++){double dy=r-i-.5;int in=r-(int)Math.round(Math.sqrt(Math.max(0,r*r-dy*dy)));c.fill(x+in,y+i,x+w-in,y+i+1,color);c.fill(x+in,y+h-1-i,x+w-in,y+h-i,color);}}
 public static void shadow(DrawContext c,int x,int y,int w,int h,int r,float s){for(int k=5;k>=1;k--)rect(c,x-k*2,y-k*2+2,w+k*4,h+k*4,r+k*2,withAlpha(0xff000000,s*(1f-k/6f)));}
}