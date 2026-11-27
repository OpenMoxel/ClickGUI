package com.fabric.air;

/** Owns the Motion module catalog used by Mods. */
final class MotionPage extends ModuleCategoryPage {

    MotionPage() {
        super(ClickGuiState.Category.MOTION);
    }

    @Override
    void registerModules(ModuleRegistrar registrar) {
        registrar.add("fly", "飞行", getCategory(), false);
        registrar.add("step", "空中跳跃", getCategory(), false);
        registrar.add("move_jump", "移动跳跃", getCategory(), false);
        registrar.add("jumping", "跳跃运动", getCategory(), false);
        registrar.add("no_slow", "无减速", getCategory(), false);
        registrar.add("jesus", "水上行走", getCategory(), false);
        registrar.add("zoom_fly", "缩放飞行", getCategory(), false);
        registrar.add("auto_sprint", "自动疾跑", getCategory(), false);
        registrar.add("void_bounce", "虚空回弹", getCategory(), false);
        registrar.add("no_fall", "无摔伤", getCategory(), false);
        registrar.add("scaffold", "自动搭路", getCategory(), false);
        registrar.add("crawler", "爬行者", getCategory(), false);
        registrar.add("phase", "穿墙", getCategory(), false);
        registrar.add("click_tp", "点击传送", getCategory(), false);
    }
}
