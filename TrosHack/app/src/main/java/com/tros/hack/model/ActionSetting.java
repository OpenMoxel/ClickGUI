/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.model;

public class ActionSetting extends SettingModel {
    private final String buttonText;

    public ActionSetting(String key, String name, String buttonText) {
        super(key, name);
        this.buttonText = buttonText;
    }

    public String getButtonText() {
        return buttonText;
    }
}
