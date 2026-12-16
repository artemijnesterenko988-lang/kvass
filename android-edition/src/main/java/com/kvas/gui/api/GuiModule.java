package com.kvas.gui.api;
import java.util.List;
public interface GuiModule {
 String id(); String nameKey(); String descKey(); String category();
 boolean isEnabled(); void setEnabled(boolean value); List<GuiSetting<?>> settings();
}