/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.model;

/** Immutable advanced-palette definition. IDs are stable and one-based. */
public final class AdvancedPalette {
    private final int id;
    private final String name;
    private final int[] colors;

    public AdvancedPalette(int id, String name, int... colors) {
        if (colors == null || colors.length < 3) {
            throw new IllegalArgumentException("A palette needs at least three color nodes");
        }
        this.id = id;
        this.name = name;
        this.colors = colors.clone();
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int size() { return colors.length; }
    public int colorAt(int index) { return colors[index]; }
    public int[] copyColors() { return colors.clone(); }
}
