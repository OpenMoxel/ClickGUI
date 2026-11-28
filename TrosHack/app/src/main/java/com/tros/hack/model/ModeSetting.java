/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.model;

import java.util.Arrays;
import java.util.List;

public class ModeSetting extends SettingModel {
    private final List<String> options;
    private String value;
    private final boolean pills;
    private final boolean initiallyExpanded;

    public ModeSetting(String key, String name, String value, boolean pills, String... options) {
        this(key, name, value, pills, false, options);
    }

    public ModeSetting(String key, String name, String value, boolean pills,
                       boolean initiallyExpanded, String... options) {
        super(key, name);
        this.options = Arrays.asList(options);
        this.value = this.options.contains(value) ? value : this.options.get(0);
        this.pills = pills;
        this.initiallyExpanded = initiallyExpanded;
    }

    public List<String> getOptions() { return options; }
    public String getValue() { return value; }
    public boolean usesPills() { return pills; }
    public boolean isInitiallyExpanded() { return initiallyExpanded; }

    public void setValue(String value) {
        if (options.contains(value)) this.value = value;
    }
}
