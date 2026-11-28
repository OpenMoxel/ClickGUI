/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.model;

public class BooleanSetting extends SettingModel {
    private boolean value;

    public BooleanSetting(String key, String name, boolean value) {
        super(key, name);
        this.value = value;
    }

    public boolean isEnabled() {
        return value;
    }

    public void setEnabled(boolean value) {
        this.value = value;
    }
}
