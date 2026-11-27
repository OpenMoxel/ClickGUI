package com.fabric.air;

/** Owns the Render module catalog used by Mods. */
final class RenderPage extends ModuleCategoryPage {

    RenderPage() {
        super(ClickGuiState.Category.RENDER);
    }

    @Override
    void registerModules(ModuleRegistrar registrar) {
        registrar.add("potion_effects", "药水效果", getCategory(), false);
        registrar.add("motion_cam", "运动相机", getCategory(), false);
        registrar.add("swing_anim", "挥手动画", getCategory(), false);
        registrar.add("gyro", "大陀螺", getCategory(), false);
        registrar.add("player_panel", "人物面板", getCategory(), false);
        registrar.add("esp", "绘制ESP", getCategory(), false);
        registrar.add("tracers", "人物线条", getCategory(), false);
        registrar.add("game_render", "游戏渲染", getCategory(), false);
        registrar.add("halo", "光环", getCategory(), false);
        registrar.add("trajectory", "抛物线", getCategory(), false);
        registrar.add("particle_fx", "粒子效果", getCategory(), false);
        registrar.add("trails", "拖尾", getCategory(), false);
        registrar.add("zoom", "变焦", getCategory(), false);
        registrar.add("xray", "矿物透视", getCategory(), false);
        registrar.add("damage_particles", "伤害粒子", getCategory(), false);
    }
}
