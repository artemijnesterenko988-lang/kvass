package com.kvas.gui;
import com.kvas.gui.api.GuiModule;
import com.kvas.gui.i18n.Lang;
import com.kvas.gui.i18n.Translations;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import java.util.*;
import static com.kvas.gui.RoundedDraw.*;
public class KvasClickGuiScreen extends Screen {
 private static final int BG=0xff050505,PANEL=0xf20b0c0e,CARD=0xf0181a1d,HOVER=0xff24272b,TEXT=0xfff5f6f7,MUTED=0xffaeb3ba,OFF=0xff30343a,KNOB=0xff777f89;
 private static final int SX=10,SW=126,TAB0=48,TABH=27,TABG=5,CX=148,CARDY=54,CARDH=43,GAP=7,R=10;
 private final List<GuiModule> modules;private final List<String> categories;private final Anim anim=new Anim();private final Wireframe wire=new Wireframe();private final Map<String,Float> hover=new HashMap<>(),knobs=new HashMap<>();private String selected,search="";private float slide=1,indicatorY;private boolean indicatorInit;
 public KvasClickGuiScreen(List<GuiModule> m,List<String> c){super(Text.literal("KVAS"));modules=m;categories=c;selected=c.isEmpty()?"":c.get(0);}
 public boolean shouldPause(){return false;} public boolean shouldCloseOnEsc(){return true;}
 public void render(DrawContext ctx,int mx,int my,float delta){anim.tick();float dt=anim.dt();slide=Anim.approach(slide,1,14,dt);int idx=Math.max(0,categories.indexOf(selected));float ty=tabY(idx);if(!indicatorInit){indicatorY=ty;indicatorInit=true;}indicatorY=Anim.approach(indicatorY,ty,18,dt);
 ctx.fill(0,0,width,height,BG);shadow(ctx,SX,8,SW,height-16,R,.45f);rect(ctx,SX,8,SW,height-16,R,PANEL);ctx.drawText(textRenderer,"KVAS",SX+14,20,TEXT,false);
 rect(ctx,SX+8,(int)indicatorY,SW-16,TABH,6,0xff1b1b1b);for(int i=0;i<categories.size();i++){String cat=categories.get(i);boolean sel=cat.equals(selected);ctx.drawText(textRenderer,Translations.t("category."+cat),SX+16,tabY(i)+8,withAlpha(sel?TEXT:MUTED,1),false);}
 int searchW=Math.max(40,width-CX-122);rect(ctx,CX,12,searchW,24,8,PANEL);String shown=search.isEmpty()?Translations.t("gui.search")+"...":search;ctx.drawText(textRenderer,shown,CX+10,20,search.isEmpty()?MUTED:TEXT,false);int lx=CX+searchW+8;rect(ctx,lx,12,102,24,8,PANEL);ctx.drawText(textRenderer,Translations.lang()==Lang.RU?"RU | en":"ru | EN",lx+18,20,TEXT,false);
 int right=width-12,bottom=height-8;rect(ctx,CX,CARDY-8,right-CX,bottom-(CARDY-8),R,PANEL);ctx.enableScissor(CX,CARDY-8,right,bottom);wire.draw(ctx,right-CX,bottom-(CARDY-8),dt);float dx=(1-slide)*14;int cw=right-CX-16,cy=CARDY;
 for(GuiModule m:visible()){int x=(int)(CX+8+dx);float h=approach(hover,m.id(),inside(mx,my,x,cy,cw,CARDH)?1:0,dt),k=approach(knobs,m.id(),m.isEnabled()?1:0,dt);rect(ctx,x,cy,cw,CARDH,8,withAlpha(lerpColor(CARD,HOVER,h),slide));ctx.drawText(textRenderer,m.nameKey(),x+13,cy+8,withAlpha(TEXT,slide),false);String desc=m.descKey()==null?"":m.descKey();if(!desc.isBlank()){String shortDesc=textRenderer.trimToWidth(desc,Math.max(20,cw-76));ctx.drawText(textRenderer,shortDesc,x+13,cy+23,withAlpha(MUTED,slide),false);}int tx=x+cw-46,yy=cy+13;rect(ctx,tx,yy,34,16,8,withAlpha(lerpColor(OFF,TEXT,k),slide));rect(ctx,(int)(tx+2+k*16),yy+2,12,12,6,withAlpha(lerpColor(KNOB,0xff000000,k),slide));cy+=CARDH+GAP;}ctx.disableScissor();super.render(ctx,mx,my,delta);}
 public boolean mouseClicked(double mx,double my,int b){if(b!=0)return super.mouseClicked(mx,my,b);for(int i=0;i<categories.size();i++)if(inside(mx,my,SX+8,tabY(i),SW-16,TABH)){if(!categories.get(i).equals(selected)){selected=categories.get(i);slide=0;}return true;}
 int sw=Math.max(40,width-CX-122),lx=CX+sw+8;if(inside(mx,my,lx,12,102,24)){Translations.setLang(Translations.lang()==Lang.RU?Lang.EN:Lang.RU);return true;}
 int cw=width-12-CX-16,cy=CARDY;for(GuiModule m:visible()){if(inside(mx,my,CX+8,cy,cw,CARDH)){m.setEnabled(!m.isEnabled());return true;}cy+=CARDH+GAP;}return super.mouseClicked(mx,my,b);}
 public boolean charTyped(char c,int mods){if(Character.isISOControl(c))return false;search+=c;return true;}
 public boolean keyPressed(int key,int scan,int mods){if(key==org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_SHIFT||key==org.lwjgl.glfw.GLFW.GLFW_KEY_ESCAPE){close();return true;}if(key==259&&!search.isEmpty()){search=search.substring(0,search.length()-1);return true;}return super.keyPressed(key,scan,mods);}
 private int tabY(int i){return TAB0+i*(TABH+TABG);}private List<GuiModule> visible(){String q=search.toLowerCase(Locale.ROOT);return modules.stream().filter(m->m.category().equals(selected)).filter(m->q.isEmpty()||m.nameKey().toLowerCase(Locale.ROOT).contains(q)).toList();}
 private static boolean inside(double x,double y,int a,int b,int w,int h){return x>=a&&x<a+w&&y>=b&&y<b+h;}
 private static float approach(Map<String,Float> map,String id,float target,float dt){float n=Anim.approach(map.getOrDefault(id,target),target,16,dt);map.put(id,n);return n;}
}