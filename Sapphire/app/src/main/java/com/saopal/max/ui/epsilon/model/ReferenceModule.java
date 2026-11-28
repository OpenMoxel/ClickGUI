/*
 * 开源作者
 * QQ：1513583976
 * 邮箱：atlasca3@gmail.com
 *
 * 声明
 * 本项目禁止倒卖。倒卖死全家。
 */
package com.saopal.max.ui.epsilon.model;

import java.util.ArrayList;
import java.util.List;

public final class ReferenceModule {
    public final ReferenceCatalog.Category category;
    public final String name;
    public final String addonId;
    public final List<ReferenceSetting> settings = new ArrayList<>();
    public boolean enabled;
    public boolean hidden;
    public boolean holdBind;
    public String keybind = "NONE";

    boolean defaultEnabled;
    boolean defaultHidden;
    boolean defaultHoldBind;
    String defaultKeybind = "NONE";

    public ReferenceModule(ReferenceCatalog.Category category, String name) {
        this.category = category;
        this.name = name;
        this.addonId = "sapphire";
    }

    public ReferenceModule add(ReferenceSetting setting) {
        settings.add(setting);
        return this;
    }

    /** Restores catalog defaults without replacing module/setting object identities. */
    public void resetToDefaults() {
        enabled = defaultEnabled;
        hidden = defaultHidden;
        holdBind = defaultHoldBind;
        keybind = defaultKeybind;
        for (ReferenceSetting setting : settings) setting.resetToDefault();
    }
}
