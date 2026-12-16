package com.kvas.gui.i18n;
import java.util.Map;
public final class Translations {
 private static Lang current=Lang.RU;
 private static final Map<String,String> SHARED=Map.ofEntries(Map.entry("category.combat","Combat"),Map.entry("category.movement","Movement"),Map.entry("category.player","Player"),Map.entry("category.visuals","Visuals"),Map.entry("category.render","Render"),Map.entry("category.world","World"),Map.entry("category.mining","Mining"),Map.entry("category.automation","Automation"),Map.entry("category.inventory","Inventory"),Map.entry("category.hud","HUD"),Map.entry("category.network","Network"),Map.entry("category.chat","Chat"),Map.entry("category.misc","Misc"),Map.entry("category.customize","Customize"),Map.entry("category.settings","KVAS"));
 private static final Map<String,String> RU=Map.of("gui.search","Поиск","gui.modules","модулей"),EN=Map.of("gui.search","Search","gui.modules","modules");
 private Translations(){}
 public static void setLang(Lang l){current=l;} public static Lang lang(){return current;}
 public static String t(String k){if(SHARED.containsKey(k))return SHARED.get(k);return(current==Lang.RU?RU:EN).getOrDefault(k,k);}
}