package com.kvas.gui;
import com.kvas.gui.api.GuiModule;
import com.kvas.gui.api.GuiSetting;
import gg.kvas.client.KvasModule;
import gg.kvas.client.KvasModules;
import java.util.List;
public final class KvasModuleAdapter implements GuiModule {
 private final KvasModule module;
 public KvasModuleAdapter(KvasModule m){module=m;}
 public String id(){return module.configKey();} public String nameKey(){return module.name();} public String descKey(){return module.description();}
 public String category(){return module.category().equals("KVAS")?"settings":module.category().toLowerCase(java.util.Locale.ROOT);}
 public boolean isEnabled(){return module.enabled();}
 public void setEnabled(boolean v){if(module.enabled()!=v)KvasModules.toggle(module);}
 public List<GuiSetting<?>> settings(){return List.of();}
 public static List<GuiModule> all(){return KvasModules.all().stream().map(KvasModuleAdapter::new).map(m->(GuiModule)m).toList();}
 public static List<String> categories(){return List.of("combat","movement","player","visuals","render","world","mining","automation","inventory","hud","network","chat","misc","customize","settings");}
}