/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.model;

import java.util.ArrayList;
import java.util.List;

public class ModuleModel {
    private final String key;
    private final String name;
    private final List<SettingModel> settings = new ArrayList<>();
    private boolean enabled;
    private boolean settingsExpanded;

    public ModuleModel(String category, String name) {
        this.key = (category + "_" + name).toLowerCase(java.util.Locale.US).replaceAll("[^a-z0-9]+", "_");
        this.name = name;
    }

    public ModuleModel add(SettingModel setting) {
        settings.add(setting);
        return this;
    }

    public String getKey() { return key; }
    public String getName() { return name; }
    public List<SettingModel> getSettings() { return settings; }
    public boolean hasSettings() { return !settings.isEmpty(); }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public boolean isSettingsExpanded() { return settingsExpanded; }
    public void setSettingsExpanded(boolean expanded) { this.settingsExpanded = expanded; }
}
