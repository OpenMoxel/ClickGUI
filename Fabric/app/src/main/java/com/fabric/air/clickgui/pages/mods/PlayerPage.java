package com.fabric.air;

/** Owns the Player module catalog used by Mods. */
final class PlayerPage extends ModuleCategoryPage {

    PlayerPage() {
        super(ClickGuiState.Category.PLAYER);
    }

    @Override
    void registerModules(ModuleRegistrar registrar) {
        registrar.add("inventory_sort", "背包整理", getCategory(), false);
        registrar.add("smart_team", "智能队友", getCategory(), false);
        registrar.add("free_cam", "灵魂出窍", getCategory(), false);
        registrar.add("auto_tool", "自动工具", getCategory(), false);
        registrar.add("auto_armor", "自动穿装备", getCategory(), false);
        registrar.add("armor_hud", "装备信息", getCategory(), false);
        registrar.add("no_hurt_cam", "无受击晃动", getCategory(), false);
    }
}
