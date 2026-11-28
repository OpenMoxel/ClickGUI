/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.model;

public class StringSetting extends SettingModel {
    private final int maxLength;
    private String value;

    public StringSetting(String key, String name, String defaultValue, int maxLength) {
        super(key, name);
        this.maxLength = maxLength;
        this.value = defaultValue != null ? defaultValue : "";
    }

    public String getValue() {
        return value;
    }

    public void setValue(String value) {
        if (value == null) {
            this.value = "";
        } else if (value.length() > maxLength) {
            this.value = value.substring(0, maxLength);
        } else {
            this.value = value;
        }
    }

    public int getMaxLength() {
        return maxLength;
    }
}
