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
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class MultiSelectSetting extends SettingModel {
    private final List<String> options;
    private final Set<String> selected = new LinkedHashSet<>();

    public MultiSelectSetting(String key, String name, String[] options, String... selected) {
        super(key, name);
        this.options = new ArrayList<>(Arrays.asList(options));
        this.selected.addAll(Arrays.asList(selected));
        this.selected.retainAll(this.options);
    }

    public List<String> getOptions() { return options; }
    public boolean isSelected(String option) { return selected.contains(option); }
    public Set<String> getSelected() { return new LinkedHashSet<>(selected); }

    public void toggle(String option) {
        if (!options.contains(option)) return;
        if (!selected.remove(option)) selected.add(option);
    }

    public void setSelected(Set<String> values) {
        selected.clear();
        selected.addAll(values);
        selected.retainAll(options);
    }
}
