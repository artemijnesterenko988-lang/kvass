package com.kvas.gui.api;
public interface GuiSetting<T> { String id(); String nameKey(); SettingType type(); T get(); void set(T value); }