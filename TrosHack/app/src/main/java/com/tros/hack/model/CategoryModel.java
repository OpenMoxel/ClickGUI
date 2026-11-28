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

public class CategoryModel {
    private final String key;
    private final String name;
    private final List<ModuleModel> modules = new ArrayList<>();
    private boolean expanded = true;

    public CategoryModel(String name) {
        this.name = name;
        this.key = name.toLowerCase(java.util.Locale.US);
    }

    public CategoryModel add(ModuleModel module) {
        modules.add(module);
        return this;
    }

    public String getKey() { return key; }
    public String getName() { return name; }
    public List<ModuleModel> getModules() { return modules; }
    public boolean isExpanded() { return expanded; }
    public void setExpanded(boolean expanded) { this.expanded = expanded; }
}
