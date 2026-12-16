package com.kvas.gui;
public final class Anim {
 private long last=System.nanoTime(); private float dt;
 public void tick(){long now=System.nanoTime();dt=Math.min(.05f,(now-last)/1_000_000_000f);last=now;}
 public float dt(){return dt;}
 public static float approach(float c,float t,float s,float d){float k=1f-(float)Math.exp(-s*d);return c+(t-c)*k;}
 public static float easeOutCubic(float t){float c=1f-Math.max(0f,Math.min(1f,t));return 1f-c*c*c;}
}